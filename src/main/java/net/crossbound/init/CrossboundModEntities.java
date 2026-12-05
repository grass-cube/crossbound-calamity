/*
 *    构建脚本 note: This file will be REGENERATED on each build.
 */
package net.crossbound.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;

import net.crossbound.entity.SandBlastEntity;
import net.crossbound.entity.StormlionEntity;
import net.crossbound.entity.DesertScourgeEntity;
import net.crossbound.entity.DesertScourgeBodyEntity;
import net.crossbound.CrossboundMod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class CrossboundModEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CrossboundMod.MODID);
	public static final RegistryObject<EntityType<DesertScourgeEntity>> DESERT_SCOURGE = register("desert_scourge",
			EntityType.Builder.<DesertScourgeEntity>of(DesertScourgeEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).setCustomClientFactory(DesertScourgeEntity::new)

					.sized(3f, 1f));
	public static final RegistryObject<EntityType<DesertScourgeBodyEntity>> DESERT_SCOURGE_BODY = register("desert_scourge_body",
			EntityType.Builder.<DesertScourgeBodyEntity>of(DesertScourgeBodyEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).setCustomClientFactory(DesertScourgeBodyEntity::new)

					.sized(3f, 1f));
	public static final RegistryObject<EntityType<SandBlastEntity>> SAND_BLAST = register("sand_blast",
			EntityType.Builder.<SandBlastEntity>of(SandBlastEntity::new, MobCategory.MISC).setCustomClientFactory(SandBlastEntity::new).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(1).sized(0.5f, 0.5f));

	// Start of user code block custom entities
	public static final RegistryObject<EntityType<StormlionEntity>> STORMLION = register("stormlion",
			EntityType.Builder.<StormlionEntity>of(StormlionEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)
					.setCustomClientFactory(StormlionEntity::new).sized(1.2f, 0.8f));
	// End of user code block custom entities
	private static <T extends Entity> RegistryObject<EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(registryname));
	}

	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			DesertScourgeEntity.init();
			DesertScourgeBodyEntity.init();
			StormlionEntity.init();
		});
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(DESERT_SCOURGE.get(), DesertScourgeEntity.createAttributes().build());
		event.put(DESERT_SCOURGE_BODY.get(), DesertScourgeBodyEntity.createAttributes().build());
		event.put(STORMLION.get(), StormlionEntity.createAttributes().build());
	}
}