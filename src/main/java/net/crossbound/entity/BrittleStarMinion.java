package net.crossbound.entity;

import net.crossbound.entity.goal.BrittleStarAttackGoal;
import net.crossbound.entity.goal.BrittleStarIdleGoal;
import net.crossbound.init.CrossboundExtraMinions;
import org.confluence.mod.common.summoner.LyraStreamCodecs;
import org.confluence.mod.common.summoner.attachmentEntity.AttachmentEntityGoalSelector;
import org.confluence.mod.common.summoner.attachmentEntity.SyncFieldDispatcher;
import org.confluence.mod.common.summoner.minion.MinionSlotType;
import org.confluence.mod.common.summoner.minion.MomentumMinion;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * 海蛇尾（Brittle Star，召唤物）。
 *
 * <p>走汇流的 {@link MomentumMinion}（有 velocity / drag / gravity 的飞行基类，小鬼 ImpMinion 就是它）：
 * 待机悬停在主人头顶，攻击时朝目标冲撞。冲撞命中 4 次后碎裂，短暂再生期间回到主人身边不再出击
 * （灾厄原文：dashes until it shatters, starfish will quickly regenerate after shattering）。
 *
 * <p>模型：{@code crossbound:geo/entity/brittle_star.geo.json}（15 骨 36 方块，3.74×1.73×9.0 单位），
 * 贴图 {@code crossbound:textures/entity/brittle_star.png}（64×64），动画 idle(2.5s) / attack(0.72s)。
 */
public class BrittleStarMinion extends MomentumMinion {
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("attack");

	/** 冲撞动画持续 tick（与 ImpMinion 的 18 一致） */
	public static final int ATTACK_ANIM_TICKS = 18;
	/** 碎裂前可命中次数 */
	public static final int SHATTER_HITS = 4;
	/** 碎裂后再生 tick */
	public static final int REGEN_TICKS = 20;

	/** 上一次冲撞的起始 tick，-1 表示从未冲撞（服务端写、同步给客户端放动画） */
	public int attackTime = -1;
	/** 本轮已命中次数 */
	public int hits;
	/** 剩余再生 tick，>0 表示碎裂中 */
	public int regenTicks;

	public BrittleStarMinion() {
		super(CrossboundExtraMinions.BRITTLE_STAR);
		this.setSlotType(MinionSlotType.Minion);
		this.setSlotCost(1);
		// 冲撞后靠 drag 快速减速，别一路飘出去
		this.setDrag(0.80F);
		this.setGravity(0.0F);
	}

	@Override
	public int getSearchDistance() {
		return 20;
	}

	public boolean isDashing() {
		return attackTime >= 0 && getTickCount() - attackTime < ATTACK_ANIM_TICKS;
	}

	public boolean isRegenerating() {
		return regenTicks > 0;
	}

	/** 命中一次；到上限就碎裂并进入再生。返回是否发生碎裂。 */
	public boolean onHitTarget() {
		if (++hits >= SHATTER_HITS) {
			hits = 0;
			regenTicks = REGEN_TICKS;
			return true;
		}
		return false;
	}

	@Override
	protected void registerSyncFields(SyncFieldDispatcher dispatcher) {
		super.registerSyncFields(dispatcher);
		dispatcher.field(LyraStreamCodecs.INT, () -> this.attackTime, value -> this.attackTime = value);
		dispatcher.field(LyraStreamCodecs.INT, () -> this.hits, value -> this.hits = value);
		dispatcher.field(LyraStreamCodecs.INT, () -> this.regenTicks, value -> this.regenTicks = value);
	}

	@Override
	public void registerGoals(AttachmentEntityGoalSelector selector) {
		selector.addGoal(0, new BrittleStarAttackGoal(this));
		selector.addGoal(1, new BrittleStarIdleGoal(this));
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "brittle_star", 3, this::animate));
	}

	private PlayState animate(AnimationState<BrittleStarMinion> state) {
		state.getController().transitionLength(3);
		return state.setAndContinue(this.isDashing() ? ATTACK : IDLE);
	}

	@Override
	public void tick() {
		super.tick();
		if (getLevel().isClientSide()) {
			return;
		}
		if (regenTicks > 0 && --regenTicks == 0) {
			hits = 0;
			attackTime = -1;
		}
	}
}
