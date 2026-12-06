package net.crossbound.util;

import net.minecraft.world.Difficulty;

/**
 * 统一难度缩放表。
 *
 * <p>泰拉/灾厄有「经典 / 专家 / 复仇 / 死亡」四档，MC 只有「和平 / 简单 / 普通 / 困难」。
 * 这里做一对一近似：简单 = 比经典更宽松，普通 = 经典（wiki 数值原样），困难 = 专家。
 * 对应关系写死在下面的常量里，改数值只改这一个文件。</p>
 *
 * <p>为什么血量和伤害分开乘：泰拉的伤害是「对 100 点血量的绝对值」，MC 玩家只有 20 点血，
 * 本模组的换算系数已经把伤害压到 0.338 倍。如果困难再按专家原版把伤害翻倍，
 * 荒漠灾虫 13.5 → 27，一次接触就是满血玩家的 1.35 倍，等于必然秒杀。
 * 所以血量用 1.6（= 灾厄专家 6400/4000），伤害只给 1.4，保持「困难更疼但不至于一击致死」。</p>
 *
 * <p>护甲不做难度缩放：MC 护甲是减伤百分比，乘算后在高护甲区间会变成免疫，
 * 而泰拉的防御是定值减法，两者本来就不是同一种东西。</p>
 */
public final class DifficultyScaling {

    /** 血量倍率：简单 0.80 / 普通 1.00 / 困难 1.60 */
    public static final double HEALTH_EASY = 0.80D;
    public static final double HEALTH_NORMAL = 1.00D;
    public static final double HEALTH_HARD = 1.60D;

    /** 伤害倍率：简单 0.80 / 普通 1.00 / 困难 1.40 */
    public static final double DAMAGE_EASY = 0.80D;
    public static final double DAMAGE_NORMAL = 1.00D;
    public static final double DAMAGE_HARD = 1.40D;

    private DifficultyScaling() {
    }

    public static double health(Difficulty difficulty) {
        return switch (difficulty) {
            case PEACEFUL, EASY -> HEALTH_EASY;
            case NORMAL -> HEALTH_NORMAL;
            case HARD -> HEALTH_HARD;
        };
    }

    public static double damage(Difficulty difficulty) {
        return switch (difficulty) {
            case PEACEFUL, EASY -> DAMAGE_EASY;
            case NORMAL -> DAMAGE_NORMAL;
            case HARD -> DAMAGE_HARD;
        };
    }

    /** 顺带一处常用组合：先乘血量倍率再乘多人因子。 */
    public static double healthWithPlayers(Difficulty difficulty, int players) {
        double multiplayer;
        if (players <= 1) {
            multiplayer = 1.0D;
        } else {
            double bonus = 0.35D;
            double factor = 1.0D + bonus;
            for (int i = 3; i <= players; i++) {
                bonus += (1.0D - bonus) / 3.0D;
                factor += bonus;
            }
            multiplayer = players >= 10 ? (factor * 2.0D + 8.0D) / 3.0D : factor;
        }
        return health(difficulty) * multiplayer;
    }
}
