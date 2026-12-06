package net.crossbound.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/**
 * 泰拉瑞亚「彩色（rainbow）」稀有度的名字动画 —— 逐字节照抄汇流的实现。
 *
 * <p>汇流的出处是 {@code org.confluence.lib.client.color.ExpertColorAnimation}：
 * 它不按 HSV 走色环，而是<b>逐 tick 只推一个通道、每次 ±7</b>，
 * 一个通道推到 0 或 255 就换下一个通道，六个阶段依次是</p>
 *
 * <pre>
 *   绿 +7  →  红 -7  →  蓝 +7  →  绿 -7  →  红 +7  →  蓝 -7  →  回到第一步
 *   (红→黄)   (黄→绿)   (绿→青)   (青→蓝)   (蓝→洋红)  (洋红→红)
 * </pre>
 *
 * <p>所以观感是：六个饱和色之间以 7 为步长硬切（能看到明显的一格一格），
 * 每个通道需要 {@code ceil(255 / 7) = 37} tick，一轮
 * {@code 37 × 6 = 222} tick ≈ <b>11.1 秒</b>，与实测的「大概 10 秒」对得上。
 * 用 HSV 连续插值做出来的观感完全不同（色彩过渡平滑、没有台阶），这就是之前
 * 「观感完全不同」的原因。</p>
 *
 * <p>颜色直接用系统时钟换算成 tick 求值，不需要每 tick 维护状态，
 * 也就不会因为暂停/失焦而错位。整串文字共用同一个颜色。</p>
 */
public final class RainbowText {

    /** 每 tick 推进的通道步长，与汇流一致 */
    private static final int STEP = 7;
    /** 单个通道从 0 推到 255 需要的 tick 数 */
    private static final int PHASE_TICKS = (255 + STEP - 1) / STEP;
    /** 六个阶段 */
    private static final int PHASES = 6;

    private RainbowText() {
    }

    /** 当前这一 tick 的颜色，所有字共用。 */
    public static int currentColor() {
        long ticks = System.currentTimeMillis() / 50L;
        int phase = (int) ((ticks / PHASE_TICKS) % PHASES);
        // 1..PHASE_TICKS：第一 tick 就已经推进过一次
        int step = (int) (ticks % PHASE_TICKS) + 1;
        int up = Math.min(255, step * STEP);
        int down = Math.max(0, 255 - step * STEP);
        return switch (phase) {
            case 0 -> rgb(255, up, 0);        // 红 → 黄
            case 1 -> rgb(down, 255, 0);      // 黄 → 绿
            case 2 -> rgb(0, 255, up);        // 绿 → 青
            case 3 -> rgb(0, down, 255);      // 青 → 蓝
            case 4 -> rgb(up, 0, 255);        // 蓝 → 洋红
            default -> rgb(255, 0, down);     // 洋红 → 红
        };
    }

    private static int rgb(int r, int g, int b) {
        return (r & 0xFF) << 16 | (g & 0xFF) << 8 | (b & 0xFF);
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
