package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.crossbound.geckolib.SaharaSlicersGeoModel;
import net.crossbound.item.SaharaSlicersItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * 撒哈拉双刀的手持渲染：真 3D geo 模型（不是平面贴图），并按 NBT 在两张贴图之间切换。
 * <p>
 * 第一人称的戳刺动画不自己写，直接转发给汇流短剑的 {@code ShortSwordInHandRenderer.INSTANCE}
 * （我们的刀在 {@code confluence:short_sword} 标签里）。
 */
public class SlicerItemRenderer implements IClientItemExtensions {
	public static final SlicerItemRenderer INSTANCE = new SlicerItemRenderer();

	/** 手持姿态（游戏内调参定稿，见项目笔记第十三节）。 */
	private static final float OFFSET_X = -0.55F;
	private static final float OFFSET_Y = 0.9F;
	private static final float OFFSET_Z = 0F;
	private static final float ROLL = -87F;

	private final GeoItemRenderer<SaharaSlicersItem> main = new GeoItemRenderer<>(
			new SaharaSlicersGeoModel(SaharaSlicersGeoModel.MODEL_MAIN, SaharaSlicersGeoModel.TEXTURE_MAIN));
	private final GeoItemRenderer<SaharaSlicersItem> alt = new GeoItemRenderer<>(
			new SaharaSlicersGeoModel(SaharaSlicersGeoModel.MODEL_ALT, SaharaSlicersGeoModel.TEXTURE_ALT));

	@Override
	public BlockEntityWithoutLevelRenderer getCustomRenderer() {
		return new Inner();
	}

	private final class Inner extends BlockEntityWithoutLevelRenderer {
		private Inner() {
			super(net.minecraft.client.Minecraft.getInstance().getBlockEntityRenderDispatcher(),
					net.minecraft.client.Minecraft.getInstance().getEntityModels());
		}

		@Override
		public void renderByItem(ItemStack stack, net.minecraft.world.item.ItemDisplayContext ctx, PoseStack poseStack,
				net.minecraft.client.renderer.MultiBufferSource buffer, int packedLight, int packedOverlay) {
			GeoItemRenderer<SaharaSlicersItem> renderer = SaharaSlicersItem.getAlt(stack) == 1 ? alt : main;
			poseStack.pushPose();
			poseStack.translate(OFFSET_X, OFFSET_Y, OFFSET_Z);
			if (ROLL != 0.0F) {
				poseStack.mulPose(Axis.ZP.rotationDegrees(ROLL));
			}
			renderer.renderByItem(stack, ctx, poseStack, buffer, packedLight, packedOverlay);
			poseStack.popPose();
		}
	}

	/** 第一人称/第三人称的手部姿态：完全交给汇流短剑那套。 */
	@Override
	public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
			float partialTick, float equipProcess, float swingProcess) {
		return org.confluence.mod.client.renderer.item.ShortSwordInHandRenderer.INSTANCE
				.applyForgeHandTransform(poseStack, player, arm, stack, partialTick, equipProcess, swingProcess);
	}

}
