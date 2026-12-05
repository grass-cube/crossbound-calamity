package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.crossbound.geckolib.ScourgeOfTheDesertGeoModel;
import net.crossbound.item.ScourgeOfTheDesertItem;

import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * 沙漠之灾的手持渲染。
 *
 * <p>物品模型用的是 <b>{@code forge:separate_transforms}</b>（照汇流的长矛类武器）：
 * {@code perspectives.gui / ground / fixed / head} 指向普通的 {@code item/generated} 模型，
 * 由原版烘焙器直接绘制——所以背包里和其它物品一模一样，不存在任何自定义绘制；
 * 只有手上（第三/第一人称）落回 {@code base.parent = builtin/entity}，才会进到这里画 GeckoLib 模型。</p>
 */
public class ScourgeItemRenderer implements IClientItemExtensions {

	// 定稿的手持姿态（游戏内小键盘实时调出来后写死）。单位：角度为度，位移为方块。
	private static final float HAND_ROLL_DEG = -36.0F;
	private static final float HAND_X = -0.85F;
	private static final float HAND_Y = 0.80F;
	private static final float HAND_Z = 0.0F;

	private BlockEntityWithoutLevelRenderer renderer;

	@Override
	public BlockEntityWithoutLevelRenderer getCustomRenderer() {
		if (this.renderer == null) {
			this.renderer = new Renderer();
		}
		return this.renderer;
	}

	private static final class Renderer extends BlockEntityWithoutLevelRenderer {

		private final GeoItemRenderer<ScourgeOfTheDesertItem> geo;

		private Renderer() {
			super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
			this.geo = new GeoItemRenderer<>(new ScourgeOfTheDesertGeoModel());
		}

		@Override
		public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
				MultiBufferSource buffer, int packedLight, int packedOverlay) {
			// 模型从 y=0 长到 37.5 单位，BEWLR 原点在方块中心：先下移半高，再按定稿值位移与翻滚。
			poseStack.pushPose();
			poseStack.translate(HAND_X, -18.75F / 16.0F + HAND_Y, HAND_Z);
			poseStack.mulPose(Axis.ZP.rotationDegrees(HAND_ROLL_DEG));
			this.geo.renderByItem(stack, context, poseStack, buffer, packedLight, packedOverlay);
			poseStack.popPose();
		}
	}
}
