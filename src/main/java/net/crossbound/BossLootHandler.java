package net.crossbound;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.crossbound.entity.DesertScourgeEntity;
import net.crossbound.entity.TreasureBagEntity;
import net.crossbound.init.CrossboundModItems;

import java.util.List;

/**
 * 宝藏袋掉落。
 *
 * 两条重要规则：
 *  1. 每个附近玩家各掉一个，且**必须互相间隔 1 格以上** ——
 *     原版 ItemEntity 会自动合并靠得很近的物品，两个袋子生成在同一点会被合成一叠，
 *     合并后只保留其中一个 owner，于是「击杀者看到 2 个、其他人看不到」。
 *  2. 袋子被玩家捡起后再丢出时，owner 置空 → 变成公开掉落，任何人都能看见、能捡。
 */
@Mod.EventBusSubscriber
public class BossLootHandler {

    @SubscribeEvent
    public static void onBossDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof DesertScourgeEntity boss)) return;
        if (boss.isNuisance()) return; // 沙漠祸害不是 Boss，不掉宝藏袋

        Level level = boss.level();
        if (level.isClientSide()) return;

        List<Player> nearbyPlayers = level.getEntitiesOfClass(Player.class,
                boss.getBoundingBox().inflate(128.0),
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative());

        int index = 0;
        int count = Math.max(1, nearbyPlayers.size());
        for (Player player : nearbyPlayers) {
            ItemStack bag = new ItemStack(CrossboundModItems.TREASURE_BAG_DESERTS_COURGE.get());

            // 按圆周分散，半径 1.5 格：两个袋子间距 > 1 格，不会被合并
            double angle = (Math.PI * 2.0 / count) * index++;
            double dx = Math.cos(angle) * 1.5;
            double dz = Math.sin(angle) * 1.5;
            Vec3 pos = boss.position().add(dx, 0.5, dz);

            level.addFreshEntity(new TreasureBagEntity(level, pos, bag, player));
        }
    }

    /**
     * 主人从背包丢出袋子时，把它换成我们的实体。
     * 这里 owner 传 null：捡起过的东西再丢出来就是公开的，谁都能捡。
     */
    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        ItemEntity vanilla = event.getEntity();
        Level level = vanilla.level();
        if (level.isClientSide()) return;

        if (!vanilla.getItem().is(CrossboundModItems.TREASURE_BAG_DESERTS_COURGE.get())) return;
        if (vanilla instanceof TreasureBagEntity) return;

        TreasureBagEntity bag = new TreasureBagEntity(level, vanilla.position(), vanilla.getItem(), null);
        bag.setPickUpDelay(40);
        bag.setDeltaMovement(vanilla.getDeltaMovement());
        level.addFreshEntity(bag);
        vanilla.discard();
    }
}
