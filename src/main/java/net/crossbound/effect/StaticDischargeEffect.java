package net.crossbound.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 静电逸散（Static Discharge）。
 *
 * 灾厄原版数据（calamitymod.wiki.gg/wiki/Static_Discharge）：
 *   玩家  -6   HP/s（移动） / -1.5 HP/s（静止）
 *   敌人  -10  HP/s（移动） / -2.5 HP/s（静止）
 *
 * 本模组是 3D 的，泰拉里「移动」是平面概念；这里按主人的 3D 适配改成：
 *   除了「跳跃（正在上升）」之外，任何位移都按「移动」档结算。
 * 数值一律先取 wiki 的泰拉原始值，再乘项目笔记的换算系数 0.338，
 * 不做「按 MC 血量比例另算一套」——全工程的伤害都用同一个系数，才不掉进「感觉太强/太弱」的坑。
 *
 * 实现要点：
 *   - applyEffectTick 每 tick 双端都会跑，所以开头挡掉客户端，避免重复扣血 / 客户端血量跳。
 *   - 不直接用 hurt(1.0F) 每 10 tick 一次，因为那是「10 次/秒」的粒度，静止档 1.5/s 无法表达；
 *     改用「小数累加器」存在 persistentData 里，攒够 1 点才结算一次整数伤害，
 *     结算前把 invulnerableTime 清零，否则原版 10 tick 无敌帧会把连续伤害吞掉。
 */
public class StaticDischargeEffect extends MobEffect {

    /**
     * 泰拉 → 本模组 的换算系数（项目笔记 §一 资料与数值）：
     * 泰拉的伤害是对 100 点生命值写的绝对值，而 MC 玩家只有 20 点生命值，
     * 所以统一用血量系数 0.338（946/2800，汇流克苏鲁之眼 ÷ 泰拉克苏鲁之眼），
     * 不用伤害系数 0.533 —— 那会让相对致死性变成泰拉时代的 1.6 倍。
     */
    public static final float TERRARIA_TO_MC = 0.338F;

    /** 灾厄玩家档：移动 −6 HP/s、静止 −1.5 HP/s（wiki）。 */
    public static final float TERRARIA_MOVE_PER_SECOND = 6.0F;
    public static final float TERRARIA_STILL_PER_SECOND = 1.5F;

    /** 实际结算值（已换算）：移动 ≈ 2.03 HP/s、静止 ≈ 0.51 HP/s。 */
    public static final float MOVE_DAMAGE_PER_SECOND = TERRARIA_MOVE_PER_SECOND * TERRARIA_TO_MC;
    public static final float STILL_DAMAGE_PER_SECOND = TERRARIA_STILL_PER_SECOND * TERRARIA_TO_MC;

    /** 位移判定阈值：水平速度平方（约 0.055 格/tick 以下视为没动）。 */
    private static final double MOVE_EPSILON_SQR = 3.0E-3D;
    /** 上升速度阈值：超过它算「跳跃」，豁免。 */
    private static final double JUMP_ASCEND_EPSILON = 0.05D;

    private static final String ACC_KEY = "crossbound_static_discharge_acc";

    public StaticDischargeEffect() {
        super(MobEffectCategory.HARMFUL, 0x6FD8FF);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity living, int amplifier) {
        if (living.level().isClientSide()) {
            return;
        }
        // 创造/旁观玩家不结算（和灾厄一致：这类玩家基本不吃伤害）
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        if (!living.isAlive()) {
            return;
        }

        float perSecond = isMoving(living) ? MOVE_DAMAGE_PER_SECOND : STILL_DAMAGE_PER_SECOND;
        if (perSecond <= 0.0F) {
            return;
        }

        float acc = living.getPersistentData().getFloat(ACC_KEY) + perSecond / 20.0F;
        if (acc < 1.0F) {
            living.getPersistentData().putFloat(ACC_KEY, acc);
            return;
        }

        int whole = (int) acc;
        living.getPersistentData().putFloat(ACC_KEY, acc - whole);
        // 绕过原版 10 tick 无敌帧，否则每 10 tick 只能生效一次、静止档完全打不出来
        living.invulnerableTime = 0;
        living.hurt(living.damageSources().magic(), whole);
    }

    /** 除了「向上跳」之外都算移动。 */
    private static boolean isMoving(LivingEntity living) {
        Vec3 motion = living.getDeltaMovement();
        // 跳跃豁免：还在上升就不扣（泰拉没有 Y 轴，这里按主人的 3D 适配要求处理）
        if (motion.y > JUMP_ASCEND_EPSILON) {
            return false;
        }
        return motion.x * motion.x + motion.z * motion.z > MOVE_EPSILON_SQR
                || motion.y < -0.08D; // 快速下落也算位移
    }

    @Override
    public boolean isInstantenous() {
        return false;
    }
}
