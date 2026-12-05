package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;

import net.crossbound.entity.ScourgeJavelinEntity;
import net.crossbound.geckolib.ScourgeJavelinGeoModel;

import org.joml.Quaternionf;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 沙漠之灾投掷体的渲染：模型自身是「+Y 方向为枪尖」，因此用
 * {@link Quaternionf#rotationTo} 把 +Y 直接旋到当前飞行方向，不依赖 yaw/pitch 的手工拼装。
 */
public class ScourgeJavelinRenderer extends GeoEntityRenderer<ScourgeJavelinEntity> {

	public ScourgeJavelinRenderer(EntityRendererProvider.Context context) {
		super(context, new ScourgeJavelinGeoModel());
		// 原模型 37.5 单位 ≈ 2.3 格，缩小到 1.2 格左右
		this.withScale(0.5F);
		this.shadowRadius = 0.25F;
	}

	@Override
	protected void applyRotations(ScourgeJavelinEntity animatable, PoseStack poseStack, float ageInTicks,
			float rotationYaw, float partialTick) {
		super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick);

		Vec3 dir = animatable.getDeltaMovement();
		if (dir.lengthSqr() < 1.0E-6D) {
			dir = Vec3.directionFromRotation(animatable.getXRot(), animatable.getYRot());
		}
		if (dir.lengthSqr() < 1.0E-6D) {
			return;
		}
		dir = dir.normalize();
		// 实测枪尖朝后 → 把模型的 +Y 对到「飞行方向的反向」，等于整体翻 180°
		poseStack.translate(0.0F, -18.75F / 16.0F, 0.0F);
		poseStack.mulPose(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F,
				(float) -dir.x, (float) -dir.y, (float) -dir.z));
	}

	@Override
	public void render(ScourgeJavelinEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
			MultiBufferSource buffer, int packedLight) {
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}
}
