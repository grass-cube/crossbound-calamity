package net.crossbound.init;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.crossbound.entity.DesertNuisanceEntity;
import net.crossbound.entity.DesertScourgeBodyEntity;

/**
 * 沙漠祸害（Desert Nuisance）的实体类型。
 *
 * <p>刻意独立于 {@code CrossboundModEntities}：那个文件由构建脚本自动生成，
 * 手写进去迟早被冲掉；而祸害需要自己的渲染器（自己的模型），只能有独立 EntityType。</p>
 *
 * <p>体节沿用 {@link DesertScourgeBodyEntity} 的实现，只是换一个类型，
 * 这样它就能有自己的渲染器。</p>
 */
public class CrossboundNuisanceEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY =
			DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "crossbound");

	public static final RegistryObject<EntityType<DesertNuisanceEntity>> DESERT_NUISANCE =
			REGISTRY.register("desert_nuisance", () -> EntityType.Builder
					.<DesertNuisanceEntity>of(DesertNuisanceEntity::new, MobCategory.MONSTER)
					.setShouldReceiveVelocityUpdates(true)
					.setTrackingRange(96)
					.setUpdateInterval(3)
					.sized(1.8F, 1.8F)
					.build("desert_nuisance"));

	public static final RegistryObject<EntityType<DesertScourgeBodyEntity>> DESERT_NUISANCE_BODY =
			REGISTRY.register("desert_nuisance_body", () -> EntityType.Builder
					.<DesertScourgeBodyEntity>of(DesertScourgeBodyEntity::new, MobCategory.MONSTER)
					.setShouldReceiveVelocityUpdates(true)
					.setTrackingRange(64)
					.setUpdateInterval(3)
					.sized(1.2F, 1.2F)
					.build("desert_nuisance_body"));
}
