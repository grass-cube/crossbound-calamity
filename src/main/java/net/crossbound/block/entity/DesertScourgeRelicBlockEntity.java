package net.crossbound.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.crossbound.init.CrossboundModBlockEntities;

import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 荒漠灾虫圣物的方块实体。
 *
 * <p>照抄汇流 {@code RelicBlock.BEntity}：一个**纯 BlockEntity**（没有容器、没有菜单、没有红石），
 * 只实现 {@link GeoBlockEntity} 并挂一条 idle 控制器播 {@code idle} 动画。</p>
 *
 * <p>汇流那边的写法是
 * {@code controllers.add(new AnimationController<>(this, state -> state.setAndContinue(RAW)))}，
 * 用的是不带名字的默认控制器，这里保持一致。</p>
 */
public class DesertScourgeRelicBlockEntity extends BlockEntity implements GeoBlockEntity {

	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public DesertScourgeRelicBlockEntity(BlockPos pos, BlockState state) {
		super(CrossboundModBlockEntities.DESERT_SCOURGE_RELIC.get(), pos, state);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, state -> state.setAndContinue(IDLE)));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
