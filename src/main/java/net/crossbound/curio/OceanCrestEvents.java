package net.crossbound.curio;

import net.crossbound.item.OceanCrestItem;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 海波项链的「潮湿时 +15% 挖掘速度」。
 *
 * 1.20.1 没有 mining speed 属性，挖掘速度是 PlayerEvent.BreakSpeed 里的一个浮点值，
 * 所以只能在事件里乘系数；判定「潮湿」用玩家身体在水里或眼睛在水里（后者覆盖只露头的情况）。
 * 注意：BreakSpeed 双端都会触发，客户端负责手感、服务端负责校验，两边都要加，不能只加一侧。
 */
@Mod.EventBusSubscriber(modid = "crossbound")
public final class OceanCrestEvents {
    private OceanCrestEvents() {
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player == null) return;
        if (!OceanCrestItem.isWearing(player)) return;
        // 维基的「潮湿」= ①露天淋雨 ②有 Wet 减益 ③泡在水里
		// isInWaterRainOrBubble() 已覆盖 ① 与 ③（含气泡柱）；汇流 1.20.1 没有 wet 减益，② 无对应物
		boolean wet = player.isInWaterRainOrBubble() || player.isEyeInFluid(FluidTags.WATER);
        if (!wet) return;
        event.setNewSpeed(event.getNewSpeed() * (1.0F + OceanCrestItem.WET_MINING_BONUS));
    }
}
