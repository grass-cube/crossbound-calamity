package net.crossbound.entity;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.AbstractArrow;

import net.crossbound.init.CrossboundModEntities;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/**
 * 攻击循环：
 *
 *   0 追击 ─> 1 下潜（等全身入地） ─> 2 地下决策 ─┬─> 20 横向冲撞（先对齐 Y 再水平冲）
 *                                                 ├─> 6 拱形准备 ─> 7 拱形跃起 ─> 1
 *                                                 └─> 10 冲出（沿两点一线向上）
 *                                                      ─> 等全身离地 ─> 11 空中盘旋喷吐
 *                                                      ─> 14 向下冲撞 ─> 1
 *
 * 规则：
 *  - 移动速度恒定 this.moveSpeed()，没有加速/减速过渡；
 *  - 召唤时直接出现在玩家脚下 4 格，第一次攻击必定是「冲出」；
 *  - 冲撞一律「两点一线」：进入状态那一刻用 Boss 坐标和玩家坐标定方向，中途不拐弯；
 *    撞到人不停止，每 10 tick 结算一次穿透伤害；
 *  - 注意：这里**不重写 getDimensions**，碰撞箱完全由 CrossboundModEntities 的 .sized() 决定。
 */
public class DesertScourgeEntity extends Monster implements GeoEntity {
	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
	/** 全程唯一的移动速度（格/tick）。0.8 → 0.64（整体减速 20%） */
	private static final double MOVE_SPEED = 0.64;
	private static final double BARRAGE_SPEED = 0.8;
	/** 狂暴（离开沙漠 5 秒）时的移速倍率 */
	private static final double ENRAGE_SPEED_SCALE = 3.6667;
	/** 钻地齐射：冲到玩家上方多少格 */
	private static final double BURROW_APEX_HEIGHT = 37.5;
	/** 钻地齐射冷却（10 秒） */
	private static final int BURROW_COOLDOWN_TICKS = 200;

	protected final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.NOTCHED_20);

	private int attackState = 0;
	private int stateTimer = 0;
	private int emptyPlayerTicks = 0;
	private int targetScanCooldown = 0;

	private int passHitCooldown = 0;
	/** 距离上次冲撞过了多少 tick，用来保底触发 */
	private int ticksSinceCharge = 0;

	/** 召唤后的第一次攻击固定为「冲出」 */
	private boolean firstAttack = true;

	/** 冲撞直线 */
	private double dashX = 0, dashY = 0, dashZ = 0;
	private int dashTicks = 0;
	private int dashBudget = 0;

	/** 目标离开沙漠的连续 tick；>=100（5 秒）进入狂暴 */
	private int outsideDesertTicks = 0;
	private boolean enraged = false;

	/** 钻地齐射冷却，计数到 0 才能再次钻地 */
	private int burrowCooldown = BURROW_COOLDOWN_TICKS;

	/** 是否已经进入过「分裂」阶段（只触发一次） */
	private boolean splitDone = false;
	/** 分裂阶段进行中：本体隐身无敌，等两只沙漠祸害死光 */
	private boolean splitActive = false;
	/** 本体在分裂阶段前的位置，归位时用 */
	private net.minecraft.world.phys.Vec3 splitReturnPos = null;
	/** 分裂出来的沙漠祸害 */
	private final List<DesertScourgeEntity> nuisances = new java.util.concurrent.CopyOnWriteArrayList<>();
	/** 自己是不是沙漠祸害（本体 false）。祸害不再分裂、不钻地齐射、节数固定 5 */
	private boolean nuisance = false;

	/** 同一发弹丸穿过多个体节时的减伤计数（按弹丸 UUID） */
	private final java.util.Map<java.util.UUID, Integer> pierceHits = new java.util.HashMap<>();
	private int pierceCleanupTimer = 0;

	/** 掉落物落点：离玩家最近的体节（wiki 行为），die() 里算好，dropAllDeathLoot 用 */
	private net.minecraft.world.phys.Vec3 deathAnchor = null;

	/** 空中盘旋的角度 */
	private double orbitAngle = 0;

	/** 拱形跃起的参数进度 0..1（按弧长匀速推进，不是按固定 40 tick 均分） */
	private double arcProgress = 0;

	private final List<SandBlastEntity> barrages = new java.util.concurrent.CopyOnWriteArrayList<>();

	private double arcStartX, arcStartY, arcStartZ;
	private double arcEndX, arcEndY, arcEndZ;

	/** 体节轨迹（照抄汇流 WormChainTrail：轨迹 → 平滑 → 弧长采样 → 切线定向） */
	private final net.crossbound.util.WormTrail wormTrail = new net.crossbound.util.WormTrail();
	/** 头部俯仰：由轨迹切线给出（不是瞄准玩家的角度），同步给渲染器 */
	private static final net.minecraft.network.syncher.EntityDataAccessor<Float> DATA_HEAD_PITCH =
			net.minecraft.network.syncher.SynchedEntityData.defineId(DesertScourgeEntity.class,
					net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
	private float headPitch = 0.0F;
	/** 头部偏航：同样由链条切线给出，这样头朝向「游动方向」而不是一直盯着玩家 */
	/** 沙漠祸害标记：客户端据此缩小模型与阴影（服务端行为不走同步） */
	private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_NUISANCE =
			net.minecraft.network.syncher.SynchedEntityData.defineId(DesertScourgeEntity.class,
					net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
	private static final net.minecraft.network.syncher.EntityDataAccessor<Float> DATA_HEAD_YAW =
			net.minecraft.network.syncher.SynchedEntityData.defineId(DesertScourgeEntity.class,
					net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
	private float headYaw = 0.0F;
	/** 上一 tick 的偏航，渲染按 partialTick 插值 */
	public float headYawO = 0.0F;
	private boolean headYawInit = false;
	/** 用于从「实际位移方向」推头部俯仰：悬停/平移时链条切线接近水平，光靠它头永远是平的 */
	private net.minecraft.world.phys.Vec3 pitchSamplePos = null;
	private int pitchSampleTimer = 0;
	/** 上一 tick 的俯仰，渲染按 partialTick 插值 */
	public float headPitchO = 0.0F;
	public final List<DesertScourgeBodyEntity> bodySegments = new java.util.concurrent.CopyOnWriteArrayList<>();
	/** 逐节状态，照抄毁灭者 DestroyerBody：exposed = 该节这一段是否露在地表（不在方块里） */
	private boolean[] segExposed = new boolean[0];
	/** ascending = 该节刚从土里钻出来、还没开始往下沉（决定要不要翻滚回正 + 冒沙） */
	private boolean[] segAscending = new boolean[0];
	/** 每节的滚筒角（度），沿链条轴向的自身旋转 */
	private float[] segRoll = new float[0];
	/**
	 * 换算依据（泰拉 → MC 的平衡换算系数）：
	 * 泰拉原版克苏鲁之眼 经典 2800 血 / 15 接触伤害 / 12 防御；
	 * 汇流来世同款 946 血 / 8 接触伤害 / 6 防御。
	 * → 血量系数 0.338（946/2800）、伤害系数 0.533（8/15）、防御系数 0.5（6/12）。
	 * 所以「汇流的平衡性调整」= 在泰拉数值上乘一整档缩放，让 BOSS 处在 MC 的数值尺度里。
	 *
	 * 荒漠灾虫（灾厄维基，经典）：4000 血 / 40 接触伤害 / 4 防御 / 沙弹 20。
	 * → 1300 血 / 13.5 伤害 / 2 防御 / 沙弹 6.8。
	 * 伤害这里用血量系数（0.338）而不是 0.533：泰拉的伤害是「对 100 血的绝对值」，
	 * 直接乘 0.533 会让它相对玩家血量（20）变成泰拉时的 1.6 倍，手感过强。
	 * 统一用一个系数，伤害与血量的比例（40/4000）才和泰拉一致。
	 */
	public static final double BASE_HEALTH = 1300.0D;
	public static final double BASE_ATTACK = 13.5D;
	public static final double BASE_ARMOR = 2.0D;

	/** 血量难度倍率。统一表在 {@link net.crossbound.util.DifficultyScaling}：
	 *  简单 0.80 / 普通 1.00 / 困难 1.60（困难 = 灾厄专家 6400/4000）。 */
	public static double difficultyScale(Difficulty difficulty) {
		return net.crossbound.util.DifficultyScaling.health(difficulty);
	}

	/** 伤害难度倍率，与血量分开：困难 1.40 而不是跟着血量的 1.60，理由见 DifficultyScaling 注释。 */
	public static double difficultyDamageScale(Difficulty difficulty) {
		return net.crossbound.util.DifficultyScaling.damage(difficulty);
	}

	public static double baseHealth(Difficulty difficulty) {
		return BASE_HEALTH * difficultyScale(difficulty);
	}

	public static double baseAttackDamage(Difficulty difficulty) {
		return BASE_ATTACK * difficultyDamageScale(difficulty);
	}

	public static double baseArmor(Difficulty difficulty) {
		return BASE_ARMOR;
	}

	/** 沙弹伤害 = 头部接触伤害 × 0.5（维基 20 对 40） */
	public static double sandBlastDamage(Difficulty difficulty) {
		return Math.round(baseAttackDamage(difficulty) * 0.5D * 10.0D) / 10.0D;
	}

	/** 冲撞倍率：平时 1.5，血量一半以下 2.25（对应汇流克苏鲁之眼 DASHING 的 ×1.5 / ×2.25） */
	public float chargeMultiplier() {
		float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
		return ratio <= 0.5F ? 2.25F : 1.5F;
	}

	/** 体节数量：简单 16 / 普通 20 / 困难 24（灾厄原版 16/19/22/25） */
	/** 体节实体工厂：沙漠祸害换成自己的实体类型 */
	protected DesertScourgeBodyEntity createBodySegment() {
		return new DesertScourgeBodyEntity(CrossboundModEntities.DESERT_SCOURGE_BODY.get(), this.level());
	}

	public int segmentCount() {
		if (this.isNuisance()) return 5;
		return switch (this.level().getDifficulty()) {
			case PEACEFUL, EASY -> 15;
			case NORMAL -> 18;
			case HARD -> 21;
		};
	}

	/** 多人血量因子：照抄汇流 BaseBoss#multiplayerFactor（2 人 1.35×、3 人 1.92×、10 人约 8×） */
	public static double multiplayerFactor(int players) {
		if (players <= 1) return 1.0;
		double bonus = 0.35;
		double factor = 1.0 + bonus;
		for (int i = 3; i <= players; i++) {
			bonus += (1.0 - bonus) / 3.0;
			factor += bonus;
		}
		if (players >= 10) factor = (factor * 2.0 + 8.0) / 3.0;
		return Math.min(factor, 1000.0);
	}
	/** 相邻体节的弧长间距（格）。体节模型沿 Z 长度 1.25–1.58 格（平均约 1.46），
	 * 间距小于模型长度就会重叠成一叠斜片，所以这里取 1.45，让体节首尾刚好相接。 */
	public final float SEGMENT_INTERVAL = 0.9f;
	/** 头与第一节之间额外拉开的距离（格），让脖子那里有明显间隙 */
	public static final float HEAD_GAP = 0.6f;

	public DesertScourgeEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CrossboundModEntities.DESERT_SCOURGE.get(), world);
	}

	public DesertScourgeEntity(EntityType<? extends DesertScourgeEntity> type, Level world) {
		super(type, world);
		setMaxUpStep(1f);
		xpReward = 1000;
		setNoAi(true);
		setPersistenceRequired();
		this.noPhysics = true;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected PathNavigation createNavigation(Level world) {
		return new FlyingPathNavigation(this, world);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// 目前没有骨骼动画；要加就在这controllers.add(...)
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.geoCache;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		Difficulty gameDifficulty = difficulty.getDifficulty();
		List<Player> nearbyPlayers = world.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(128.0), this::isValidTarget);
		int playerCount = Math.max(1, nearbyPlayers.size());
		float finalHealth = (float) (baseHealth(gameDifficulty) * multiplayerFactor(playerCount));

		if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
			this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(finalHealth);
			this.setHealth(finalHealth);
		}
		if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
			this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(baseAttackDamage(gameDifficulty));
		}
		if (this.getAttribute(Attributes.ARMOR) != null) {
			this.getAttribute(Attributes.ARMOR).setBaseValue(baseArmor(gameDifficulty));
		}

		// 召唤即出现在最近的玩家脚下 4 格
		Player nearest = null;
		double best = Double.MAX_VALUE;
		for (Player player : nearbyPlayers) {
			double d = player.distanceToSqr(this);
			if (d < best) {
				best = d;
				nearest = player;
			}
		}
		if (nearest != null) {
			this.setPos(nearest.getX(), nearest.getY() - 4.0, nearest.getZ());
			this.setState(1);
			this.firstAttack = true;
		}
		// 汇流同款：召唤时在聊天栏广播
		this.broadcastBossMessage("%s已苏醒！");
		return retval;
	}

	// ------------------------------------------------------------------
	// 辅助
	// ------------------------------------------------------------------

	private void setState(int state) {
		this.attackState = state;
		this.stateTimer = 0;
		this.setInvisible(false);
	}

	private boolean isValidTarget(Player player) {
		return player.isAlive() && !player.isSpectator() && !player.isCreative();
	}

	private List<Player> findPlayers(double range) {
		List<Player> players = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(range), this::isValidTarget);
		players.sort(Comparator.comparingDouble(this::distanceToSqr));
		return players;
	}

	/** 用「当前 Boss 坐标」和「当前玩家坐标」确定一条直线，之后沿它走 */
	private void startDash(LivingEntity target, int extraTicks) {
		Vec3 from = this.position().add(0.0, this.getBbHeight() * 0.5, 0.0);
		Vec3 dir = target.getEyePosition().subtract(from);
		double length = dir.length();
		if (length < 1.0E-4) {
			this.dashX = 0;
			this.dashY = 1;
			this.dashZ = 0;
			length = 1.0;
		} else {
			dir = dir.scale(1.0 / length);
			this.dashX = dir.x;
			this.dashY = dir.y;
			this.dashZ = dir.z;
		}
		this.dashTicks = 0;
		this.dashBudget = (int) Math.ceil(length / this.moveSpeed()) + extraTicks;

		// 起冲吼叫：血量低于 30% 换成急促版（和克苏鲁之眼一致）
		boolean low = this.getHealth() / Math.max(1.0F, this.getMaxHealth()) < 0.3F;
		this.playSound((low ? net.crossbound.init.CrossboundModSounds.SCOURGE_ROAR_HURRIED : net.crossbound.init.CrossboundModSounds.SCOURGE_ROAR).get(), 1.0F, 1.0F);
	}

	/** 当前移速：狂暴时整体加速（wiki：离开沙漠会激怒它） */
	private double moveSpeed() {
		return MOVE_SPEED * (this.enraged ? ENRAGE_SPEED_SCALE : 1.0);
	}

	public boolean isEnraged() {
		return this.enraged;
	}

	/** 目标站着的生物群系是不是沙漠（1.20.1 必须用 Holder + Tag 判断，不能看 downfall） */
	private boolean isInDesert(LivingEntity target) {
		return this.level().getBiome(target.blockPosition()).is(net.minecraftforge.common.Tags.Biomes.IS_DESERT);
	}

	private void enterEnrage() {
		this.enraged = true;
		this.playSound(net.crossbound.init.CrossboundModSounds.SCOURGE_ROAR.get(), 3.0F, 0.8F);
		for (Player p : this.findPlayers(96.0)) {
			p.displayClientMessage(net.minecraft.network.chat.Component.literal("荒漠灾虫被激怒了！"), true);
		}
	}

	public boolean isNuisance() {
		return this.level().isClientSide() ? this.entityData.get(DATA_NUISANCE) : this.nuisance;
	}

	/** 标记为沙漠祸害：节数、血量、伤害、行为全部降级（wiki：本体 50% 血时召出的小型同族） */
	public void setNuisance(boolean value) {
		this.nuisance = value;
		if (!this.level().isClientSide()) this.entityData.set(DATA_NUISANCE, value);
		if (value) {
			this.bossInfo.setVisible(false);
			this.splitDone = true;
			if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
				float hp = (float) (507.0D * net.crossbound.util.DifficultyScaling.health(this.level().getDifficulty()));
				this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp);
				this.setHealth(hp);
			}
			if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
				this.getAttribute(Attributes.ATTACK_DAMAGE)
						.setBaseValue(4.6D * net.crossbound.util.DifficultyScaling.damage(this.level().getDifficulty()));
			}
			if (this.getAttribute(Attributes.ARMOR) != null) {
				this.getAttribute(Attributes.ARMOR).setBaseValue(1.0D);
			}
		}
	}

	/** 分裂阶段是否还在进行（本体处于「不存在」状态） */
	public boolean isSplitActive() {
		return this.splitActive;
	}

	/**
	 * wiki：血量掉到 50%（普通）/ 75%（困难）后，本体钻地、免疫伤害，召出两只沙漠祸害；
	 * 祸害全部死亡前本体不出现。
	 */
	private void tickSplitPhase(LivingEntity target) {
		if (this.splitDone || this.nuisance) return;
		float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
		float threshold = this.level().getDifficulty() == Difficulty.HARD ? 0.75F : 0.50F;
		if (!this.splitActive && ratio <= threshold) {
			this.beginSplit(target);
			return;
		}
		if (!this.splitActive) return;

		// 清掉已经死掉的
		this.nuisances.removeIf(n -> n == null || !n.isAlive() || n.isRemoved());
		if (!this.nuisances.isEmpty()) {
			// 本体不存在：不移动、不结算伤害，就地保持隐身
			return;
		}
		// 两只都死了：本体归位
		this.splitActive = false;
		this.splitDone = true;
		this.setInvulnerable(false);
		this.setInvisible(false);
		this.bossInfo.setVisible(true);
		Vec3 back = this.splitReturnPos != null ? this.splitReturnPos : target.position().add(0, 12, 0);
		this.setPos(back.x, Math.max(back.y, target.getY() + 8.0), back.z);
		this.setState(1);
		this.firstAttack = false;
		this.playSound(net.crossbound.init.CrossboundModSounds.SCOURGE_ROAR.get(), 3.0F, 0.9F);
		if (target instanceof Player p) {
			p.displayClientMessage(net.minecraft.network.chat.Component.literal("荒漠灾虫重新钻出地面！"), true);
		}
	}

	private void beginSplit(LivingEntity target) {
		this.splitActive = true;
		this.splitReturnPos = this.position();
		this.setInvulnerable(true);
		this.setInvisible(true);
		this.bossInfo.setVisible(false);
		this.setState(1);
		// 本体缩到很深的岩层里，靠 isInvisible 让整条链一起隐身
		this.setPos(this.getX(), Math.max(this.level().getMinBuildHeight() + 3, target.getY() - 40.0), this.getZ());

		this.playSound(net.crossbound.init.CrossboundModSounds.SCOURGE_ROAR.get(), 3.0F, 0.8F);
		for (Player p : this.findPlayers(96.0)) {
			p.displayClientMessage(net.minecraft.network.chat.Component.literal("荒漠灾虫钻入地下，唤出了沙漠祸害！"), true);
		}

		for (int i = 0; i < 2; i++) {
			DesertScourgeEntity baby = new net.crossbound.entity.DesertNuisanceEntity(
					net.crossbound.init.CrossboundNuisanceEntities.DESERT_NUISANCE.get(), this.level());
			double angle = Math.PI * i + this.random.nextDouble() * 0.6;
			double x = target.getX() + Math.cos(angle) * 9.0;
			double z = target.getZ() + Math.sin(angle) * 9.0;
			baby.moveTo(x, target.getY() - 3.0, z, this.random.nextFloat() * 360.0F, 0.0F);
			baby.setTarget(target);
			this.level().addFreshEntity(baby);
			this.nuisances.add(baby);
		}
	}

	/** 顶点齐射的发数：简单 10 / 普通 12 / 困难 18（wiki 经典 12、专家 18），多人每多一人 +3，上限 24 */
	private int apexVolleyCount() {
		int base = switch (this.level().getDifficulty()) {
			case PEACEFUL, EASY -> 10;
			case NORMAL -> 12;
			case HARD -> 18;
		};
		int players = Math.max(1, this.findPlayers(128.0).size());
		return Math.min(24, base + (players - 1) * 3);
	}

	private void apexVolley(LivingEntity target) {
		int count = this.apexVolleyCount();
		for (int i = 0; i < count; i++) {
			float offset = (i - (count - 1) / 2.0F) * 3.2F;
			this.shootTrackingProjectile(target, offset);
		}
		this.playSound(net.crossbound.init.CrossboundModSounds.SCOURGE_ROAR.get(), 2.0F, 1.1F);
	}

	private void continueDash() {
		this.dashTicks++;
		this.setPos(
				this.getX() + this.dashX * this.moveSpeed(),
				this.getY() + this.dashY * this.moveSpeed(),
				this.getZ() + this.dashZ * this.moveSpeed());
	}

	/**
	 * 朝 dest 走一步，位移长度**永远是 this.moveSpeed()**（不够一步就走完）。
	 * 所有非直线行为（下潜、上浮、盘旋）都走这里，保证任何时候移速都一样。
	 */
	private void stepToward(Vec3 dest) {
		Vec3 delta = dest.subtract(this.position());
		double len = delta.length();
		if (len < 1.0E-6) return;
		double step = Math.min(this.moveSpeed(), len) / len;
		this.setPos(this.getX() + delta.x * step, this.getY() + delta.y * step, this.getZ() + delta.z * step);
	}

	private boolean dashFinished() {
		return this.dashTicks >= this.dashBudget;
	}

	/** 整条身体（含全部体节）是否都已经高于 y */
	private boolean allSegmentsAbove(double y) {
		if (this.bodySegments.isEmpty()) return true;
		for (DesertScourgeBodyEntity seg : this.bodySegments) {
			if (!seg.isAlive() || seg.isRemoved()) continue;
			if (seg.getY() < y) return false;
		}
		return true;
	}

	/** 整条身体（含全部体节）是否都已经低于 groundY */
	private boolean allSegmentsBuried(double groundY) {
		if (this.bodySegments.isEmpty()) return true;
		for (DesertScourgeBodyEntity seg : this.bodySegments) {
			if (!seg.isAlive() || seg.isRemoved()) continue;
			if (seg.getY() > groundY) return false;
		}
		return true;
	}

	/** 穿透伤害：碰到就扣血，每 10 tick 结算一次 */
	private void passThroughDamage(LivingEntity target) {
		if (this.passHitCooldown > 0) {
			this.passHitCooldown--;
			return;
		}
		if (this.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
			target.invulnerableTime = 0;
			// 冲撞按状态乘算：平时 ×1.5，血量一半以下 ×2.25
			float damage = (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) * this.chargeMultiplier());
			target.hurt(this.damageSources().mobAttack(this), damage);
			this.passHitCooldown = 10;
		}
	}

	/** 弹幕维持恒定速度 + 寿命 + Boss 死亡时清理 */
	/** 钻在地底时：从玩家脚下四周的土里往上一轮沙弹 */
	private void upwardBarrage(LivingEntity target, int count) {
		for (int i = 0; i < count; i++) {
			double angle = (Math.PI * 2.0 / count) * i + this.random.nextDouble() * 0.5;
			double radius = 1.5 + this.random.nextDouble() * 2.5;
			double x = target.getX() + Math.cos(angle) * radius;
			double z = target.getZ() + Math.sin(angle) * radius;
			// 从玩家脚下一路往上找第一个空气方块，避免弹射物生成在方块里直接卡死
			BlockPos spawnPos = BlockPos.containing(x, target.getY() - 1.0, z);
			for (int guard = 0; guard < 6 && !this.level().isEmptyBlock(spawnPos); guard++) {
				spawnPos = spawnPos.above();
			}
			double y = spawnPos.getY() + 0.05;

			SandBlastEntity blast = new SandBlastEntity(CrossboundModEntities.SAND_BLAST.get(), this, this.level());
			blast.setPos(x, y, z);
			blast.setNoGravity(true);
			blast.setSilent(true);
			blast.pickup = AbstractArrow.Pickup.DISALLOWED;
			blast.setBaseDamage(sandBlastDamage(this.level().getDifficulty()));
			blast.setKnockback(1);
			Vec3 dir = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0).subtract(x, y, z).normalize();
			blast.setDeltaMovement(dir.scale(BARRAGE_SPEED));
			this.level().addFreshEntity(blast);
			this.barrages.add(blast);
		}
		this.playSound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, 1.0F, 0.8F);
	}

	private void tickBarrage() {
		if (this.barrages.isEmpty()) return;
		if (!this.isAlive()) {
			discardBarrage();
			return;
		}
		// CopyOnWriteArrayList 的迭代器不支持 remove()，遍历快照、用 remove(Object) 删
		for (SandBlastEntity blast : this.barrages) {
			if (blast.isRemoved() || !blast.isAlive() || blast.tickCount > 100) {
				blast.discard();
				this.barrages.remove(blast);
				continue;
			}
			// 已经插进方块的不要再拉出来重新发射，直接销毁
			if (blast.isStuckInGround()) {
				blast.discard();
				this.barrages.remove(blast);
				continue;
			}
			Vec3 v = blast.getDeltaMovement();
			double len = v.length();
			if (len < 1.0E-3) {
				blast.discard();
				this.barrages.remove(blast);
				continue;
			}
			blast.setDeltaMovement(v.scale(BARRAGE_SPEED / len));
		}
	}

	private void discardBarrage() {
		for (SandBlastEntity blast : this.barrages) blast.discard();
		this.barrages.clear();
	}

	// ------------------------------------------------------------------
	// 每 tick
	// ------------------------------------------------------------------

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(DATA_HEAD_PITCH, 0.0F);
		this.entityData.define(DATA_HEAD_YAW, 0.0F);
		this.entityData.define(DATA_NUISANCE, false);
	}

	/**
	 * 钻地时不受伤：方块内窒息（in_wall）与溺水（drown）都免疫。
	 * 这两条只是「待在方块里」的持续伤害，不是战斗伤害。
	 */
	@Override
	public boolean isInvulnerableTo(DamageSource source) {
		if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.DROWN)) return true;
		return super.isInvulnerableTo(source);
	}

	/** 头部俯仰（度，供渲染器使用） */
	public float getHeadPitch() {
		return this.entityData.get(DATA_HEAD_PITCH);
	}

	/** 头部偏航（度，供渲染器使用） */
	public float getHeadYaw() {
		return this.entityData.get(DATA_HEAD_YAW);
	}

	public void tick() {
		super.tick();
		this.setNoGravity(true);
		this.noPhysics = true;

		this.headPitchO = this.headPitch;
		this.headYawO = this.headYaw;
		if (this.level().isClientSide()) {
			this.headPitch = this.entityData.get(DATA_HEAD_PITCH);
			this.headYaw = this.entityData.get(DATA_HEAD_YAW);
		}

		if (this.level().isClientSide()) return;
		if (this.isInvisible()) this.setInvisible(false);

		this.tickBarrage();
		spawnSegmentsIfNeeded();
		// 体节会把伤害转给头部，血条必须在这里刷，不能依赖 customServerAiStep（实体是 setNoAi(true)）
		this.bossInfo.setProgress(Math.max(0.0F, this.getHealth() / Math.max(1.0F, this.getMaxHealth())));

		if (this.burrowCooldown > 0) this.burrowCooldown--;
		if (this.pierceCleanupTimer++ > 200) {
			this.pierceCleanupTimer = 0;
			if (this.pierceHits.size() > 512) this.pierceHits.clear();
		}

		if (this.tickCount > 100 && this.tickCount % 20 == 0) {
			if (findPlayers(160.0).isEmpty()) {
				emptyPlayerTicks += 20;
				if (emptyPlayerTicks >= 200) this.discard();
			} else {
				emptyPlayerTicks = 0;
			}
		}

		LivingEntity target = this.getTarget();
		if (target == null || !target.isAlive()) {
			// 目标死亡 = 战斗结束：附近没有别的活人就直接消失
			if (target != null && !target.isAlive()) {
				List<Player> survivors = findPlayers(64.0);
				if (survivors.isEmpty()) {
					this.vanish();
					return;
				}
				this.setTarget(survivors.get(0));
			}
			if (this.targetScanCooldown-- <= 0) {
				this.targetScanCooldown = 10;
				List<Player> players = findPlayers(64.0);
				this.setState(0);
				if (!players.isEmpty()) this.setTarget(players.get(0));
			}
			this.updateSegmentChain();
			return;
		}

		// 目标连续 5 秒不在沙漠 => 狂暴（wiki：离开沙漠会让荒漠灾虫狂暴）
		if (this.isInDesert(target)) {
			if (this.outsideDesertTicks > 0) this.outsideDesertTicks -= 2;
			if (this.outsideDesertTicks < 0) this.outsideDesertTicks = 0;
		} else if (this.outsideDesertTicks < 300) {
			this.outsideDesertTicks++;
		}
		if (!this.enraged && this.outsideDesertTicks >= 100) this.enterEnrage();

		// wiki：离玩家超过 125 格会被强制掉头回来
		if (this.distanceTo(target) > 125.0F) {
			this.setState(0);
			this.lookAtPos(target.position(), 180.0F, 180.0F);
		}

		// wiki：50% 血分裂
		this.tickSplitPhase(target);
		if (this.splitActive) {
			// 本体「不存在」：只维护链路位置，不推进任何攻击状态
			this.updateSegmentChain();
			return;
		}

		if (this.stateTimer > 240) this.setState(1);

		this.stateTimer++;
		this.ticksSinceCharge++;
		boolean manualMove = false;
		Vec3 targetLookPos = target.position();

		switch (this.attackState) {
			case 0: // 追击（恒速）
				targetLookPos = target.position();
				if (this.distanceTo(target) < 6.0 && this.stateTimer > 20) this.setState(1);
				else if (this.stateTimer > 140) this.setState(1);
				break;

			case 1: // 下潜：等整条身体（含全部体节）都进地下，才进入决策
				manualMove = true;
				// 恒速：朝「玩家脚下 4 格」走一步，不再用 6% 插值（插值会随距离变快）
				this.stepToward(new Vec3(target.getX(), Math.max(this.getY() - this.moveSpeed(), target.getY() - 4.0), target.getZ()));
				// 整个人已经钻到玩家脚下时，从土里往上打沙弹
				if (this.getY() <= target.getY() - 2.0 && this.stateTimer > 10 && this.stateTimer % 15 == 0) {
					this.upwardBarrage(target, 6);
				}
				if (this.getY() <= target.getY() - 3.0
						&& (this.allSegmentsBuried(target.getY() - 0.5) || this.stateTimer > 80)) {
					this.setState(2);
				}
				break;

			case 2: // 地下决策
				targetLookPos = new Vec3(target.getX(), target.getY() - 4.0, target.getZ());
				if (this.stateTimer > 15) {
					if (this.firstAttack) {
						// 召唤后的第一击必定是「从地下冲出」
						this.firstAttack = false;
						this.setState(10);
						startDash(target, 8);
						break;
					}
				// 钻地齐射：血量过半后每 10 秒来一次（计时在顶点重置）
				float healthRatio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
				if (this.burrowCooldown <= 0 && healthRatio <= 0.5F && !this.nuisance) {
					this.setState(30);
					break;
				}
				// 太久没冲撞就强制来一次，避免概率上一直抽不到（狂暴后阈值更短）
				boolean forceCharge = this.ticksSinceCharge > (this.enraged ? 100 : 160);
					int roll = this.random.nextInt(20);
					if (forceCharge || roll < 13) {
						// 65%：横向冲撞（起冲在状态 20 里，先对齐 Y）
						this.ticksSinceCharge = 0;
						this.dashBudget = 0;
						this.setState(20);
					} else if (roll < 17 && this.getY() < target.getY() - 1.0) {
						// 20%：从地下冲出
						this.setState(10);
						startDash(target, 8);
					} else {
						// 15%：拱形
						this.setState(6);
					}
				}
				break;

			// ---------------- 拱形 ----------------
			case 6:
				manualMove = true;
				// 起手：原地蓄力。原来是 setPos 到玩家周围 10 格的随机点，看起来就是「莫名瞬移」
				if (this.stateTimer > 10) {
					Vec3 from = this.position();
					double dx = from.x - target.getX();
					double dz = from.z - target.getZ();
					double span = Math.sqrt(dx * dx + dz * dz);
					if (span < 4.0) {
						// 离玩家太近时随便挑个方向，保证拱形有跨度
						double angle = this.random.nextDouble() * Math.PI * 2;
						dx = Math.cos(angle) * 6.0;
						dz = Math.sin(angle) * 6.0;
						span = 6.0;
					}
					dx /= span;
					dz /= span;
					this.arcStartX = from.x;
					this.arcStartY = from.y;
					this.arcStartZ = from.z;
					// 终点取以玩家为对称点的另一侧，整条弧正好从玩家头顶越过去
					this.arcEndX = target.getX() - dx * span;
					this.arcEndY = target.getY() - 4.0;
					this.arcEndZ = target.getZ() - dz * span;
					this.arcProgress = 0;
					this.setState(7);
				}
				break;

			case 7: {
				manualMove = true;
				if (this.arcProgress >= 1.0) {
					this.setState(1);
					break;
				}
				// 按弧长匀速推进：dp = this.moveSpeed() / |dP/dp|，保证每一 tick 实际位移都是 this.moveSpeed()
				double hx = this.arcEndX - this.arcStartX;
				double hz = this.arcEndZ - this.arcStartZ;
				double horiz = Math.sqrt(hx * hx + hz * hz);
				double dyDp = 12.0 * Math.PI * Math.cos(Math.PI * this.arcProgress);
				double speedPerP = Math.sqrt(horiz * horiz + dyDp * dyDp);
				this.arcProgress = Math.min(1.0, this.arcProgress + this.moveSpeed() / Math.max(speedPerP, 1.0E-3));
				double p = this.arcProgress;
				double x = this.arcStartX + (this.arcEndX - this.arcStartX) * p;
				double z = this.arcStartZ + (this.arcEndZ - this.arcStartZ) * p;
				double y = this.arcStartY + 12.0 * Math.sin(Math.PI * p);
				this.setPos(x, y, z);
				if (this.stateTimer % 4 == 0 && this.stateTimer < 35) shootTrackingProjectile(target);
				break;
			}

			// ---------------- 横向冲撞：先把 Y 对齐玩家，再水平撞过去 ----------------
			case 20:
				manualMove = true;
				{
					double wantY = target.getY() + 1.0;
					if (this.dashBudget == 0) {
						// 还没起冲：先把自己抬/降到玩家高度，并把视线摆平
						this.lookAtPos(new Vec3(target.getX(), this.getY() + this.getEyeHeight(), target.getZ()), 30f, 30f);
						if (Math.abs(wantY - this.getY()) > 0.5) {
							this.setPos(this.getX(), this.getY() + Math.signum(wantY - this.getY()) * this.moveSpeed(), this.getZ());
							break;
						}
						startDash(target, 24);
					}
					continueDash();
					this.passThroughDamage(target);
					if (dashFinished()) this.setState(1);
				}
				break;

			// ---------------- 冲出 → 等全身离地 → 空中盘旋喷吐 → 向下冲撞 ----------------
			case 10:
				manualMove = true;
				if (!dashFinished()) {
					continueDash();
					this.passThroughDamage(target);
				} else if (!this.allSegmentsAbove(target.getY() + 0.5) && this.stateTimer < 100) {
					// 头出来了但身体还在土里：继续往上爬，速度同样恒为 this.moveSpeed()
					this.setPos(this.getX(), this.getY() + this.moveSpeed(), this.getZ());
				} else {
					this.orbitAngle = this.random.nextDouble() * Math.PI * 2;
					this.setState(11);
				}
				break;

			case 11: // 空中盘旋 + 喷吐（绕玩家转圈，不是悬停）
				manualMove = true;
				double radius = 6.0;
				// 恒速：角速度 = 线速度 / 半径，这样每 tick 的切线位移正好是 this.moveSpeed()
				this.orbitAngle += this.moveSpeed() / radius;
				this.stepToward(new Vec3(
						target.getX() + Math.cos(this.orbitAngle) * radius,
						target.getY() + 5.0,
						target.getZ() + Math.sin(this.orbitAngle) * radius));
				this.lookAtPos(target.position(), 30f, 30f);
				if (this.stateTimer % 4 == 0 && this.stateTimer < 60) shootTrackingProjectile(target);
				if (this.stateTimer > 60) {
					this.setState(14);
					startDash(target, 8);
				}
				break;

			case 14: // 向下冲撞：从空中沿两点一线扎下去
				manualMove = true;
				continueDash();
				this.passThroughDamage(target);
				if (dashFinished()) this.setState(1);
				break;

			// ---------------- 钻地齐射（<50% 血，每 10 秒）：沉地 → 冲到玩家上方 37.5 格 → 顶点齐射 → 扎回去 ----------------
			case 30: // 沉入地下
				manualMove = true;
				this.stepToward(new Vec3(target.getX(), target.getY() - 12.0, target.getZ()));
				if (this.getY() <= target.getY() - 8.0 || this.stateTimer > 40) this.setState(31);
				break;

			case 31: // 一路冲上高空
				manualMove = true;
				this.stepToward(new Vec3(target.getX(), target.getY() + BURROW_APEX_HEIGHT, target.getZ()));
				if (Math.abs(this.getY() - (target.getY() + BURROW_APEX_HEIGHT)) < 1.0 || this.stateTimer > 140) {
					this.burrowCooldown = BURROW_COOLDOWN_TICKS; // wiki：计时在顶点重置
					this.apexVolley(target);
					this.setState(32);
				}
				break;

			case 32: // 顶点停顿一拍
				manualMove = true;
				if (this.stateTimer > 8) this.setState(33);
				break;

			case 33: // 扎回地下，回到常规循环
				manualMove = true;
				this.stepToward(new Vec3(target.getX(), target.getY() - 6.0, target.getZ()));
				if (this.getY() <= target.getY() - 5.0 || this.stateTimer > 60) this.setState(1);
				break;
		}

		if (!manualMove) {
			this.lookAtPos(targetLookPos, 30f, 30f);
			Vec3 dir = this.getForward().normalize();
			dir = new Vec3(dir.x, Mth.clamp(dir.y, -0.75, 0.75), dir.z).normalize();
			double ny = Math.max(this.getY() + dir.y * this.moveSpeed(), this.level().getMinBuildHeight() + 2.0);
			this.setPos(this.getX() + dir.x * this.moveSpeed(), ny, this.getZ() + dir.z * this.moveSpeed());
		}

		this.updateSegmentChain();
	}

	private void spawnSegmentsIfNeeded() {
		if (this.tickCount <= 10 || this.tickCount % 20 != 0) return;
		this.bodySegments.removeIf(seg -> !seg.isAlive() || seg.isRemoved());
		if (!this.bodySegments.isEmpty()) return;

		Entity prev = this;
		Vec3 dir = this.getForward().normalize().scale(-SEGMENT_INTERVAL);
		Vec3 pos = this.position();
		int total = segmentCount();
		for (int i = 0; i < total; i++) {
			pos = pos.add(dir);
			DesertScourgeBodyEntity seg = this.createBodySegment();
			seg.setPos(pos.x, pos.y, pos.z);
			seg.segmentInternal = this.SEGMENT_INTERVAL;
			seg.setSegmentInfo(i, total);
			seg.setNuisanceSegment(this.nuisance);
			seg.setHead(this);
			seg.setLastSegment(prev);
			this.level().addFreshEntity(seg);
			this.bodySegments.add(seg);
			prev = seg;
		}
		this.resetSegmentStates(total);
		this.wormTrail.invalidate();
	}

	/** 节数变化时重置逐节状态（照抄 DestroyerBody.exposed/ascending 的初值语义：全部当作还埋在土里） */
	/** 采样点是否落在实心方块里（对应 DestroyerBody 里的 head.isSolid(Vec3)） */
	private boolean isSolidAt(net.minecraft.world.phys.Vec3 p) {
		net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(p);
		net.minecraft.world.level.block.state.BlockState state = this.level().getBlockState(pos);
		if (state.isAir()) return false;
		return !state.getCollisionShape(this.level(), pos).isEmpty();
	}

	/** Mth.wrapDegrees，毁灭者 wrapRoll 就是它 */
	private static float wrapRoll(float angle) {
		return net.minecraft.util.Mth.wrapDegrees(angle);
	}

	/** 照抄 DestroyerBody.followRoll：差角 >=20° 直接跳到 19.99°，否则每 tick 靠拢 18% */
	private static float followRoll(float previous, float current) {
		float gap = net.minecraft.util.Mth.wrapDegrees(previous - current);
		float step = Math.abs(gap) >= 20.0F ? gap - Math.copySign(19.99F, gap) : gap * 0.18F;
		return net.minecraft.util.Mth.wrapDegrees(current + step);
	}

	private void resetSegmentStates(int count) {
		this.segExposed = new boolean[count];
		this.segAscending = new boolean[count];
		this.segRoll = new float[count];
	}

	/** 每 tick 把整条体节摆到轨迹上：位置 = 弧长采样点，朝向 = 该点切线 */
	private void updateSegmentChain() {
		// 头部俯仰：跟着链条切线走（抬头/低头），并对齐到 25%/tick 的平滑
		float chainPitch = 0.0F;
		net.minecraft.world.phys.Vec3 headTangent = this.wormTrail.headTangent();
		if (headTangent != null && headTangent.lengthSqr() > 1.0E-7) {
			double horiz = Math.sqrt(headTangent.x * headTangent.x + headTangent.z * headTangent.z);
			chainPitch = (float) (-Math.atan2(headTangent.y, Math.max(horiz, 1.0E-7)) * (180.0 / Math.PI));
			// 偏航也跟着切线：头朝游动方向。
			// 但垂直俯冲/上冲时切线的水平分量≈0，x/z 全是浮点噪声，算出来的 yaw 是随机的，
			// 头会当场甩成侧面 90°。所以水平分量太小时直接保持上一个朝向，不更新。
			double lenH = Math.sqrt(headTangent.x * headTangent.x + headTangent.z * headTangent.z);
			double len3 = headTangent.length();
			if (lenH > Math.max(0.12, len3 * 0.25)) {
				this.updateHeadYaw((float) (Math.atan2(-headTangent.x / lenH, headTangent.z / lenH) * (180.0 / Math.PI)));
			} else {
				// 纯垂直运动：只补插值初始化，不改朝向
				this.ensureHeadYawInit();
			}
		} else {
			// 悬停/刚生成时没有切线：保持当前朝向，绝不回退到「盯着玩家」
			this.ensureHeadYawInit();
		}
		// 位移方向：每 4 tick 取一次位移向量，悬停时它比链条切线更可靠（切线在悬停时几乎水平）
		this.pitchSampleTimer++;
		float motionPitch = 0.0F;
		if (this.pitchSampleTimer >= 4) {
			this.pitchSampleTimer = 0;
			if (this.pitchSamplePos != null) {
				net.minecraft.world.phys.Vec3 d = this.position().subtract(this.pitchSamplePos);
				double h = Math.sqrt(d.x * d.x + d.z * d.z);
				if (d.lengthSqr() > 1.0E-4) {
					motionPitch = (float) (-Math.atan2(d.y, Math.max(h, 1.0E-7)) * (180.0 / Math.PI));
				}
			}
			this.pitchSamplePos = this.position();
		}
		// 两个来源取绝对值更大的那个：上升时二者一致，平移/悬停时靠位移决定
		float target = Math.abs(motionPitch) > Math.abs(chainPitch) ? motionPitch : chainPitch;
		this.headPitch += (target - this.headPitch) * 0.25F;
		if (!this.level().isClientSide()) {
			this.entityData.set(DATA_HEAD_PITCH, this.headPitch);
			this.entityData.set(DATA_HEAD_YAW, this.headYaw);
		}
		if (this.bodySegments.isEmpty()) return;
		java.util.List<net.crossbound.util.WormTrail.Sample> samples = this.wormTrail.sample(
				this.position(), this.bodySegments.size(), this.SEGMENT_INTERVAL, this.getForward().normalize().scale(-1.0), HEAD_GAP);
		for (int i = 0; i < this.bodySegments.size(); i++) {
			DesertScourgeBodyEntity seg = this.bodySegments.get(i);
			if (seg == null || seg.isRemoved()) continue;
			net.crossbound.util.WormTrail.Sample sample = samples.get(i);
			if (i >= this.segExposed.length) this.resetSegmentStates(this.bodySegments.size());

			// —— 以下逐句对照 DestroyerBody.update() ——
			// 1) 这一段是否露在外面（isSolid(Vec3) 的反面）
			boolean wasExposed = this.segExposed[i];
			boolean exposed = !this.isSolidAt(sample.position());
			// 2) 从"埋着"变"露天" -> 标记为正在上升
			if (!this.segExposed[i] && exposed) this.segAscending[i] = true;
			// 3) 已经上升过、又开始下沉（采样点 y 不高于节身 y）-> 结束上升状态
			if (exposed && this.segAscending[i] && sample.position().y <= seg.getY()) this.segAscending[i] = false;

			// 4) 滚筒：露在外面且不在上升 -> 自己慢慢回正；否则跟随前一节（两节差角上限 20°）
			float roll;
			if (exposed && !this.segAscending[i]) {
				roll = wrapRoll(this.segRoll[i] + wrapDegrees(-this.segRoll[i]) * 0.18F);
			} else {
				roll = followRoll(i == 0 ? 0.0F : this.segRoll[i - 1], this.segRoll[i]);
			}
			this.segRoll[i] = roll;
			this.segExposed[i] = exposed;

			seg.moveToChain(sample.position(), sample.tangent(), roll, exposed);

			// 5) 破土音：服务端 + 这一节刚露头（上一帧还埋着）。毁灭者用的是 playVentOpeningSound，同理。
			if (!this.level().isClientSide() && exposed && !wasExposed) {
				this.level().playSound(null, sample.position().x, sample.position().y, sample.position().z,
						net.minecraft.sounds.SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.55F, 0.85F);
			}
		}
	}

	/** 首次出现时用实体 yaw 对齐一次，之后就不再被实体朝向牵着走 */
	private void ensureHeadYawInit() {
		if (!this.headYawInit) {
			this.updateHeadYaw(this.getYRot());
		}
	}

	/** 头部偏航平滑：首帧直接对齐（否则开局会拧一下），之后 25%/tick */
	private void updateHeadYaw(float targetYaw) {
		if (!this.headYawInit) {
			this.headYaw = targetYaw;
			this.headYawO = targetYaw;
			this.headYawInit = true;
			return;
		}
		float delta = net.minecraft.util.Mth.wrapDegrees(targetYaw - this.headYaw);
		this.headYaw = net.minecraft.util.Mth.wrapDegrees(this.headYaw + delta * 0.25F);
	}

	private void lookAtPos(Vec3 target, float yawSpeed, float pitchSpeed) {
		double d0 = target.x - this.getX();
		double d1 = target.y - (this.getY() + this.getEyeHeight());
		double d2 = target.z - this.getZ();
		double d3 = Math.sqrt(d0 * d0 + d2 * d2);

		float targetYaw = (float) (Math.atan2(d2, d0) * (180D / Math.PI)) - 90.0F;
		float targetPitch = (float) (-(Math.atan2(d1, d3) * (180D / Math.PI)));

		this.setYRot(rotlerp(this.getYRot(), targetYaw, yawSpeed));
		this.setXRot(rotlerp(this.getXRot(), targetPitch, pitchSpeed));
	}

	private float rotlerp(float angle, float targetAngle, float maxChange) {
		float f = wrapDegrees(targetAngle - angle);
		if (f > maxChange) f = maxChange;
		if (f < -maxChange) f = -maxChange;
		return angle + f;
	}

	private float wrapDegrees(float angle) {
		angle = angle % 360.0F;
		if (angle >= 180.0F) angle -= 360.0F;
		if (angle < -180.0F) angle += 360.0F;
		return angle;
	}

	private void shootTrackingProjectile(LivingEntity target) {
		this.shootTrackingProjectile(target, 0.0F);
	}

	/** yawOffsetDeg：水平方向偏几度（顶点齐射用它铺开一个扇面） */
	private void shootTrackingProjectile(LivingEntity target, float yawOffsetDeg) {
		Vec3 origin = this.position().add(0.0, this.getBbHeight() * 0.5, 0.0);
		Vec3 dir = target.getEyePosition().subtract(origin).normalize();
		if (yawOffsetDeg != 0.0F) dir = dir.yRot(yawOffsetDeg * ((float) Math.PI / 180.0F));

		SandBlastEntity blast = new SandBlastEntity(CrossboundModEntities.SAND_BLAST.get(), this, this.level());
		blast.setPos(origin.x, origin.y, origin.z);
		blast.setNoGravity(true);
		blast.setSilent(true);
		blast.pickup = AbstractArrow.Pickup.DISALLOWED;
		blast.setBaseDamage(sandBlastDamage(this.level().getDifficulty()));
		blast.setKnockback(1);
		blast.setDeltaMovement(dir.scale(BARRAGE_SPEED));
		this.level().addFreshEntity(blast);
		this.barrages.add(blast);
		this.playSound(net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, 1.0F, 1.0F);
	}

	@Override
	public void die(DamageSource source) {
		// 掉落物要落在「离玩家最近的体节」上（wiki 行为），必须在 super.die 之前算好
		this.deathAnchor = this.computeDeathAnchor();
		super.die(source);
		discardBarrage();
		if (this.level().isClientSide()) return;
		// 本体死亡：每一节按原版生物的方式倒下、消失（不炸）
		for (DesertScourgeBodyEntity body : this.bodySegments) {
			// 头部一死，体节立刻隐身（否则死亡动画会让二十多节在原地残留一会儿）。
			// 同时 dieLikeVanilla() 会把 head 置空，体节 tick 里那段接触伤害随即不再执行。
			body.setInvisible(true);
			body.dieLikeVanilla();
		}
		this.bodySegments.clear();
		if (this.nuisance) return;
		this.broadcastBossMessage("%s已被打败！");
	}

	/** 本体直接掉珍珠碎片 25–30（wiki：Desert Scourge 本体 100% 掉 25-30 个，独立于宝藏袋） */
	private void dropPearlShards() {
		if (!(this.level() instanceof net.minecraft.server.level.ServerLevel)) return;
		int count = 25 + this.random.nextInt(6);
		net.minecraft.world.item.Item pearl = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("crossbound", "pearl_shard"));
		if (pearl == null) return;
		net.minecraft.world.phys.Vec3 at = this.deathAnchor != null ? this.deathAnchor : this.position();
		for (int i = 0; i < count; i++) {
			net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(
					this.level(), at.x + (this.random.nextDouble() - 0.5D), at.y + 0.3D + this.random.nextDouble() * 0.3D,
					at.z + (this.random.nextDouble() - 0.5D), new net.minecraft.world.item.ItemStack(pearl));
			this.level().addFreshEntity(item);
		}
	}
	/** 与汇流一致的战场广播：message.confluence.boss_spawn / boss_leave（没装汇流时退回自带文案） */
	/**
	 * 两条播报文字的颜色：直接照泰拉原版的做法。
	 *
	 * <p>泰拉里 "%s has awoken!" / "%s has been defeated!" 这两句是
	 * {@code Main.NewText(text, 50, 255, 130)} 发的 —— RGB(50,255,130) 的青绿色，
	 * 不是纯白。这里用同一个色值，避免和原版聊天栏的白字混在一起。</p>
	 */
	private static final int BOSS_MESSAGE_COLOR = 0xAF4BFF; // = 汇流 GlobalColors.EVENT（11488255）

	private void broadcastBossMessage(String text) {
		if (this.level().isClientSide()) return;
		net.minecraft.network.chat.Style style = net.minecraft.network.chat.Style.EMPTY
				.withColor(net.minecraft.network.chat.TextColor.fromRgb(BOSS_MESSAGE_COLOR));
		// 汇流的实现（org.confluence.lib.api.entity.Boss 的静态 sendBossMessage）是：
		// Component.translatable(key, name).withColor(GlobalColors.EVENT.get()).withStyle(ChatFormatting.BOLD)
		// —— 没有 withFont，字形差异来自 BOLD（原版粗体是把同一张字形右移 1px 重画），不是自定义字体。
		style = style.applyFormat(net.minecraft.ChatFormatting.BOLD);
		net.minecraft.network.chat.Component msg = net.minecraft.network.chat.Component
				.literal(String.format(text, this.getDisplayName().getString()))
				.withStyle(style);
		// 注意：不能用 findPlayers —— 它按 isValidTarget 过滤掉创造/旁观，测试时人多半在创造模式，会一条都看不到。
		for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(160.0D),
				player -> player.isAlive() && !player.isSpectator())) {
			p.displayClientMessage(msg, false);
		}
	}
	/** 找离最近玩家最近的那一节体节，作为掉落物落点 */
	private net.minecraft.world.phys.Vec3 computeDeathAnchor() {
		Player nearest = null;
		double best = Double.MAX_VALUE;
		for (Player p : this.findPlayers(128.0)) {
			double d = this.distanceToSqr(p);
			if (d < best) {
				best = d;
				nearest = p;
			}
		}
		if (nearest == null) return this.position();
		DesertScourgeBodyEntity closest = null;
		double bestSeg = Double.MAX_VALUE;
		for (DesertScourgeBodyEntity seg : this.bodySegments) {
			if (seg == null || seg.isRemoved()) continue;
			double d = seg.distanceToSqr(nearest);
			if (d < bestSeg) {
				bestSeg = d;
				closest = seg;
			}
		}
		return closest != null ? closest.position() : this.position();
	}

	@Override
	protected void dropAllDeathLoot(DamageSource source) {
		super.dropAllDeathLoot(source);
		if (this.level().isClientSide() || this.deathAnchor == null) return;
		// 原版把掉落物丢在头部位置，这里挪到最近体节
		for (net.minecraft.world.entity.item.ItemEntity item : this.level().getEntitiesOfClass(
				net.minecraft.world.entity.item.ItemEntity.class, this.getBoundingBox().inflate(8.0))) {
			if (item.tickCount <= 2) {
				item.moveTo(this.deathAnchor.x, this.deathAnchor.y + 0.2, this.deathAnchor.z, item.getYRot(), 0.0F);
			}
		}
		this.dropPearlShards();
	}

	/** 战斗结束（玩家死亡 / 全部离开）：体节消散，血条清空，本体直接移除 */
	private void vanish() {
		if (this.level().isClientSide()) return;
		for (DesertScourgeBodyEntity body : this.bodySegments) {
			body.discard();
		}
		this.bodySegments.clear();
		discardBarrage();
		for (ServerPlayer p : List.copyOf(this.bossInfo.getPlayers())) this.bossInfo.removePlayer(p);
		this.discard();
	}

	/** 死亡音效放大到 10 倍音量（约 160 格），保证战斗中的玩家都听得到 */
	@Override
	public void playSound(SoundEvent sound, float volume, float pitch) {
		if (sound != null && sound.equals(this.getDeathSound())) volume = 10.0F;
		super.playSound(sound, volume, pitch);
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		super.remove(reason);
		if (!this.level().isClientSide()) {
			discardBarrage();
			for (DesertScourgeBodyEntity body : bodySegments) body.discard();
			bodySegments.clear();
		}
	}

	@Override
	public boolean hurt(DamageSource damagesource, float amount) {
		if (damagesource.is(DamageTypes.FALL) || damagesource.is(DamageTypes.CACTUS) ||
				damagesource.is(DamageTypes.DROWN) || damagesource.is(DamageTypes.FALLING_ANVIL) ||
				damagesource.is(DamageTypes.DRAGON_BREATH) || damagesource.is(DamageTypes.IN_WALL)) return false;
		// 爆炸物只吃 33%（wiki：荒漠灾虫对爆炸有抗性）
		if (damagesource.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) amount *= 0.33F;
		// 穿透弹幕：同一发弹丸每穿过一个体节，后续伤害 -12%，第 8 次之后最低 20%
		if (damagesource.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile proj
				&& proj.getOwner() instanceof Player) {
			int hits = this.pierceHits.getOrDefault(proj.getUUID(), 0);
			amount *= Math.max(0.2F, 1.0F - 0.12F * hits);
			this.pierceHits.put(proj.getUUID(), hits + 1);
		}
		return super.hurt(damagesource, amount);
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		// 与汇流一致：Boss 统一用 confluence:routine_hurt（没装汇流时回落到原版受伤音）
		return net.crossbound.util.CrossboundSoundsRef.routineHurt();
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.tryParse("crossbound:desertscourgedeath"));
	}

	@Override
	public boolean causeFallDamage(float l, float d, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean canChangeDimensions() {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossInfo.removePlayer(player);
	}

	@Override
	public void customServerAiStep() {
		super.customServerAiStep();
		this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.5);
		builder = builder.add(Attributes.FLYING_SPEED, 0.5);
		builder = builder.add(Attributes.MAX_HEALTH, 1150);
		builder = builder.add(Attributes.ARMOR, 7);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 9);
		builder = builder.add(Attributes.FOLLOW_RANGE, 300);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1000);
		builder = builder.add(Attributes.ATTACK_KNOCKBACK, 0.5);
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
