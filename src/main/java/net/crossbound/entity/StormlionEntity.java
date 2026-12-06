package net.crossbound.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.Tags;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import net.crossbound.init.CrossboundModEntities;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 风暴蚁狮（Stormlion）——灾厄模组里的沙漠敌怪：
 * 地表沙漠雷暴时、以及地下沙漠不限天气时生成，接触会附加静电放电（这里用虚弱 + 缓慢近似）。
 * 100% 掉落风暴蚁狮上颚。
 */
public class StormlionEntity extends Monster implements GeoEntity {
	/**
	 * 泰拉 → MC 换算（与荒漠灾虫同一套）：灾厄维基风暴蚁狮 经典 100 血 / 20 接触伤害 / 8 防御，
	 * 血量与伤害都乘 0.338（汇流把泰拉克苏鲁之眼 2800 血换成 946 的系数），防御乘 0.5。
	 * → 34 血 / 6.8 伤害 / 4 防御。
	 */
	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");

	public static final double BASE_HEALTH = 34.0D;
	public static final double BASE_ATTACK = 6.8D;
	public static final double BASE_ARMOR = 4.0D;
	public static final double BASE_KNOCKBACK_RESISTANCE = 0.80D;
	public static final double BASE_MOVEMENT_SPEED = 0.20D;
	public static final double BASE_FOLLOW_RANGE = 32.0D;

	/**
	 * 血量难度倍率，统一走 {@link net.crossbound.util.DifficultyScaling}：
	 * 简单 0.80 / 普通 1.00 / 困难 1.60。
	 */
	public static double difficultyScale(net.minecraft.world.Difficulty difficulty) {
		return net.crossbound.util.DifficultyScaling.health(difficulty);
	}

	/** 伤害难度倍率：简单 0.80 / 普通 1.00 / 困难 1.40。 */
	public static double difficultyDamageScale(net.minecraft.world.Difficulty difficulty) {
		return net.crossbound.util.DifficultyScaling.damage(difficulty);
	}

	public StormlionEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CrossboundModEntities.STORMLION.get(), world);
	}

	public StormlionEntity(EntityType<? extends StormlionEntity> type, Level world) {
		super(type, world);
		this.xpReward = 5;
	}

		@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 4, this::movementState));
		controllers.add(new AnimationController<>(this, "attack", 0, state -> PlayState.STOP)
				.triggerableAnim("attack", RawAnimation.begin().thenPlay("attack")));
		controllers.add(new AnimationController<>(this, "hurt", 0, state -> PlayState.STOP)
				.triggerableAnim("hurt", RawAnimation.begin().thenPlay("hurt")));
	}

	private PlayState movementState(AnimationState<StormlionEntity> state) {
		if (state.isMoving()) {
			return state.setAndContinue(WALK);
		}
		return state.setAndContinue(IDLE);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.geoCache;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
			net.minecraft.world.DifficultyInstance difficulty, MobSpawnType reason,
			@javax.annotation.Nullable net.minecraft.world.entity.SpawnGroupData spawnData,
			@javax.annotation.Nullable CompoundTag data) {
		net.minecraft.world.entity.SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, spawnData, data);
		double scale = difficultyScale(difficulty.getDifficulty());
		double damageScale = difficultyDamageScale(difficulty.getDifficulty());
		double health = BASE_HEALTH * scale;
		if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
			this.setHealth((float) health);
		}
		if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
			this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BASE_ATTACK * damageScale);
		}
		// 汇流不对护甲做难度乘算（只在 CreatureDifficultyScaling#offset 里给攻击方加穿透）
		if (this.getAttribute(Attributes.ARMOR) != null) {
			this.getAttribute(Attributes.ARMOR).setBaseValue(BASE_ARMOR);
		}
		// 击退抗性：经典 80%、专家 82%、大师 84%（泰拉 wiki 表），大师按专家处理
		if (this.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) {
			this.getAttribute(Attributes.KNOCKBACK_RESISTANCE)
					.setBaseValue(BASE_KNOCKBACK_RESISTANCE + (scale > 1.0D ? 0.02D : 0.0D));
		}
		return result;
	}

	public static AttributeSupplier.Builder createAttributes() {
		// 默认给经典难度的数值（专家基准 × 0.5），实际生成时在 finalizeSpawn 里按难度重算
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, BASE_HEALTH)
				.add(Attributes.ARMOR, BASE_ARMOR)
				.add(Attributes.ATTACK_DAMAGE, BASE_ATTACK)
				.add(Attributes.ATTACK_KNOCKBACK, 0.5D)
				.add(Attributes.KNOCKBACK_RESISTANCE, BASE_KNOCKBACK_RESISTANCE)
				.add(Attributes.MOVEMENT_SPEED, BASE_MOVEMENT_SPEED)
				.add(Attributes.FOLLOW_RANGE, BASE_FOLLOW_RANGE);
	}

	@Override
	public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
		boolean damaged = super.hurt(source, amount);
		if (damaged && !this.level().isClientSide() && this.isAlive()) {
			this.triggerAnim("hurt", "hurt");
		}
		return damaged;
	}

	@Override
	public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && !this.level().isClientSide()) {
			this.triggerAnim("attack", "attack");
		}
		if (hit && target instanceof LivingEntity living) {
			// 静电逸散：灾厄原版是 2 秒、100% 附加（Static Discharge）
			living.addEffect(new MobEffectInstance(
					net.crossbound.init.CrossboundModMobEffects.STATIC_DISCHARGE.get(), 40, 0));
		}
		return hit;
	}

	// 掉落全部走数据表 data/crossbound/loot_tables/entities/stormlion.json：
	// 风暴之颚 100% / 风暴之颚法杖 20% / 风暴长矛 4% / 霹雳法杖 4%。
	// 钱币不用管：Monster 实现了 Enemy，汇流的 LivingEntityEvents 会自动调 ModUtils.enemyDropMoney。
	// 千万不要在 dropCustomDeathLoot 里再 spawnAtLocation 一份，会和战利品表双份。

	@Override
	protected SoundEvent getAmbientSound() {
		// 原本借的是蠹虫环境音，听起来像蠹虫；风暴蚁狮没有官方环境音，直接静音
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return net.crossbound.init.CrossboundModSounds.STORMLION_HIT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return net.crossbound.init.CrossboundModSounds.STORMLION_DEATH.get();
	}

	@Override
	protected float getSoundVolume() {
		return 0.6F;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	public static void init() {
		SpawnPlacements.register(CrossboundModEntities.STORMLION.get(), SpawnPlacements.Type.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, StormlionEntity::checkStormlionSpawnRules);
	}

	/** 地下沙漠任意天气 / 地表沙漠雷暴时生成。 */
	public static boolean checkStormlionSpawnRules(EntityType<StormlionEntity> type, ServerLevelAccessor level, MobSpawnType reason,
			BlockPos pos, RandomSource random) {
		if (reason == MobSpawnType.SPAWNER || reason == MobSpawnType.SPAWN_EGG || reason == MobSpawnType.COMMAND) {
			return true;
		}
		Holder<Biome> biome = level.getBiome(pos);
		if (!biome.is(Tags.Biomes.IS_DESERT)) {
			return false;
		}
		boolean underground = pos.getY() < 50;
		boolean stormSurface = level.canSeeSky(pos) && level.getLevel().isThundering();
		if (!underground && !stormSurface) {
			return false;
		}
		return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
	}

	@Override
	public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader level) {
		return level.isUnobstructed(this);
	}


	/** 删掉原版死亡特效（deathTime>=20 广播的内建 60 = 20 个 POOF 粒子），尸块由我们自己的系统接手。 */
	@Override
	public void handleEntityEvent(byte id) {
		// 屏蔽原版死亡白烟(60) 与受击/死亡的红心粒子(2)
		if (id == 60 || id == 2) {
			return;
		}
		super.handleEntityEvent(id);
	}
}
