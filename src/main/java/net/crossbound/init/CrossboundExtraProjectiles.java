package net.crossbound.init;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.crossbound.CrossboundMod;
import net.crossbound.entity.FinWingArrowEntity;
import net.crossbound.entity.SaharaBoltEntity;
import net.crossbound.entity.ScourgeJavelinEntity;

/** 额外弹幕注册（不碰会被重新生成的 CrossboundModEntities） */
public class CrossboundExtraProjectiles {
	public static final DeferredRegister<EntityType<?>> REGISTRY =
			DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CrossboundMod.MODID);

	/** 鳍翼箭：巴林内德弓射出的高速无重力箭，两支在准星处汇聚 */
	public static final RegistryObject<EntityType<FinWingArrowEntity>> FIN_WING_ARROW = REGISTRY.register("fin_wing_arrow",
			() -> EntityType.Builder.<FinWingArrowEntity>of(FinWingArrowEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(8)
					.updateInterval(20)
					.build("fin_wing_arrow"));

	/** 沙漠之灾投掷体：钻地 → 从地底上升追踪 → 最多三次命中 → 就地碎裂 */
	public static final RegistryObject<EntityType<ScourgeJavelinEntity>> SCOURGE_JAVELIN = REGISTRY.register("scourge_javelin",
			() -> EntityType.Builder.<ScourgeJavelinEntity>of(ScourgeJavelinEntity::new, MobCategory.MISC)
					.sized(0.6F, 0.6F)
					.clientTrackingRange(64)
					// 每 tick 同步一次位置：这个投掷体一 tick 走 2 格多，两 tick 一次就是 4 格一跳
					.updateInterval(1)
					.build("scourge_javelin"));

	/** 萨哈拉切割者的飞刀：一次性投掷物，命中即消失 */
	public static final RegistryObject<EntityType<SaharaBoltEntity>> SAHARA_BOLT = REGISTRY.register("sahara_bolt",
			() -> EntityType.Builder.<SaharaBoltEntity>of(SaharaBoltEntity::new, MobCategory.MISC)
					.sized(0.3F, 0.3F)
					.clientTrackingRange(16)
					.updateInterval(4)
					.build("sahara_bolt"));
}
