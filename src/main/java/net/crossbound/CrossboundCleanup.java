package net.crossbound;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.crossbound.entity.DesertScourgeEntity;

/**
 * 清理旧版本留下的「卡在空中的火焰弹」。
 *
 * 旧代码没有维持弹幕速度，SmallFireball 的惯性（每 tick ×0.95）会让它一路衰减，
 * 最后以极低速度永远飘在空中。新代码虽然已经不会再产生这种弹幕，
 * 但已经存进存档的那些还在。这个清理器每 5 秒扫一次：
 *
 *  1. 主人已经死亡 / 被移除的 → 删；
 *  2. 主人是我们 Boss、但速度已经掉到几乎为 0 的（旧弹幕特征）→ 删；
 *  3. 完全没有主人、且存在超过 15 秒的 → 删。
 *
 * 不会碰原版烈焰人的火球（它们的主人不是 DesertScourgeEntity）。
 */
@Mod.EventBusSubscriber
public class CrossboundCleanup {

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (level.getGameTime() % 100 != 0) return;

        int removed = 0;
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof SmallFireball fireball)) continue;

            Entity owner = fireball.getOwner();
            boolean ours = owner instanceof DesertScourgeEntity;
            boolean ownerGone = ours && (!owner.isAlive() || owner.isRemoved());
            boolean decayed = ours && fireball.getDeltaMovement().lengthSqr() < 0.004D;
            boolean orphan = owner == null && fireball.tickCount > 300;

            if (ownerGone || decayed || orphan) {
                fireball.discard();
                removed++;
            }
        }

        if (removed > 0) {
            System.out.println("[crossbound] 清理残留火球 " + removed + " 个");
        }
    }
}
