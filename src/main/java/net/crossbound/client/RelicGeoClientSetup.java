package net.crossbound.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import net.crossbound.CrossboundMod;
import net.crossbound.block.entity.DesertScourgeRelicBlockEntity;
import net.crossbound.client.renderer.DesertScourgeRelicRenderer;
import net.crossbound.init.CrossboundModBlockEntities;

/**
 * 手动注册圣物方块的 GeckoLib 方块实体渲染器。
 * GeckoLib 的工程插件与本项目工具链不兼容（addResourcesTab 签名不匹配），所以这里绕过插件手写。
 */
@Mod.EventBusSubscriber(modid = CrossboundMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class RelicGeoClientSetup {
	@SuppressWarnings("unchecked")
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			BlockEntityType<DesertScourgeRelicBlockEntity> type = (BlockEntityType<DesertScourgeRelicBlockEntity>) (BlockEntityType<?>) CrossboundModBlockEntities.DESERT_SCOURGE_RELIC.get();
			BlockEntityRenderers.register(type, DesertScourgeRelicRenderer::new);
		});
	}
}
