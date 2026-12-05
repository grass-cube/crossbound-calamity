package net.crossbound.init;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.crossbound.CrossboundMod;
import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.item.BarinadeBowItem;
import net.crossbound.item.BrittleStarStaffItem;
import net.crossbound.item.SaharaSlicersItem;
import net.crossbound.item.ScourgeOfTheDesertItem;
import net.crossbound.item.StormjawStaffItem;

/** 额外物品注册（理由同 CrossboundExtraEntities：不碰会被重新生成的文件） */
public class CrossboundExtraItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, CrossboundMod.MODID);

	/** 风暴之颚法杖：召唤幼年风暴蚁狮 */
	public static final RegistryObject<Item> STORMJAW_STAFF = REGISTRY.register("stormjaw_staff", StormjawStaffItem::new);

	/** 海蛇尾法杖：召唤海蛇尾 */
	public static final RegistryObject<Item> BRITTLE_STAR_STAFF = REGISTRY.register("brittle_star_staff", BrittleStarStaffItem::new);

	/** 巴林内德弓：把普通箭变成两支高速鳍翼箭（继承汇流 BaseTerraBowItem，属性要自己传） */
	public static final RegistryObject<Item> BARINADE_BOW = REGISTRY.register("barinade_bow", () -> new BarinadeBowItem(
			ConfluenceCompat.critChance(
					ConfluenceCompat.value(ConfluenceCompat.rarity(new Item.Properties(), "green"), 4000), 4.0D)));

	/** 萨哈拉切割者：短剑，命中攒飞刀、右键掷出（wiki 20 点真近战、绿色、卖 40 银） */
	public static final RegistryObject<Item> SAHARA_SLICERS = REGISTRY.register("sahara_slicers", SaharaSlicersItem::new);

	/** 沙漠之灾：可投掷标枪（wiki 12 点盗贼伤害、绿色稀有度、卖 40 银） */
	public static final RegistryObject<Item> SCOURGE_OF_THE_DESERT = REGISTRY.register("scourge_of_the_desert",
			() -> new ScourgeOfTheDesertItem(ConfluenceCompat.critChance(ConfluenceCompat.value(
					ConfluenceCompat.rarity(new Item.Properties().stacksTo(1), "green"), 4000), 4.0D)));
}
