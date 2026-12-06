package net.crossbound.client;

import com.mojang.datafixers.util.Either;
import net.crossbound.compat.RainbowText;
import net.crossbound.init.CrossboundModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.confluence.lib.common.component.ModRarity;

import java.util.List;

/**
 * 把 rainbow 稀有度物品的 tooltip 第一行整行染成流动的同色。
 *
 * <p>为什么要覆盖整行、而不是只改物品名：汇流把「修饰词（前缀）+ 物品名」放在同一行，
 * 泰拉里这些字也是一起变色的，所以这里取 {@code getString()} 后整串重染，
 * 前缀自然跟着变。</p>
 *
 * <p>为什么要逐字写显式颜色：汇流的 {@code LibClientGameEvents#renderTooltip}
 * 也会动这一行（{@code copy().withColor(rarity.color())}，只改父级样式）。
 * {@code Style#applyTo} 子级优先，所以逐字写死的颜色不会被它覆盖，
 * 两个监听谁先谁后都不影响最终观感。</p>
 */
@Mod.EventBusSubscriber(modid = "crossbound", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RainbowTooltip {

    private RainbowTooltip() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !isRainbow(stack)) return;

        List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        if (elements.isEmpty()) return;

        Either<FormattedText, TooltipComponent> first = elements.get(0);
        if (first == null || first.left().isEmpty()) return;

        String plain = first.left().get().getString();
        if (plain.isEmpty()) return;

        elements.set(0, Either.left(RainbowText.of(plain)));
    }

    private static boolean isRainbow(ItemStack stack) {
        if (stack.is(CrossboundModItems.TREASURE_BAG_DESERTS_COURGE.get())
                || stack.is(CrossboundModItems.OCEAN_CREST.get())) {
            return true;
        }
        ModRarity rarity = ModRarity.getRarity(stack);
        if (rarity == null) return false;
        String name = rarity.name();
        return "rainbow".equalsIgnoreCase(name);
    }
}
