package net.crossbound.init;

import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.crossbound.entity.DesertNuisanceEntity;
import net.crossbound.entity.DesertScourgeBodyEntity;
import net.crossbound.entity.DesertScourgeEntity;

/**
 * 沙漠祸害的属性注册。
 *
 * <p>Forge 要求每个 LivingEntity 类型在 {@link EntityAttributeCreationEvent} 里
 * 给一份属性表，否则生成时直接抛「no attributes」。祸害是独立类型，必须自己注册。</p>
 */
@Mod.EventBusSubscriber(modid = "crossbound", bus = Mod.EventBusSubscriber.Bus.MOD)
public class CrossboundNuisanceAttributes {

	@SubscribeEvent
	public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
		event.put(CrossboundNuisanceEntities.DESERT_NUISANCE.get(),
				DesertScourgeEntity.createAttributes().build());
		event.put(CrossboundNuisanceEntities.DESERT_NUISANCE_BODY.get(),
				DesertScourgeBodyEntity.createAttributes().build());
	}
}
