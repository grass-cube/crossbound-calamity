/*
 *    构建脚本 note: This file will be REGENERATED on each build.
 */
package net.crossbound.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;

import net.crossbound.CrossboundMod;

public class CrossboundModSounds {
	public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, CrossboundMod.MODID);
	public static final RegistryObject<SoundEvent> DESERTSCOURGEDEATH = REGISTRY.register("desertscourgedeath", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("crossbound", "desertscourgedeath")));
	public static final RegistryObject<SoundEvent> SCOURGE_ROAR_HURRIED = REGISTRY.register("scourge_roar_hurried", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("crossbound", "scourge_roar_hurried")));
	public static final RegistryObject<SoundEvent> SCOURGE_ROAR = REGISTRY.register("scourge_roar", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("crossbound", "scourge_roar")));
	public static final RegistryObject<SoundEvent> STORMLION_HIT = REGISTRY.register("stormlion_hit", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("crossbound", "stormlion_hit")));
	public static final RegistryObject<SoundEvent> STORMLION_DEATH = REGISTRY.register("stormlion_death", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("crossbound", "stormlion_death")));
	public static final RegistryObject<SoundEvent> MUSIC_DESERT_SCOURGE = REGISTRY.register("music.desert_scourge", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("crossbound", "music.desert_scourge")));
}