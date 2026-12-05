/*
 * 创造模式物品栏分类。
 *
 * 命名格式与《汇流来世》一致：所有分页统一带「跨世之灾|」前缀，
 * 中文名取 assets/crossbound/lang/zh_cn.json 的 item_group.crossbound.<id>。
 */
package net.crossbound.init;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.crossbound.CrossboundMod;

public class CrossboundModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CrossboundMod.MODID);

	/** 自然方块 */
	public static final RegistryObject<CreativeModeTab> NATURE_BLOCKS = tab("nature_blocks", "building_blocks", () -> new ItemStack(Items.GRASS_BLOCK), List.of());
	/** 建筑方块 */
	public static final RegistryObject<CreativeModeTab> BUILDING_BLOCKS = tab("building_blocks", "furniture",
			() -> new ItemStack(CrossboundModBlocks.DESERT_SCOURGE_RELIC.get().asItem()),
			List.of(() -> CrossboundModBlocks.DESERT_SCOURGE_RELIC.get().asItem()));
	/** 家具 */
	public static final RegistryObject<CreativeModeTab> FURNITURE = tab("furniture", "devices",
			() -> new ItemStack(Items.CRAFTING_TABLE), List.of());
	/** 器械 */
	public static final RegistryObject<CreativeModeTab> DEVICES = tab("devices", "materials", () -> new ItemStack(Items.REDSTONE_LAMP), List.of());
	/** 材料 */
	public static final RegistryObject<CreativeModeTab> MATERIALS = tab("materials", "misc", () -> new ItemStack(CrossboundModItems.STORMLION_MANDIBLE.get()),
			List.of(CrossboundModItems.STORMLION_MANDIBLE, CrossboundModItems.PEARL_SHARD, CrossboundModItems.SEASHELL, CrossboundModItems.STARFISH));
	/** 杂项 */
	public static final RegistryObject<CreativeModeTab> MISC = tab("misc", "potions_food", () -> new ItemStack(CrossboundModItems.DESERTMEDALLION.get()),
			List.of(CrossboundModItems.DESERTMEDALLION, CrossboundModItems.TREASURE_BAG_DESERTS_COURGE,
					CrossboundModItems.DESERT_SCOURGE_LORE, CrossboundModItems.LORE_KING_SLIME, CrossboundModItems.LORE_EYE_OF_CTHULHU,
					CrossboundModItems.LORE_EATER_OF_WORLDS, CrossboundModItems.LORE_BRAIN_OF_CTHULHU, CrossboundModItems.LORE_QUEEN_BEE,
					CrossboundModItems.LORE_SKELETRON, CrossboundModItems.LORE_WALL_OF_FLESH, CrossboundModItems.LORE_DESTROYER,
					CrossboundModItems.LORE_SKELETRON_PRIME, CrossboundModItems.LORE_PLANTERA, CrossboundModItems.LORE_TWINS));
	/** 药水与食物 */
	public static final RegistryObject<CreativeModeTab> POTIONS_FOOD = tab("potions_food", "tools", () -> new ItemStack(Items.POTION), List.of());
	/** 工具 */
	public static final RegistryObject<CreativeModeTab> TOOLS = tab("tools", "accessories", () -> new ItemStack(Items.IRON_PICKAXE), List.of());
	/** 饰品 */
	public static final RegistryObject<CreativeModeTab> ACCESSORIES = tab("accessories", "armor", () -> new ItemStack(CrossboundModItems.OCEAN_CREST.get()),
			List.of(CrossboundModItems.OCEAN_CREST));
	/** 盔甲 */
	public static final RegistryObject<CreativeModeTab> ARMOR = tab("armor", "warrior_weapons", () -> new ItemStack(Items.IRON_CHESTPLATE), List.of());
	/** 战士武器 */
	public static final RegistryObject<CreativeModeTab> WARRIOR_WEAPONS = tab("warrior_weapons", "ranger_weapons", () -> new ItemStack(Items.IRON_SWORD),
			List.of(CrossboundExtraItems.SAHARA_SLICERS));
	/** 射手武器 */
	public static final RegistryObject<CreativeModeTab> RANGER_WEAPONS = tab("ranger_weapons", "mage_weapons", () -> new ItemStack(Items.BOW),
			List.of(CrossboundExtraItems.BARINADE_BOW));
	/** 法师武器 */
	public static final RegistryObject<CreativeModeTab> MAGE_WEAPONS = tab("mage_weapons", "summoner_weapons", () -> new ItemStack(Items.BLAZE_ROD), List.of());
	/** 召唤师武器 */
	public static final RegistryObject<CreativeModeTab> SUMMONER_WEAPONS = tab("summoner_weapons", "rogue_weapons", () -> new ItemStack(Items.SLIME_BALL),
			List.of(CrossboundExtraItems.STORMJAW_STAFF, CrossboundExtraItems.BRITTLE_STAR_STAFF));
	/** 盗贼武器 */
	public static final RegistryObject<CreativeModeTab> ROGUE_WEAPONS = tab("rogue_weapons", "creatures", () -> new ItemStack(Items.IRON_NUGGET),
			List.of(CrossboundExtraItems.SCOURGE_OF_THE_DESERT));
	/** 生物 */
	public static final RegistryObject<CreativeModeTab> CREATURES = tab("creatures", null, () -> new ItemStack(CrossboundModItems.DESERT_SCOURGE_SPAWN_EGG.get()),
			List.of(CrossboundModItems.DESERT_SCOURGE_SPAWN_EGG, CrossboundModItems.STORMLION_SPAWN_EGG));

	private static RegistryObject<CreativeModeTab> tab(String id, String nextId, Supplier<ItemStack> icon,
			List<Supplier<Item>> items) {
		return REGISTRY.register(id, () -> {
			CreativeModeTab.Builder builder = CreativeModeTab.builder()
					.title(Component.translatable("creativetab.crossbound." + id))
					.icon(icon)
					.displayItems((parameters, output) -> {
						for (Supplier<Item> item : items) {
							output.accept(item.get());
						}
					});
			// 与《汇流来世》一致：用 withTabsBefore 把分页串成固定顺序（每个分页排在下一个之前）
			if (nextId != null) {
				builder.withTabsBefore(ResourceLocation.fromNamespaceAndPath(CrossboundMod.MODID, nextId));
			}
			return builder.build();
		});
	}
}
