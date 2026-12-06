package net.crossbound.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;

/**
 * 泰拉瑞亚「彩色（rainbow）」稀有度的名字渐变。
 *
 * <p>为什么不用 {@code RenderTooltipEvent.GatherComponents}：汇流的
 * {@code LibClientGameEvents#renderTooltip} 也会改 tooltip 第 0 行，两边的监听优先级
 * （我方 LOWEST、汇流走 PortLib 的 HIGHEST 分发）在实际运行里谁后跑并不确定，
 * 一旦它后跑就会把整行染成 {@link ConfluenceRainbow#FALLBACK_COLOR}。
 * 所以这里改成在 <b>物品自己</b>的 {@code getName} 里就给出渐变组件——
 * 谁再给父级套颜色都覆盖不掉子节点上已有的颜色（{@code Style#applyTo} 里子级优先）。</p>
 *
 * <p>同时这也修好了手持切换时的物品名浮层（它读 {@code getHoverName()}，
 * 根本不经过 tooltip 事件）。</p>
 */
public final class RainbowText {

    /** 整串名字里铺几个色环 */
    private static final float CYCLES = 1.0F;
    /** 一轮色环的时长（毫秒） */
    private static final long PERIOD_MS = 2000L;
    /** 饱和度，1.0 会偏刺眼，0.92 接近泰拉那种霓虹感 */
    private static final float SATURATION = 0.92F;

    private RainbowText() {
    }

    /** 把整串文字逐字染色；每帧调用即可得到流动效果。 */
    public static Component of(String text) {
        float t = (float) ((System.currentTimeMillis() % PERIOD_MS) / (double) PERIOD_MS);
        MutableComponent out = Component.empty();
        int n = text.length();
        if (n == 0) return out;
        float denom = Math.max(1, n - 1);
        for (int i = 0; i < n; i++) {
            float hue = (t + (float) i / denom * CYCLES) % 1.0F;
            int rgb = Mth.hsvToRgb(hue, SATURATION, 1.0F) & 0xFFFFFF;
            out.append(Component.literal(String.valueOf(text.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))));
        }
        return out;
    }
}
