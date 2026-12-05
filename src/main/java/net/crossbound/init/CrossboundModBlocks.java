/*
 *    构建脚本 note: This file will be REGENERATED on each build.
 */
package net.crossbound.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.Block;

import net.crossbound.block.DesertScourgeRelicBlock;
import net.crossbound.CrossboundMod;

public class CrossboundModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, CrossboundMod.MODID);
	public static final RegistryObject<Block> DESERT_SCOURGE_RELIC = REGISTRY.register("desert_scourge_relic", () -> new DesertScourgeRelicBlock());
	// Start of user code block custom blocks
	// End of user code block custom blocks
}