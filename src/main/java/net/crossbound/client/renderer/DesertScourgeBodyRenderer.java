package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import net.crossbound.client.ScourgeRenderConfig;
import net.crossbound.entity.DesertScourgeBodyEntity;
import net.crossbound.geckolib.DesertScourgeBodyGeoModel;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 体节渲染：按序号自动换模型（body1 / body2 / body3 / body4 / tail），见 {@link DesertScourgeBodyGeoModel}。
 *
 * <p>同头部渲染器：变换必须写在 {@link #applyRotations}（GeckoLib 在那里才做 180 - bodyYaw），
 * 写在 render() 里会用世界轴，朝向一换俯仰就变翻滚。</p>
 */
public class DesertScourgeBodyRenderer extends GeoEntityRenderer<DesertScourgeBodyEntity> {

	public DesertScourgeBodyRenderer(EntityRendererProvider.Context context) {
		this(context, new DesertScourgeBodyGeoModel());
	}

	/** 供沙漠祸害复用：换模型 */
	public DesertScourgeBodyRenderer(EntityRendererProvider.Context context,
			software.bernie.geckolib.model.GeoModel<DesertScourgeBodyEntity> model) {
		super(context, model);
		// 模型偏小，整体放大（GeckoLib 的 withScale 只影响渲染，不改碰撞箱）
		// 本体 1.35 倍；沙漠祸害的体节在 scale() 里再乘 0.62
		this.withScale(1.35F);
		this.shadowRadius = 1.0F;
	}

	@Override
	public void render(DesertScourgeBodyEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
			MultiBufferSource buffer, int packedLight) {
		// 死亡后一帧都不画：原版尸体是「红闪 + 翻倒 + 白烟」，我们只要自己的碎块。
		if (entity.isDeadOrDying() && entity.deathTime > 0) {
			return;
		}
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	protected void applyRotations(DesertScourgeBodyEntity entity, PoseStack poseStack, float ageInTicks,
			float rotationYaw, float partialTick) {
		super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);

		poseStack.translate(0.0D, ScourgeRenderConfig.yOffsetBody, 0.0D);
		poseStack.mulPose(Axis.YP.rotationDegrees(ScourgeRenderConfig.yawOffsetDeg));

		// 链式切线给出的俯仰：向上游动时整节抬头，向下潜时低头。
		// 支点放在模型中心，否则会像钟摆一样甩出去（汇流 GeoNormalRenderer#applyRotations 就是这么做的）。
		float pitch = Mth.lerp(partialTick, entity.chainPitchO, entity.getChainPitch())
				* ScourgeRenderConfig.pitchScaleBody;
		if (pitch != 0.0F) {
			float pivot = ScourgeRenderConfig.pivotBody;
			poseStack.translate(0.0D, pivot, 0.0D);
			poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
			poseStack.translate(0.0D, -pivot - 0.01D, 0.0D);
		}

		// 滚筒（毁灭者逐节 roll）：绕视线轴自转，露在地表时缓慢回正、钻地时跟随前一节
		float roll = Mth.lerp(partialTick, entity.rollO, entity.getRoll());
		if (roll != 0.0F) {
			poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
		}
	}
}
