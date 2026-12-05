package net.crossbound.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import net.crossbound.block.entity.DesertScourgeRelicBlockEntity;
import net.crossbound.geckolib.DesertScourgeRelicGeoModel;

import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * 圣物方块的 GeckoLib 渲染器。模型、贴图、动画在 DesertScourgeRelicGeoModel 里改。
 *
 * 粒子：动画里带 {@code particle_effects}（crossbound:relic_spark），由《汇流来世》自带的
 * ParticleStorm 接管（它的 mixin 直接拦 GeckoLib 的粒子关键帧），与汇流圣物完全一致。
 */
public class DesertScourgeRelicRenderer extends GeoBlockRenderer<DesertScourgeRelicBlockEntity> {
	private static boolean LOGGED_GEO = false;

	public DesertScourgeRelicRenderer(BlockEntityRendererProvider.Context context) {
		super(new DesertScourgeRelicGeoModel());
	}

	/**
	 * 照抄汇流的 IgnoreEnvironmentLightGeoBlockRenderer：
	 * 不管环境光多暗，都给模型传 15728880 = 0xF000F0（天光 15 + 方块光 15）的满亮度。
	 * 这才是「他们的圣物看起来比我们亮一倍、大白天也像在发光」的真正原因——
	 * 模型不吃世界光照的明暗，永远按自发光画。
	 */
	@Override
	public void defaultRender(PoseStack poseStack, DesertScourgeRelicBlockEntity animatable, MultiBufferSource bufferSource,
			RenderType renderType, VertexConsumer buffer, float yaw, float partialTick, int packedLight) {
		super.defaultRender(poseStack, animatable, bufferSource, renderType, buffer, yaw, partialTick, 15728880);
	}

	@Override
	public void actuallyRender(PoseStack poseStack, DesertScourgeRelicBlockEntity animatable, BakedGeoModel model,
			RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick,
			int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		super.actuallyRender(poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight,
				packedOverlay, red, green, blue, alpha);
		if (!isReRender && !LOGGED_GEO) {
			LOGGED_GEO = true;
			int cubes = 0;
			for (software.bernie.geckolib.core.animatable.model.CoreGeoBone bone : model.getBones())
				cubes += ((software.bernie.geckolib.cache.object.GeoBone) bone).getCubes().size();
			net.crossbound.CrossboundMod.LOGGER.info("[crossbound] 圣物方块模型已加载：{} 根骨 / {} 个 cube / 贴图 {} / 朝向 {}",
					model.getBones().size(), cubes, getTextureLocation(animatable), animatable.getBlockState().getValue(net.crossbound.block.DesertScourgeRelicBlock.FACING));
			software.bernie.geckolib.core.animation.Animation idle = getGeoModel().getAnimation(animatable, "idle");
			net.crossbound.CrossboundMod.LOGGER.info("[crossbound] 圣物 idle 动画：{}，含 {} 根骨的关键帧",
					idle == null ? "没找到（漂浮不会动）" : "已加载",
					idle == null ? 0 : idle.boneAnimations().length);
		}
		// 粒子走动画关键帧（照搬汇流：动画里写 particle_effects，由 ParticleStorm 的 GeckoLib 混入接管）。
		// 如果哪天又出现“渲染线程卡死在 MolangParticleManager.getEmitter”，把这行改成
		//   if (!isReRender) net.crossbound.client.RelicSparks.spawn(...);
		// 并删掉动画里的 particle_effects 即可回退到 API 触发。
	}
}
