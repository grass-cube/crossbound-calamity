package net.crossbound.block;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.crossbound.block.entity.DesertScourgeRelicBlockEntity;

/**
 * 荒漠灾虫圣物方块。
 *
 * <p>结构逐条照抄汇流的 {@code org.confluence.mod.common.block.common.RelicBlock}：
 * <ul>
 *   <li>{@code extends HorizontalDirectionalBlock implements EntityBlock} —— 朝向走方块状态
 *       {@code FACING}，不再塞进方块实体；</li>
 *   <li>属性 {@code Properties.copy(Blocks.GOLD_BLOCK).lightLevel(state -> 7)} ——
 *       硬度 3 / 抗爆 6 / 需要镐子 / 金属音，亮度 7；</li>
 *   <li>碰撞箱与选中框是 3/16~13/16 的窄柱、整格高；</li>
 *   <li>{@code getRenderShape} 返回 {@code ENTITYBLOCK_ANIMATED} —— 原版不画方块模型，
 *       全交给 GeckoLib 的方块实体渲染器；</li>
 *   <li>没有容器、没有红石、没有含水（汇流那版也没有）。</li>
 * </ul>
 */
public class DesertScourgeRelicBlock extends HorizontalDirectionalBlock implements EntityBlock {

	/** 和汇流圣物一样：3/16 ~ 13/16 的窄柱子，高度整整一格。 */
	private static final VoxelShape SHAPE = Shapes.box(0.1875D, 0.0D, 0.1875D, 0.8125D, 1.0D, 0.8125D);

	public DesertScourgeRelicBlock() {
		super(Properties.copy(Blocks.GOLD_BLOCK).lightLevel(state -> 7));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	/** 放置时朝向玩家（和汇流一致：取玩家水平朝向的反方向）。 */
	@Override
	@Nullable
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	@Nullable
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DesertScourgeRelicBlockEntity(pos, state);
	}
}
