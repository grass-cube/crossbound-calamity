package net.crossbound.entity;

import javax.annotation.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 沙漠之灾的投掷体。
 *
 * <p>状态机（照用户给的机制）：
 * <ol>
 *   <li>{@link #PHASE_FLY} 出手后直线高速前飞，第 8 tick 或撞到方块转入钻地；</li>
 *   <li>{@link #PHASE_DIVE} 垂直下潜 10 tick 钻进地底；</li>
 *   <li>{@link #PHASE_RISE} 从地底朝最近目标升起并自动追踪；命中就记一次，还不够三次就再钻一次地；</li>
 *   <li>{@link #PHASE_RISE} 满三次命中 → {@link #PHASE_RETURN}，飞回主人手上（忠诚三叉戟）。</li>
 * </ol>
 * 命中判定全部自己做（{@link #scanHit}），因此实体本身用 {@code noPhysics} 穿方块，
 * 不会把箭插进地里。</p>
 */
public class ScourgeJavelinEntity extends AbstractArrow implements GeoEntity {

	public static final int PHASE_FLY = 0;
	public static final int PHASE_DIVE = 1;
	public static final int PHASE_RISE = 2;
	public static final int PHASE_PIERCE = 3;

	private static final double FLY_SPEED = 1.25D;
	private static final double DIVE_SPEED = 0.85D;
	private static final double RISE_SPEED = 0.80D;
	private static final double PIERCE_SPEED = 0.55D;
	private static final int PIERCE_TICKS = 6;
	/** 贯穿时只撒半量碎片。 */
	private static final int PIERCE_SHARDS = 5;
	private static final int MAX_HITS = 3;
	private static final int FLY_TICKS = 8;
	private static final int DIVE_TICKS = 10;
	private static final double HIT_RADIUS = 1.1D;
	private static final double SEARCH_RANGE = 20.0D;

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	private int phase = PHASE_FLY;
	private int phaseTicks;
	private int hitCount;

	public ScourgeJavelinEntity(EntityType<? extends ScourgeJavelinEntity> type, Level level) {
		super(type, level);
		this.pickup = AbstractArrow.Pickup.DISALLOWED;
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	public ScourgeJavelinEntity(Level level, LivingEntity shooter, ItemStack stack) {
		this(net.crossbound.init.CrossboundExtraProjectiles.SCOURGE_JAVELIN.get(), level);
		this.setOwner(shooter);
		this.setPos(shooter.getX(), shooter.getEyeY() - 0.2D, shooter.getZ());
		this.setBaseDamage(12.0D);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// 标枪没有骨骼动画（模型自带静态造型）
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	@Override
	public void tick() {
		this.baseTick();
		// 服务端每 tick 都用 setPos 硬移，客户端只靠同步包；把旧坐标记下来给渲染插值
		this.xo = this.getX();
		this.yo = this.getY();
		this.zo = this.getZ();

		if (this.level().isClientSide()) {
			this.spawnClientParticles();
			return;
		}

		if (this.tickCount > 300) {
			this.shatter();
			return;
		}

		this.phaseTicks++;

		switch (this.phase) {
			case PHASE_FLY -> this.tickFly();
			case PHASE_DIVE -> this.tickDive();
			case PHASE_RISE -> this.tickRise();
			case PHASE_PIERCE -> this.tickPierce();
			default -> this.shatter();
		}

		this.faceMotion();
	}

	/** 出手后直线前飞，撞到方块或飞满 8 tick 就钻地。 */
	private void tickFly() {
		Vec3 motion = this.getDeltaMovement();
		if (motion.lengthSqr() < 0.01D) {
			motion = Vec3.directionFromRotation(this.getXRot(), this.getYRot()).scale(FLY_SPEED);
		}
		this.moveSelf(motion);
		this.setDeltaMovement(motion);

		boolean hitBlock = !this.level().getBlockState(this.blockPosition()).isAir() && this.phaseTicks > 2;
		if (this.phaseTicks >= FLY_TICKS || hitBlock) {
			this.enterPhase(PHASE_DIVE);
			this.setDeltaMovement(0.0D, -DIVE_SPEED, 0.0D);
		}
	}

	/** 垂直钻进地底。 */
	private void tickDive() {
		this.moveSelf(new Vec3(0.0D, -DIVE_SPEED, 0.0D));
		if (this.phaseTicks >= DIVE_TICKS) {
			this.enterPhase(PHASE_RISE);
		}
	}

	/** 从地底朝目标升起，自动追踪；命中记一次，未满三次就再钻地。 */
	private void tickRise() {
		LivingEntity target = this.findTarget();
		Vec3 aim;
		if (target != null) {
			aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
		} else {
			aim = this.position().add(0.0D, 3.0D, 0.0D);
		}
		Vec3 dir = aim.subtract(this.position());
		if (dir.lengthSqr() < 1.0E-6D) {
			dir = new Vec3(0.0D, 1.0D, 0.0D);
		}
		this.moveSelf(dir.normalize().scale(RISE_SPEED));

		LivingEntity hit = this.scanHit(target);
		if (hit != null) {
			this.hitCount++;
			if (this.hitCount >= MAX_HITS) {
				this.shatter();
				return;
			}
			// 贯穿：从敌人碰撞箱上方穿出来，带着半量碎裂继续上冲，而不是往回弹
			AABB hitBox = hit.getBoundingBox();
			Vec3 exit = new Vec3(hit.getX(), hitBox.maxY + 0.35D, hit.getZ());
			this.setPos(exit.x, exit.y, exit.z);
			Vec3 out = this.getDeltaMovement();
			if (out.lengthSqr() < 1.0E-6D) {
				out = new Vec3(0.0D, 1.0D, 0.0D);
			}
			out = out.normalize();
			Vec3 pierceMotion = new Vec3(out.x * 0.25D, PIERCE_SPEED, out.z * 0.25D);
			this.setDeltaMovement(pierceMotion);
			this.enterPhase(PHASE_PIERCE);
			// 碎片从敌人的轴心炸开：标枪本体穿出到碰撞箱上方，但碎屑要留在身上才看得见
			Vec3 shardOrigin = hit.position().add(0.0D, hit.getBbHeight() * 0.5D, 0.0D);
			if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
				net.crossbound.network.ScourgeShardBurstPacket.send(server, shardOrigin, pierceMotion, PIERCE_SHARDS);
			}
			return;
		}

		// 升到地面以上较久还没打到人就重新钻一次地，避免一直贴着地表飘
		if (this.phaseTicks > 60) {
			this.enterPhase(PHASE_DIVE);
			this.setDeltaMovement(0.0D, -DIVE_SPEED, 0.0D);
		}
	}

	/** 贯穿敌人后从碰撞箱上方冲出，冲完再钻地准备下一次。 */
	private void tickPierce() {
		this.moveSelf(this.getDeltaMovement());
		if (this.phaseTicks >= PIERCE_TICKS) {
			this.enterPhase(PHASE_DIVE);
			this.setDeltaMovement(0.0D, -DIVE_SPEED, 0.0D);
		}
	}

	/** 三次命中打完就地碎裂：爆一簇粒子 + 破碎声，然后消失（不再回收）。 */
	private void shatter() {
		if (this.level() instanceof net.minecraft.server.level.ServerLevel server) {
			// 不走原版粒子：把位置与出手方向发给客户端，由 ScourgeShardFx 用自建模型播物理碎裂
			net.crossbound.network.ScourgeShardBurstPacket.send(server, this.position(), this.getDeltaMovement(),
					net.crossbound.network.ScourgeShardBurstPacket.FULL);
		}
		this.playSound(SoundEvents.ITEM_BREAK, 1.0F, 0.8F);
		this.discard();
	}

	private void enterPhase(int newPhase) {
		this.phase = newPhase;
		this.phaseTicks = 0;
	}

	/**
	 * 关掉原版 3 tick 的平滑追踪。
	 *
	 * <p>父类默认收到同步包后 {@code lerpTo(..., steps=3)}，客户端会「追」三个 tick 才到位，
	 * 一 tick 走 2 格多的投掷体看起来就是一顿一顿地往前蹭。这里直接把旧坐标留给渲染插值、
	 * 新坐标立刻生效，配合 {@code updateInterval(1)} 就是每 tick 一段连续位移。</p>
	 */
	@Override
	public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
		this.xo = this.getX();
		this.yo = this.getY();
		this.zo = this.getZ();
		this.yRotO = this.getYRot();
		this.xRotO = this.getXRot();
		this.setPos(x, y, z);
		this.setRot(yRot, xRot);
	}

	private void moveSelf(Vec3 delta) {
		this.setPos(this.getX() + delta.x, this.getY() + delta.y, this.getZ() + delta.z);
	}

	/** 扫描命中：命中就造成伤害，返回被命中的实体（没命中返回 null）。 */
	@Nullable
	private LivingEntity scanHit(@Nullable LivingEntity preferred) {
		AABB box = this.getBoundingBox().inflate(HIT_RADIUS);
		for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, box, this::canHitEntity)) {
			if (preferred != null && living != preferred && this.hitCount > 0) {
				continue;
			}
			living.hurt(this.damageSources().thrown(this, this.getOwner()), (float) this.getBaseDamage());
			this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.1F);
			return living;
		}
		return null;
	}

	private boolean canHitEntity(LivingEntity living) {
		if (!living.isAlive() || living.isSpectator()) {
			return false;
		}
		Entity owner = this.getOwner();
		return living != owner;
	}

	@Nullable
	private LivingEntity findTarget() {
		Entity owner = this.getOwner();
		AABB box = this.getBoundingBox().inflate(SEARCH_RANGE);
		LivingEntity best = null;
		double bestDist = Double.MAX_VALUE;
		for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, box, this::canHitEntity)) {
			double d = living.distanceToSqr(this);
			if (d < bestDist) {
				bestDist = d;
				best = living;
			}
		}
		return best;
	}

	/** 让渲染朝向与飞行方向一致（服务端设，客户端由 Rot 包同步）。 */
	private void faceMotion() {
		Vec3 v = this.getDeltaMovement();
		if (v.lengthSqr() < 1.0E-6D) {
			return;
		}
		v = v.normalize();
		float yaw = (float) (Math.atan2(v.z, v.x) * (180.0D / Math.PI)) - 90.0F;
		float pitch = (float) (-(Math.atan2(v.y, Math.sqrt(v.x * v.x + v.z * v.z)) * (180.0D / Math.PI)));
		this.setYRot(yaw);
		this.setXRot(pitch);
	}

	private void spawnClientParticles() {
		if (this.phase == PHASE_DIVE || this.tickCount % 2 != 0) {
			return;
		}
		this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(),
				(this.random.nextDouble() - 0.5D) * 0.1D, 0.02D, (this.random.nextDouble() - 0.5D) * 0.1D);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("JPhase", this.phase);
		tag.putInt("JPhaseTicks", this.phaseTicks);
		tag.putInt("JHitCount", this.hitCount);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.phase = tag.getInt("JPhase");
		this.phaseTicks = tag.getInt("JPhaseTicks");
		this.hitCount = tag.getInt("JHitCount");
	}

	@Override
	protected ItemStack getPickupItem() {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean isNoGravity() {
		return true;
	}
}
