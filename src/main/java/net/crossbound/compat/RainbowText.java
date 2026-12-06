package net.crossbound.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;

/**
 * 泰拉瑞亚「彩色（rainbow）」稀有度的名字动画。
 *
 * <p>照抄汇流的观感：<b>整串文字共用同一个颜色</b>，所有字同时变色，
 * 不是逐字做彩虹渐变（那是另一种常见的做法，但汇流不是这样）。</p>
 *
 * <p>实现上仍然逐字给每个字显式写一份颜色，而不是只给父级套一个 Style：
 * 汇流的 {@code LibClientGameEvents#renderTooltip} 会在 tooltip 第 0 行上
 * 做 {@code copy().withColor(rarity.color())}，只改父级样式；
 * 而 {@code Style#applyTo} 是子级优先，所以逐字写死的颜色不会被它盖掉，
 * 无论两边的监听谁先谁后，看到的都是彩色。</p>
 */
public final class RainbowText {

    /** 一轮色环的时长（毫秒） */
    private static final long PERIOD_MS = 2000L;
    /** 饱和度，1.0 偏刺眼，0.92 接近泰拉那种霓虹感 */
    private static final float SATURATION = 0.92F;

    private RainbowText() {
    }

    /** 当前轮次的颜色（所有字共用这一个值）。 */
    public static int currentColor() {
        float t = (float) ((System.currentTimeMillis() % PERIOD_MS) / (double) PERIOD_MS);
        return Mth.hsvToRgb(t, SATURATION, 1.0F) & 0xFFFFFF;
    }

    /** 把整串文字全部染成同一个正在流动的颜色；每帧调用即可。 */
    public static Component of(String text) {
        TextColor color = TextColor.fromRgb(currentColor());
        MutableComponent out = Component.empty();
        for (int i = 0; i < text.length(); i++) {
            out.append(Component.literal(String.valueOf(text.charAt(i)))
                    .setStyle(Style.EMPTY.withColor(color)));
        }
        return out;
    }
}
