package net.crossbound.compat;

import com.google.common.collect.HashBiMap;
import org.confluence.lib.common.component.ModRarity;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.lang.reflect.Field;

/**
 * 往汇流的稀有度表里注册一个真正的 RAINBOW 档。
 *
 * <p>背景：泰拉瑞亚的 rainbow 是「彩色」稀有度；汇流的 {@code ModRarity} 在 1.20.1 里
 * 只有 GRAY..PURPLE 十三个固定色 + EXPERT/MASTER/QUEST，没有 RAINBOW，
 * 所以它自己的 EXPERT(-1) / MASTER(-2) 最终都被 {@code withColor(int)} 渲染成白色。</p>
 *
 * <p>这里做的是「补上这个常量」，而不是另开一套显示：
 * 新建 {@code ModRarity("rainbow", 0xFFFFFF)}（白色作为兜底色，真正的渐变由
 * {@code client/RainbowTooltip} 在 RenderTooltipEvent.GatherComponents 里逐字上色），
 * 再塞进汇流的 {@code ModRarity.TIER}（{@code HashBiMap<Integer, ModRarity>}）。
 * 这样 {@code ModRarity.getRarity(stack)} 读回来的就是 rainbow，
 * 任何走汇流稀有度的地方（商店排序、稀有度提示）都会认同它。</p>
 */
public final class ConfluenceRainbow {

    private static final Logger LOG = LogUtils.getLogger();

    /** 泰拉 rainbow 的兜底色；实际显示由客户端逐字渐变覆盖 */
    public static final int FALLBACK_COLOR = 0xFFFFFF;

    private static ModRarity rainbow;
    private static boolean tried;

    private ConfluenceRainbow() {
    }

    /** 取（首次调用时注册）rainbow 稀有度；没装汇流返回 null。 */
    public static ModRarity get() {
        if (tried) {
            return rainbow;
        }
        tried = true;
        try {
            rainbow = findExisting();
            if (rainbow == null) {
                rainbow = new ModRarity("rainbow", FALLBACK_COLOR);
                int key = nextFreeTier();
                tier().put(key, rainbow);
                LOG.info("[crossbound] 已向汇流注册 rainbow 稀有度：TIER={} name={}", key, rainbow.name());
            }
        } catch (Throwable t) {
            LOG.warn("[crossbound] 注册 rainbow 稀有度失败，回退到 light_purple", t);
            rainbow = null;
        }
        return rainbow;
    }

    /** 如果别的模组/更高版本已经注册过同名档，直接复用。 */
    private static ModRarity findExisting() throws Exception {
        for (ModRarity r : tier().values()) {
            if (r != null && "rainbow".equalsIgnoreCase(r.name())) {
                return r;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static HashBiMap<Integer, ModRarity> tier() throws Exception {
        Field f = ModRarity.class.getField("TIER");
        return (HashBiMap<Integer, ModRarity>) f.get(null);
    }

    private static int nextFreeTier() throws Exception {
        int max = -1;
        for (Integer k : tier().keySet()) {
            if (k != null && k > max) {
                max = k;
            }
        }
        return max + 1;
    }
}
