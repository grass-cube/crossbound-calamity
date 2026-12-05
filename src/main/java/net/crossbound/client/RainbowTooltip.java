package net.crossbound.client;

import com.mojang.datafixers.util.Either;
import net.crossbound.init.CrossboundModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.confluence.lib.common.component.ModRarity;

import java.util.List;

/**
 * 泰拉瑞亚的「rainbow（彩色）」稀有度在汇流 1.20.1 里是缺的：
 * {@code ModRarity} 只有 GRAY..PURPLE 十三个固定色，EXPERT(-1)/MASTER(-2) 最终被
 * {@code MutableComponent#withColor(int)} 渲染成白色。
 *
 * <p>所以这里做两件事，全部走汇流自己的入口，不另开一套：</p>
 * <ol>
 *   <li>{@code compat/ConfluenceRainbow} 往 {@code ModRarity.TIER} 注册了一个真正的
 *       {@code ModRarity("rainbow", ...)}，数据层上这些物品的稀有度就是 rainbow；</li>
 *   <li>本类挂在与汇流<b>同一个</b>事件 {@link RenderTooltipEvent.GatherComponents} 上
 *       （它的 {@code LibClientGameEvents#renderTooltip} 也是这么给名字上色的），
 *       把第 0 行替换成逐字渐变 —— 因为 {@code ModRarity} 的 color 是一个 int，装不下渐变。</li>
 * </ol>
 */
@Mod.EventBusSubscriber(modid = "crossbound", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RainbowTooltip {

    /** 整串名字里铺几个色环（对标汇流 config 的 rainbowCount = 3） */
    private static final float CYCLES = 1.0F;
    /** 一轮色环的时长（毫秒） */
    private static final long PERIOD_MS = 2000L;

    private RainbowTooltip() {
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        if (!isRainbow(stack)) return;

        List<Either<FormattedText, TooltipComponent>> elements = event.getTooltipElements();
        if (elements.isEmpty()) return;

        // 与汇流同样的做法：取第 0 个元素（名字），左边才是文本
        Either<FormattedText, TooltipComponent> first = elements.get(0);
        if (first == null || first.left().isEmpty()) return;
        String plain = first.left().get().getString();
        if (plain.isEmpty()) return;

        elements.set(0, Either.left(gradient(plain)));
    }

    private static boolean isRainbow(ItemStack stack) {
        // 1) 本模组里维基标注 rainbow 的两件
        if (stack.is(CrossboundModItems.TREASURE_BAG_DESERTS_COURGE.get())
                || stack.is(CrossboundModItems.OCEAN_CREST.get())) {
            return true;
        }
        // 2) 任何稀有度名是 rainbow / expert / master 的物品
        return Direct.isRainbowTier(ModRarity.getRarity(stack));
    }

    private static Component gradient(String text) {
        float t = (float) ((System.currentTimeMillis() % PERIOD_MS) / (double) PERIOD_MS);
        MutableComponent out = Component.empty();
        int n = text.length();
        float denom = Math.max(1, n - 1);
        for (int i = 0; i < n; i++) {
            float hue = (t + (float) i / denom * CYCLES) % 1.0F;
            int rgb = Mth.hsvToRgb(hue, 0.92F, 1.0F) & 0xFFFFFF;
            out.append(Component.literal(String.valueOf(text.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)).withItalic(false)));
        }
        return out;
    }

    /** 直接引用汇流类的那一小块：只有装了汇流才会被触达。 */
    private static final class Direct {

        private Direct() {
        }

        static boolean isRainbowTier(ModRarity rarity) {
            if (rarity == null) return false;
            String name = rarity.name();
            return "rainbow".equalsIgnoreCase(name)
                    || "expert".equalsIgnoreCase(name)
                    || "master".equalsIgnoreCase(name);
        }
    }
}
