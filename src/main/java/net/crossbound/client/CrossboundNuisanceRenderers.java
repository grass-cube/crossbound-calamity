package net.crossbound.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.crossbound.CrossboundMod;
import net.crossbound.client.renderer.DesertScourgeBodyRenderer;
import net.crossbound.client.renderer.DesertScourgeRenderer;
import net.crossbound.geckolib.DesertNuisanceBodyGeoModel;
import net.crossbound.geckolib.DesertNuisanceHeadGeoModel;
import net.crossbound.init.CrossboundNuisanceEntities;

/**
 * 沙漠祸害的渲染器注册（独立监听，不动会被重新生成的 CrossboundModEntityRenderers）。
 *
 * <p>祸害是独立 EntityType，所以可以有自己的模型；
 * 头部相对本体的抬高用渲染器构造参数给，别去动全局配置。</p>
 */
@Mod.EventBusSubscriber(modid = "crossbound", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CrossboundNuisanceRenderers {

	/** 祸害的头比本体低，单独往上抬一点（其余渲染数学与本体完全一致） */
	private static final float HEAD_LIFT = 0.6F;

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(CrossboundNuisanceEntities.DESERT_NUISANCE.get(),
				context -> new DesertScourgeRenderer(context, new DesertNuisanceHeadGeoModel(), HEAD_LIFT));
		event.registerEntityRenderer(CrossboundNuisanceEntities.DESERT_NUISANCE_BODY.get(),
				context -> new DesertScourgeBodyRenderer(context, new DesertNuisanceBodyGeoModel()));
		CrossboundMod.LOGGER.info("[crossbound] 沙漠祸害渲染器已注册");
	}
}
