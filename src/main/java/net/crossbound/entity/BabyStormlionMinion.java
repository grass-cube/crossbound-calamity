package net.crossbound.entity;

import net.minecraft.world.phys.AABB;

import net.crossbound.entity.goal.BabyStormlionAttackGoal;
import net.crossbound.entity.goal.BabyStormlionIdleGoal;
import net.crossbound.init.CrossboundExtraMinions;
import org.confluence.mod.common.summoner.attachmentEntity.AttachmentEntityGoalSelector;
import org.confluence.mod.common.summoner.minion.GroundMinion;
import org.confluence.mod.common.summoner.minion.MinionSlotType;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/**
 * 幼年风暴蚁狮（召唤物）。
 *
 * <p>走汇流的 {@code GroundMinion}（AttachmentEntity 系的走路基类：moveTo/flyTo、方块碰撞、isWalking 状态），
 * 不是 Minecraft 实体 —— 没有 EntityType、不进 level 实体表，由 {@code SummonerHelper} 存在玩家身上，
 * 由 {@code AttachmentEntityRenderDispatcher} 渲染。
 *
 * <p>模型：{@code crossbound:geo/entity/baby_stormlion.geo.json}（10 骨 59 方块，31×19×48 单位），
 * 贴图 {@code crossbound:textures/entity/baby_stormlion.png}，动画 idle / walk 两段。
 */
public class BabyStormlionMinion extends GroundMinion {
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");

	public BabyStormlionMinion() {
		super(CrossboundExtraMinions.BABY_STORMLION);
		this.setSlotType(MinionSlotType.Minion);
		this.setSlotCost(1);
	}

	@Override
	public int getSearchDistance() {
		return 24;
	}

	@Override
	public AABB getBlockCollisionBox() {
		// 模型 31×19×48 单位（≈1.9×1.2×3.0 格），渲染按 0.30 缩放，碰撞箱按缩放后的体积给
		return new AABB(-0.3D, 0.0D, -0.45D, 0.3D, 0.38D, 0.45D);
	}

	@Override
	public void registerGoals(AttachmentEntityGoalSelector selector) {
		selector.addGoal(0, new BabyStormlionAttackGoal(this));
		selector.addGoal(1, new BabyStormlionIdleGoal(this));
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "baby_stormlion", 4, this::animate));
	}

	private PlayState animate(AnimationState<BabyStormlionMinion> state) {
		state.getController().transitionLength(4);
		return state.setAndContinue(this.isWalking() ? WALK : IDLE);
	}
}
