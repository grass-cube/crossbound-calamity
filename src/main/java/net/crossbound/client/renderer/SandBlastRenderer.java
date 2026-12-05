package net.crossbound.client.renderer;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;

import net.crossbound.entity.SandBlastEntity;
import net.crossbound.client.model.ModelCustomModel;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

public class SandBlastRenderer extends EntityRenderer<SandBlastEntity> {
	private static final ResourceLocation texture = ResourceLocation.parse("crossbound:textures/entities/texture.png");
	private static final float SANDBLAST_SCALE = 2.5F;
	private final ModelCustomModel model;

	public SandBlastRenderer(EntityRendererProvider.Context context) {
		super(context);
		model = new ModelCustomModel(context.bakeLayer(ModelCustomModel.LAYER_LOCATION));
	}

	@Override
	public void render(SandBlastEntity entityIn, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
		VertexConsumer vb = bufferIn.getBuffer(RenderType.entityCutout(this.getTextureLocation(entityIn)));
		poseStack.pushPose();
		poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entityIn.yRotO, entityIn.getYRot()) - 90));
		poseStack.mulPose(Axis.ZP.rotationDegrees(90 + Mth.lerp(partialTicks, entityIn.xRotO, entityIn.getXRot())));
		// 模型是以“方块底部”为原点建的（PartPose 24 - 8），这里把视觉中心拉回弹射物本体
		poseStack.translate(0.0D, -1.0625D, 0.0D);
		poseStack.scale(SANDBLAST_SCALE, SANDBLAST_SCALE, SANDBLAST_SCALE);
		model.renderToBuffer(poseStack, vb, packedLightIn, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
		poseStack.popPose();
		super.render(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
	}

	@Override
	public ResourceLocation getTextureLocation(SandBlastEntity entity) {
		return texture;
	}
}