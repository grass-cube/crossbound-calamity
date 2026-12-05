package net.crossbound.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.crossbound.CrossboundMod;
import net.crossbound.client.renderer.FinWingArrowRenderer;
import net.crossbound.client.renderer.SaharaBoltRenderer;
import net.crossbound.client.renderer.ScourgeJavelinRenderer;
import net.crossbound.init.CrossboundExtraProjectiles;

/** 弹幕渲染器注册（独立事件，不动会被重新生成的 CrossboundModEntityRenderers） */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CrossboundProjectileRenderers {
	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(CrossboundExtraProjectiles.FIN_WING_ARROW.get(), FinWingArrowRenderer::new);
		event.registerEntityRenderer(CrossboundExtraProjectiles.SCOURGE_JAVELIN.get(), ScourgeJavelinRenderer::new);
		event.registerEntityRenderer(CrossboundExtraProjectiles.SAHARA_BOLT.get(), SaharaBoltRenderer::new);
		CrossboundMod.LOGGER.info("[crossbound] 弹幕渲染器已注册: {}",
				CrossboundExtraProjectiles.FIN_WING_ARROW.get().builtInRegistryHolder().key().location());
	}
}
