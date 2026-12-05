/*
 *    构建脚本 note: This file will be REGENERATED on each build.
 */
package net.crossbound.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.common.ForgeSpawnEggItem;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;

import net.crossbound.item.TreasurebagdesertscourgeItem;
import net.crossbound.item.OceanCrestItem;
import net.crossbound.item.DesertmedallionItem;
import net.crossbound.CrossboundMod;

public class CrossboundModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, CrossboundMod.MODID);
	public static final RegistryObject<Item> DESERTMEDALLION = REGISTRY.register("desertmedallion", () -> new DesertmedallionItem());
	public static final RegistryObject<Item> DESERT_SCOURGE_SPAWN_EGG = REGISTRY.register("desert_scourge_spawn_egg", () -> new ForgeSpawnEggItem(CrossboundModEntities.DESERT_SCOURGE, -1, -1, new Item.Properties()));
	public static final RegistryObject<Item> TREASURE_BAG_DESERTS_COURGE = REGISTRY.register("treasure_bag_deserts_courge", () -> new TreasurebagdesertscourgeItem());
	public static final RegistryObject<Item> DESERT_SCOURGE_RELIC = REGISTRY.register("desert_scourge_relic", () -> new net.crossbound.item.DesertScourgeRelicItem(CrossboundModBlocks.DESERT_SCOURGE_RELIC.get()));
	public static final RegistryObject<Item> OCEAN_CREST = REGISTRY.register("ocean_crest", () -> new OceanCrestItem());

	// Start of user code block custom items
	// ===== 宝藏袋材料（占位：只有贴图待补，价钱与稀有度已按归档值配好）=====
	public static final RegistryObject<Item> PEARL_SHARD = REGISTRY.register("pearl_shard", () -> new Item(net.crossbound.compat.ConfluenceCompat.value(net.crossbound.compat.ConfluenceCompat.rarity(new Item.Properties(), "green"), 100)));
	public static final RegistryObject<Item> SEASHELL = REGISTRY.register("seashell", () -> new Item(net.crossbound.compat.ConfluenceCompat.value(net.crossbound.compat.ConfluenceCompat.rarity(new Item.Properties(), "white"), 500)));
	public static final RegistryObject<Item> STARFISH = REGISTRY.register("starfish", () -> new Item(net.crossbound.compat.ConfluenceCompat.value(net.crossbound.compat.ConfluenceCompat.rarity(new Item.Properties(), "white"), 1000)));
	public static final RegistryObject<Item> STORMLION_MANDIBLE = REGISTRY.register("stormlion_mandible", () -> new Item(net.crossbound.compat.ConfluenceCompat.value(net.crossbound.compat.ConfluenceCompat.rarity(new Item.Properties(), "blue"), 40)));
	public static final RegistryObject<Item> DESERT_SCOURGE_LORE = REGISTRY.register("desert_scourge_lore", () -> new net.crossbound.item.DesertScourgeLoreItem());
	public static final RegistryObject<Item> LORE_KING_SLIME = REGISTRY.register("lore_king_slime", () -> new net.crossbound.item.LoreItem("king_slime"));
	public static final RegistryObject<Item> LORE_EYE_OF_CTHULHU = REGISTRY.register("lore_eye_of_cthulhu", () -> new net.crossbound.item.LoreItem("eye_of_cthulhu"));
	public static final RegistryObject<Item> LORE_EATER_OF_WORLDS = REGISTRY.register("lore_eater_of_worlds", () -> new net.crossbound.item.LoreItem("eater_of_worlds"));
	public static final RegistryObject<Item> LORE_BRAIN_OF_CTHULHU = REGISTRY.register("lore_brain_of_cthulhu", () -> new net.crossbound.item.LoreItem("brain_of_cthulhu"));
	public static final RegistryObject<Item> LORE_QUEEN_BEE = REGISTRY.register("lore_queen_bee", () -> new net.crossbound.item.LoreItem("queen_bee"));
	public static final RegistryObject<Item> LORE_SKELETRON = REGISTRY.register("lore_skeletron", () -> new net.crossbound.item.LoreItem("skeletron"));
	public static final RegistryObject<Item> LORE_WALL_OF_FLESH = REGISTRY.register("lore_wall_of_flesh", () -> new net.crossbound.item.LoreItem("wall_of_flesh"));
	public static final RegistryObject<Item> LORE_DESTROYER = REGISTRY.register("lore_destroyer", () -> new net.crossbound.item.LoreItem("destroyer"));
	public static final RegistryObject<Item> LORE_SKELETRON_PRIME = REGISTRY.register("lore_skeletron_prime", () -> new net.crossbound.item.LoreItem("skeletron_prime"));
	public static final RegistryObject<Item> LORE_PLANTERA = REGISTRY.register("lore_plantera", () -> new net.crossbound.item.LoreItem("plantera"));
	public static final RegistryObject<Item> LORE_TWINS = REGISTRY.register("lore_twins", () -> new net.crossbound.item.LoreItem("twins"));
	public static final RegistryObject<Item> STORMLION_SPAWN_EGG = REGISTRY.register("stormlion_spawn_egg",
			() -> new ForgeSpawnEggItem(CrossboundModEntities.STORMLION, 0xC2A47A, 0x8B6B4A, new Item.Properties()));
	// End of user code block custom items
	private static RegistryObject<Item> block(RegistryObject<Block> block) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
	}
}