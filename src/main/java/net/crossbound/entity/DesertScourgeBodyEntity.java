package net.crossbound.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.network.PlayMessages;

import net.crossbound.init.CrossboundModEntities;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Boss 的体节。
 *
 * 要点：
 *  - 不重写 getDimensions，尺寸由 CrossboundModEntities 的 .sized() 决定；
 *  - 不做持久化：区块重载时随区块消失，由头部按需重建，避免留下「孤儿体节」；
 *  - 平滑跟随上一节（每 tick 走剩余距离的一半），不是瞬移；
 *  - 隐身状态只在变化时写同步数据，避免每 tick 刷 8 个体节的元数据包。
 */
public class DesertScourgeBodyEntity extends Mob implements GeoEntity {
	/** 第几节（0 = 紧挨头部的那节）与总节数：只用于客户端选模型（body1/2/3/4/tail）。 */
	private static final EntityDataAccessor<Integer> DATA_INDEX = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_TOTAL = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.INT);
	/**
	 * 客户端渲染用的俯仰角（度）。体节是「一节咬着一节」的链条，向上游动时整节要跟着抬头，
	 * 光设 setXRot 没用（LivingEntity 的 xRot 只驱动原版头部骨骼，不转整个模型），所以要同步出来给渲染器用。
	 */
	private static final EntityDataAccessor<Float> DATA_PITCH = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.FLOAT);
	/** 滚筒角（度）：照抄毁灭者的逐节 roll，绕链条轴向自转 */
	private static final EntityDataAccessor<Float> DATA_ROLL = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.FLOAT);
	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

	public DesertScourgeEntity head;
	/** 属于沙漠祸害的体节：渲染时整体缩小 */
	public boolean nuisanceSegment = false;
	private static final EntityDataAccessor<Boolean> DATA_NUISANCE = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.BOOLEAN);

	/** 客户端也能读到，供渲染器缩放 */
	public boolean isNuisanceSegment() {
		return this.level().isClientSide() ? this.entityData.get(DATA_NUISANCE) : this.nuisanceSegment;
	}

	public void setNuisanceSegment(boolean value) {
		this.nuisanceSegment = value;
		if (!this.level().isClientSide()) this.entityData.set(DATA_NUISANCE, value);
	}
	public Entity lastSegment;
	public float segmentInternal = 1.8f;

	private int discardTimer = 0;
	/** 当前俯仰角（度，平滑后），服务端写同步、客户端读 */
	private float chainPitch = 0.0F;
	/** 上一 tick 的俯仰角，渲染时按 partialTick 插值，避免一卡一卡地转 */
	public float chainPitchO = 0.0F;
	/** 体节冲撞伤害 = 头部伤害 × 这个倍率（比头低一半） */
	private static final float SEGMENT_DAMAGE_RATIO = 0.4F;
	private int attackCooldown = 0;

	public DesertScourgeBodyEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CrossboundModEntities.DESERT_SCOURGE_BODY.get(), world);
	}

	public DesertScourgeBodyEntity(EntityType<? extends DesertScourgeBodyEntity> type, Level world) {
		super(type, world);
		this.setNoAi(true);
		this.setNoGravity(true);
		this.noPhysics = true;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(DATA_INDEX, 0);
		this.entityData.define(DATA_TOTAL, 1);
		this.entityData.define(DATA_PITCH, 0.0F);
		this.entityData.define(DATA_ROLL, 0.0F);
		this.entityData.define(DATA_NUISANCE, false);
	}

	public void setSegmentInfo(int index, int total) {
		this.entityData.set(DATA_INDEX, index);
		this.entityData.set(DATA_TOTAL, Math.max(1, total));
	}

	public int getSegmentIndex() {
		return this.entityData.get(DATA_INDEX);
	}

	public int getSegmentTotal() {
		return this.entityData.get(DATA_TOTAL);
	}

	/** 该节当前是否露在地表；false = 埋在方块里，渲染器与 tick 都不画/不撞人 */
	public boolean exposed = true;
	/** 滚筒角（度），服务端写同步、客户端读 */
	private float roll = 0.0F;
	/** 上一 tick 的滚筒角，渲染按 partialTick 插值 */
	public float rollO = 0.0F;

	public float getRoll() {
		return this.entityData.get(DATA_ROLL);
	}

	public void setRoll(float value) {
		this.roll = value;
		if (!this.level().isClientSide()) this.entityData.set(DATA_ROLL, value);
	}

	/** 链式切线给出的俯仰角（度），客户端渲染器用它绕模型中心转整节 */
	public float getChainPitch() {
		return this.entityData.get(DATA_PITCH);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.geoCache;
	}

	public void setHead(DesertScourgeEntity head) {
		this.head = head;
	}

	public void setLastSegment(Entity last) {
		this.lastSegment = last;
	}

	@Override
	public boolean canBeCollidedWith() {
		return false;
	}

	/**
	 * 由头部每 tick 调用：直接摆到轨迹采样点，并按该点切线定向。
	 * 不再自己算「朝上一节方向推 N 格」——那样急转弯时间距会被挤压/拉伸。
	 */
	public void moveToChain(Vec3 pos, Vec3 tangent) {
		this.moveToChain(pos, tangent, this.getRoll(), this.exposed);
	}

	/** 由头部每 tick 调用（毁灭者版）：位置 + 切线朝向 + 滚筒角 + 是否露在地表 */
	public void moveToChain(Vec3 pos, Vec3 tangent, float roll, boolean exposed) {
		this.setPos(pos.x, pos.y, pos.z);
		this.orientAlong(tangent);
		this.setRoll(roll);
		// 埋在地下的那几节直接不画（毁灭者靠 shell/vent 表现，我们用隐身最省事且没有穿模）
		this.exposed = exposed;
	}

	/** 朝向 = 轨迹切线（汇流 turnEntityTowards 的 atan2 写法），俯仰做平滑，避免每 tick 硬切 */
	private void orientAlong(Vec3 dir) {
		if (dir == null || dir.lengthSqr() < 1.0E-7) return;
		double horiz = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
		float yaw = (float) (Math.atan2(-dir.x, dir.z) * (180.0 / Math.PI));
		float targetPitch = (float) (-Math.atan2(dir.y, Math.max(horiz, 1.0E-7)) * (180.0 / Math.PI));
		// 每 tick 只走 25%，链条急转时不会「啪」一下翻过去
		float pitch = this.chainPitch + (targetPitch - this.chainPitch) * 0.25F;
		this.setYRot(yaw);
		this.setXRot(pitch);
		this.setYHeadRot(yaw);
		this.yBodyRot = yaw;
		this.chainPitch = pitch;
		if (!this.level().isClientSide()) {
			this.entityData.set(DATA_PITCH, pitch);
		}
	}

	/** 体节同样免疫方块窒息/溺水，否则钻地时整条链会被慢慢磨死 */
	@Override
	public boolean isInvulnerableTo(DamageSource source) {
		if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.DROWN)) return true;
		return super.isInvulnerableTo(source);
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (this.level().isClientSide()) return false;
		if (head != null && head.isAlive()) {
			boolean damaged = head.hurt(source, amount);
			if (damaged) {
				// 伤害记在头上，但体节自己也要有原版的受击表现：
				// broadcastDamageEvent 会让客户端跑 handleDamageEvent（红闪 hurtTime + 手臂动画），
				// markHurt 让服务端自己也进入受击状态，保证两端一致。
				this.level().broadcastDamageEvent(this, source);
				this.markHurt();
			}
			return damaged;
		}
		return super.hurt(source, amount);
	}

	/** 受击音效由头部统一播，避免一节一声；这里返回 null 但红闪照常 */
	@Override
	protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
		return null;
	}

	@Override
	public void spawnAnim() {
	}

	/** 可以被选中攻击（体节要接刀，再把伤害转给头部） */
	@Override
	public boolean isPickable() {
		return true;
	}

	/** 头部死亡时调用：像原版生物一样倒下、消散（不炸、不放粒子） */
	public void dieLikeVanilla() {
		if (this.level().isClientSide()) return;
		this.head = null;
		this.setNoGravity(false);
		this.noPhysics = false;
		this.invulnerableTime = 0;
		// 直接走"血量归零 + die()"，不要 hurt(...)：
		// 加伤害数字的模组挂在 LivingHurtEvent 上，一 hurt 就会弹一个天文数字，非常突兀
		this.setHealth(0.0F);
		super.die(this.damageSources().generic());
	}

	@Override
	public void tick() {
		super.tick();
		this.chainPitchO = this.chainPitch;
		this.rollO = this.roll;
		if (this.level().isClientSide()) {
			this.chainPitch = this.entityData.get(DATA_PITCH);
			this.roll = this.entityData.get(DATA_ROLL);
		}
		if (this.level().isClientSide()) return;

		if (this.head == null || !this.head.isAlive()) {
			if (++this.discardTimer > 100) this.discard();
			return;
		}
		this.discardTimer = 0;

		// 毁灭者语义：头部隐形（钻地）或这一节埋在地下 -> 都不画
		boolean hide = this.head.isInvisible() || !this.exposed;
		if (this.isInvisible() != hide) this.setInvisible(hide);

		// 体节也能撞人，伤害比头部低一半；钻地（头部隐形）时不算
		if (this.attackCooldown > 0) this.attackCooldown--;
		if (this.attackCooldown == 0 && !hide) {
			float damage = (float) (this.head.getAttributeValue(Attributes.ATTACK_DAMAGE) * SEGMENT_DAMAGE_RATIO);
			for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(0.15), Entity::isAlive)) {
				if (player.isCreative() || player.isSpectator()) continue;
				player.hurt(this.level().damageSources().mobAttack(this.head), damage);
				this.attackCooldown = 10;
				break;
			}
		}
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entity) {
	}

	@Override
	public void push(Entity entity) {
	}

	@Override
	public void push(double x, double y, double z) {
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MAX_HEALTH, 100.0D);
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.0D);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
		return builder;
	}

	/** 删掉原版死亡特效（deathTime>=20 时广播的内建 60 = 一团 POOF 粒子）。 */
	@Override
	public void handleEntityEvent(byte id) {
		// 屏蔽原版死亡白烟(60) 与受击/死亡的红心粒子(2)
		if (id == 60 || id == 2) {
			return;
		}
		super.handleEntityEvent(id);
	}
}
