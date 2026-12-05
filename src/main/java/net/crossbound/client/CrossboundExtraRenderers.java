package net.crossbound.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import net.crossbound.CrossboundMod;
import net.crossbound.client.renderer.BabyStormlionMinionRenderer;
import net.crossbound.client.renderer.BrittleStarMinionRenderer;
import net.crossbound.init.CrossboundExtraItems;
import net.crossbound.init.CrossboundExtraMinions;
import net.crossbound.item.SaharaSlicersItem;
import org.confluence.mod.client.summoner.AttachmentEntityRenderDispatcher;

/**
 * 召唤物渲染器注册（独立 MOD 总线监听，不动会被重新生成的 CrossboundModEntityRenderers）。
 *
 * <p>召唤物是 AttachmentEntity 不是 Minecraft 实体，所以不能走 {@code EntityRenderersEvent.RegisterRenderers}
 * （那个要 EntityType），走汇流的 {@code AttachmentEntityRenderDispatcher.register(type, renderer)}。
 *
 * <p>注意：巴林内德弓必须在这里补 {@code minecraft:pulling} / {@code minecraft:pull} 两个谓词。
 * 原版 {@code BowItem} 注册的那两个是用 <b>栈对象引用</b> 判等（{@code entity.getUseItem() == stack}），
 * 渲染时传进来的是副本，判等恒为 false，三段拉弓贴图就永远停在第一张；这里改成按 <b>物品</b> 判等。
 */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class CrossboundExtraRenderers {
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> AttachmentEntityRenderDispatcher.register(
				CrossboundExtraMinions.BABY_STORMLION.get(), new BabyStormlionMinionRenderer()));
		event.enqueueWork(() -> AttachmentEntityRenderDispatcher.register(
				CrossboundExtraMinions.BRITTLE_STAR.get(), new BrittleStarMinionRenderer()));
		event.enqueueWork(CrossboundExtraRenderers::registerBowPullProperties);
		CrossboundMod.LOGGER.info("[crossbound] 召唤物渲染器已注册: {}", CrossboundExtraMinions.BABY_STORMLION.get().location());
		CrossboundMod.LOGGER.info("[crossbound] 召唤物渲染器已注册: {}", CrossboundExtraMinions.BRITTLE_STAR.get().location());
	}

	/** 拉弓三段贴图：按物品判等，别的照原版口径（pull = 已拉 tick / 20）。 */
	private static void registerBowPullProperties() {
		Item bow = CrossboundExtraItems.BARINADE_BOW.get();
		ItemProperties.register(bow, new ResourceLocation("minecraft", "pulling"),
				(ItemStack stack, net.minecraft.client.multiplayer.ClientLevel level, LivingEntity entity, int seed) ->
						entity != null && entity.isUsingItem() && entity.getUseItem().getItem() == bow ? 1.0F : 0.0F);
		ItemProperties.register(bow, new ResourceLocation("minecraft", "pull"),
				(ItemStack stack, net.minecraft.client.multiplayer.ClientLevel level, LivingEntity entity, int seed) -> {
					if (entity == null || entity.getUseItem().getItem() != bow) {
						return 0.0F;
					}
					return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
				});
	}
}
