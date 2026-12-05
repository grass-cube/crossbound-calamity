package net.crossbound.init;

import net.crossbound.CrossboundMod;
import net.crossbound.effect.StaticDischargeEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CrossboundModMobEffects {
	public static final DeferredRegister<MobEffect> REGISTRY =
			DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, CrossboundMod.MODID);

	/** 静电逸散：风暴蚁狮命中时附加。 */
	public static final RegistryObject<MobEffect> STATIC_DISCHARGE =
			REGISTRY.register("static_discharge", StaticDischargeEffect::new);
}
