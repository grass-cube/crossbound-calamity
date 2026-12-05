package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.crossbound.client.ScourgeRenderConfig;
import net.crossbound.entity.DesertScourgeEntity;
import net.crossbound.geckolib.DesertScourgeHeadGeoModel;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * 荒漠灾虫头部渲染：GeckoLib（geo 由用户自建的 bbmodel 转换而来）。
 *
 * <p>注意：所有「下沉 / 朝向 / 俯仰」变换都必须写在 {@link #applyRotations}，
 * 不能写在 {@link #render}。GeckoLib 的 {@code GeoEntityRenderer#applyRotations}
 * 里才有 {@code Axis.YP.rotationDegrees(180f - bodyYaw)}，
 * 写在 render() 里等于在世界坐标轴上转 —— 朝东西方向时俯仰会变成翻滚（头歪 90°）。</p>
 *
 * 参数可在 config/crossbound-render.json 里改，热重载。</p>
 */
public class DesertScourgeRenderer extends GeoEntityRenderer<DesertScourgeEntity> {

	protected final float headLift;

	public DesertScourgeRenderer(EntityRendererProvider.Context context) {
		this(context, new DesertScourgeHeadGeoModel(), 0.0F);
	}

	/** 供沙漠祸害复用：换模型 + 头部额外抬高（格） */
	public DesertScourgeRenderer(EntityRendererProvider.Context context,
			software.bernie.geckolib.model.GeoModel<DesertScourgeEntity> model, float headLift) {
		super(context, model);
		this.headLift = headLift;
		// 模型偏小，整体放大（GeckoLib 的 withScale 只影响渲染，不改碰撞箱）
		// 本体 1.35 倍；沙漠祸害在 scale() 里再乘 0.62
		this.withScale(1.35F);
		this.shadowRadius = 1.2F;
	}

	@Override
	public void render(DesertScourgeEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
			MultiBufferSource buffer, int packedLight) {
		// 同理：死在 render 里提前 return 会让 GeoRenderEvent.Entity.Post 不触发，碎块抓不到。
		// 跳过死亡表现改用「生成碎块后 discard 本体」。
		// 不做任何变换，全部交给 applyRotations（见类注释）
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	protected void applyRotations(DesertScourgeEntity entity, PoseStack poseStack, float ageInTicks,
			float rotationYaw, float partialTick) {
		// 先让 GeckoLib 完成 180 - bodyYaw，之后的坐标轴才是「模型自己」的轴
		super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);

		poseStack.translate(0.0D, ScourgeRenderConfig.yOffsetHead + this.headLift, 0.0D);

		// 实体 yaw 是「朝着玩家的方向」（AI 要打人），头却应该朝「游动方向」，否则一转弯头就拧过去
		float followYaw = 0.0F;
		if (ScourgeRenderConfig.followChainYaw) {
			float headYaw = Mth.lerp(partialTick, entity.headYawO, entity.getHeadYaw());
			followYaw = Mth.wrapDegrees(rotationYaw - headYaw) * ScourgeRenderConfig.yawScaleHead;
		}
		poseStack.mulPose(Axis.YP.rotationDegrees(followYaw + ScourgeRenderConfig.yawOffsetDeg));

		// 头部也要跟着链式俯仰抬头/低头，否则身体立起来了脑袋还平着
		float pitch = Mth.lerp(partialTick, entity.headPitchO, entity.getHeadPitch())
				* ScourgeRenderConfig.pitchScaleHead;
		if (pitch != 0.0F) {
			float pivot = ScourgeRenderConfig.pivotHead;
			poseStack.translate(0.0D, pivot, 0.0D);
			// 符号与体节、与汇流 GeoNormalRenderer#applyRotations 完全一致：
			// getRenderPitch 返回 -atan2(t.y, horiz)*180/π，applyRotations 里再取负 → 净效果 +atan2
			poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
			poseStack.translate(0.0D, -pivot - 0.01D, 0.0D);
		}
	}

}
