package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;

import net.crossbound.entity.SaharaBoltEntity;
import net.crossbound.geckolib.SaharaBoltGeoModel;

import org.joml.Quaternionf;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 飞刀（bolt）的渲染：照抄沙漠之灾投掷体（{@code ScourgeJavelinRenderer}）的做法——
 * 模型自身沿 +Y 生长，因此用 {@link Quaternionf#rotationTo} 把 +Y 直接对到飞行方向。
 */
public class SaharaBoltRenderer extends GeoEntityRenderer<SaharaBoltEntity> {

	/** 模型长轴长度（单位）与中点，用于把模型对到实体中心。 */
	private static final float HALF_LENGTH = 36.55F / 2.0F / 16.0F;

	public SaharaBoltRenderer(EntityRendererProvider.Context context) {
		super(context, new SaharaBoltGeoModel());
		// 36.55 单位 ≈ 2.28 格，缩到 1.15 格左右
		this.withScale(0.5F);
		this.shadowRadius = 0.15F;
	}

	@Override
	protected void applyRotations(SaharaBoltEntity animatable, PoseStack poseStack, float ageInTicks,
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
		poseStack.translate(0.0F, -HALF_LENGTH, 0.0F);
		// 飞刀与标枪的建模朝向相反：模型 +Y 直接对到飞行方向，刀尖才朝前
		poseStack.mulPose(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F,
				(float) dir.x, (float) dir.y, (float) dir.z));
	}

	@Override
	public void render(SaharaBoltEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
			MultiBufferSource buffer, int packedLight) {
		// 出手头两 tick 不画：那一瞬间它还在玩家脸上
		if (entity.tickCount < 2) {
			return;
		}
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}
}
