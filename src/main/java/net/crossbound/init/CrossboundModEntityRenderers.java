package net.crossbound.init;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.crossbound.client.renderer.SandBlastRenderer;
import net.crossbound.client.renderer.StormlionRenderer;
import net.crossbound.client.renderer.DesertScourgeRenderer;
import net.crossbound.client.renderer.DesertScourgeBodyRenderer;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CrossboundModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(CrossboundModEntities.DESERT_SCOURGE.get(), DesertScourgeRenderer::new);
		event.registerEntityRenderer(CrossboundModEntities.DESERT_SCOURGE_BODY.get(), DesertScourgeBodyRenderer::new);
		event.registerEntityRenderer(CrossboundModEntities.SAND_BLAST.get(), SandBlastRenderer::new);
		event.registerEntityRenderer(CrossboundModEntities.STORMLION.get(), StormlionRenderer::new);
	}
}