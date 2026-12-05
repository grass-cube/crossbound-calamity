package net.crossbound.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.confluence.lib.ConfluenceMagicLib;
import org.confluence.lib.common.component.ModRarity;
import org.confluence.mod.common.component.LootComponent;
import org.confluence.mod.common.component.ValueComponent;
import org.confluence.mod.common.init.ModDataComponentTypes;
import org.mesdag.portlib.wrapper.common.extensions.IPortItemPropertiesExtension;
import org.confluence.lib.common.LibAttributes;
import org.mesdag.portlib.wrapper.common.extensions.IPortItemStackExtension;
import org.mesdag.portlib.wrapper.world.entity.PortEquipmentSlotGroup;
import org.mesdag.portlib.wrapper.world.entity.ai.attributes.PortAttributeModifier;
import org.mesdag.portlib.wrapper.world.item.component.PortItemAttributeModifiers;

import java.util.Locale;

/**
 * 与《汇流来世》(confluence) 的全部交互都收在这里。
 *
 * <p>汇流来世是本模组的<strong>前置模组</strong>（见 mods.toml 的 dependencies），
 * 所以这里不再做「没装汇流」的降级分支，全部直接引用真实类，出问题就在编译期/启动期暴露。</p>
 *
 * <p>组件挂载走 PortLib 给 {@code Item.Properties} / {@code ItemStack} 注入的默认方法：
 * {@code Item.Properties} 在源码层并不实现 {@link IPortItemPropertiesExtension}
 * （那是运行期 mixin 挂上的），所以要用 {@code (IPortItemPropertiesExtension) (Object) props} 强转；
 * {@code ItemStack} 有现成的静态工厂 {@link IPortItemStackExtension#of(ItemStack)}。</p>
 */
public final class ConfluenceCompat {

    private ConfluenceCompat() {
    }

    private static IPortItemPropertiesExtension ext(Item.Properties props) {
        return (IPortItemPropertiesExtension) (Object) props;
    }

    /**
     * 给物品挂上暴击率（泰拉的「Critical chance」）。
     *
     * <p>汇流的暴击是玩家属性 {@code CRITICAL_CHANCE}：引擎在结算伤害时统一掷骰，
     * 命中就抛 {@code ProcessCriticalDamageEvent}（默认 1.5 倍，附魔可改）。
     * 武器只需要在 MAINHAND 挂一条 ADD_VALUE 修正，和 {@code SoulLanternItem} 的写法一致。</p>
     *
     * @param percent 百分比数值，例如 4 表示 4%
     */
    public static Item.Properties critChance(Item.Properties props, double percent) {
        if (percent <= 0.0D) {
            return props;
        }
        PortItemAttributeModifiers modifiers = PortItemAttributeModifiers.builder()
                .add(LibAttributes.getCriticalChance(),
                        new PortAttributeModifier(
                                ResourceLocation.fromNamespaceAndPath("crossbound", "base_critical_chance"),
                                percent,
                                PortAttributeModifier.Operation.ADD_VALUE),
                        PortEquipmentSlotGroup.MAINHAND)
                .build();
        return ext(props).attributes(modifiers);
    }

    /**
     * 给物品挂上泰拉瑞亚式稀有度（决定名字颜色）。
     *
     * @param tier gray/white/blue/green/orange/light_red/pink/light_purple/lime/yellow/cyan/red/purple/expert/master/quest/rainbow
     */
    public static Item.Properties rarity(Item.Properties props, String tier) {
        ModRarity rarity = rarityOf(tier);
        return rarity == null ? props : ext(props).component(ConfluenceMagicLib.MOD_RARITY, rarity);
    }

    /**
     * 给物品挂上汇流的「价值」（单位：铜币，100 铜 = 1 银，100 银 = 1 金）。
     *
     * <p>挂上之后 NPC 交易界面能看到「售价」行、物品也能卖给 NPC / 自动售卖机。
     * 用的是与汇流自己相同的 {@code ModDataComponentTypes.VALUE}（{@link ValueComponent}）。
     * 汇流另有一份 {@code data/confluence/data_maps/item/value.json} 做批量定价，
     * 但那是按文件路径整份覆盖的，改它会顶掉整张表，所以逐件挂组件。</p>
     */
    public static Item.Properties value(Item.Properties props, int copper) {
        return ext(props).component(ModDataComponentTypes.VALUE, new ValueComponent(copper));
    }

    /**
     * 把「战利品表 id」挂到物品上——与汇流 {@code TreasureBagItem} 完全同源的做法：
     * 表 id 存在物品的 {@code ModDataComponentTypes.LOOT} 组件里，开包时代码只读组件。
     */
    public static Item.Properties loot(Item.Properties props, ResourceLocation table) {
        return ext(props).component(ModDataComponentTypes.LOOT, new LootComponent(table));
    }

    /** 读物品上的战利品表 id；没挂组件返回 null。 */
    public static ResourceLocation readLootTable(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        LootComponent component = IPortItemStackExtension.of(stack).get(ModDataComponentTypes.LOOT);
        return component == null ? null : component.value();
    }

    /** 掉落汇流的钱币。 */
    public static void dropCoins(LivingEntity entity, String coin, int count) {
        if (count <= 0) {
            return;
        }
        Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("confluence", coin));
        if (item == null || item == net.minecraft.world.item.Items.AIR) {
            return;
        }
        int left = count;
        while (left > 0) {
            int n = Math.min(left, 64);
            entity.spawnAtLocation(new ItemStack(item, n));
            left -= n;
        }
    }

    private static ModRarity rarityOf(String tier) {
        return switch (tier.toLowerCase(Locale.ROOT)) {
            case "common" -> ModRarity.COMMON;
            case "uncommon" -> ModRarity.UNCOMMON;
            case "rare" -> ModRarity.RARE;
            case "epic" -> ModRarity.EPIC;
            case "gray" -> ModRarity.GRAY;
            case "white" -> ModRarity.WHITE;
            case "blue" -> ModRarity.BLUE;
            case "green" -> ModRarity.GREEN;
            case "orange" -> ModRarity.ORANGE;
            case "light_red" -> ModRarity.LIGHT_RED;
            case "pink" -> ModRarity.PINK;
            case "light_purple" -> ModRarity.LIGHT_PURPLE;
            case "lime" -> ModRarity.LIME;
            case "yellow" -> ModRarity.YELLOW;
            case "cyan" -> ModRarity.CYAN;
            case "red" -> ModRarity.RED;
            case "purple" -> ModRarity.PURPLE;
            case "expert" -> ModRarity.EXPERT;
            case "master" -> ModRarity.MASTER;
            case "quest" -> ModRarity.QUEST;
            case "rainbow" -> ConfluenceRainbow.get();
            default -> null;
        };
    }
}
