package net.crossbound.procedures; // 1. 包名改为 crossbound

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.Tags;
import net.minecraft.world.phys.AABB;
import java.util.List;
import net.crossbound.init.CrossboundModEntities; // 2. 导入改为 CrossboundModEntities

public class DesertmedallionYouJiKongQiShiShiTiDeWeiZhiProcedure {
    public static void execute(LevelAccessor world, Entity entity) {
        if (entity == null)
            return;
        
        if (entity instanceof Player _player) {
            // 1. 获取群系并判断是否为沙漠
            Holder<Biome> currentBiomeHolder = world.getBiome(BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()));
            boolean isDesert = currentBiomeHolder.is(Tags.Biomes.IS_DESERT);
            
            if (isDesert) {
                if (world instanceof ServerLevel _level) {
                    // 2. 检测：在玩家周围 128 格内，是否已经存在荒漠灾虫
                    List<Entity> existingBosses = _level.getEntitiesOfClass(
                        Entity.class, 
                        entity.getBoundingBox().inflate(128.0), // 范围半径 128
                        e -> e.getType() == CrossboundModEntities.DESERT_SCOURGE.get() // 3. 这里也改为 CrossboundModEntities
                    );
                    
                    if (!existingBosses.isEmpty()) {
                        // 如果找到了，就不生成，并提示玩家
                        if (!_player.level().isClientSide()) {
                            _player.displayClientMessage(Component.literal("荒漠灾虫已经在附近了，无法重复召唤！"), true);
                        }
                        return; // 直接结束方法，不再往下执行生成逻辑
                    }
                    
                    // 3. 如果附近没有，则生成 Boss：照搬汇流 ModUtils.summonBoss —— 在玩家周围 30~50 格随机取点
                    BlockPos origin = BlockPos.containing(entity.getX(), entity.getY(), entity.getZ());
                    double spawnX = origin.getX() + 0.5D + randomFromTo(_level.getRandom(), 30.0D, 50.0D);
                    double spawnZ = origin.getZ() + 0.5D + randomFromTo(_level.getRandom(), 30.0D, 50.0D);
                    // 贴地表（MOTION_BLOCKING 会跳过树叶/水），与汇流一致
                    int surfaceY = _level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                            net.minecraft.util.Mth.floor(spawnX), net.minecraft.util.Mth.floor(spawnZ));
                    double spawnY = surfaceY + 0.5D;
                    // 与玩家高差超过 50 格就不贴地表，直接用玩家高度（防止地表取到别的层）
                    if (Math.abs(origin.getY() + 0.5D - spawnY) > 50.0D) {
                        spawnY = origin.getY() + 0.5D;
                    }

                    Entity entityToSpawn = CrossboundModEntities.DESERT_SCOURGE.get().create(_level);
                    if (entityToSpawn != null) {
                        entityToSpawn.moveTo(spawnX, spawnY, spawnZ, world.getRandom().nextFloat() * 360F, 0.0F);
                        // create + addFreshEntity 不会走 finalizeSpawn，而血量/攻击/护甲/节数/多人倍率
                        // 全在 finalizeSpawn 里算，所以这里必须手动补一次（否则永远是默认属性、也没有苏醒播报）。
                        if (entityToSpawn instanceof net.minecraft.world.entity.Mob mob) {
                            mob.finalizeSpawn((net.minecraft.world.level.ServerLevelAccessor) _level,
                                    _level.getCurrentDifficultyAt(net.minecraft.core.BlockPos.containing(spawnX, spawnY, spawnZ)),
                                    net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
                        }
                        _level.addFreshEntity(entityToSpawn);
                    }
                }
            } else {
                // 不在沙漠的提示
                if (!_player.level().isClientSide()) {
                    _player.displayClientMessage(Component.literal("这里不是沙漠，无法召唤荒漠灾虫！"), true);
                }
            }
        }
    }

    /** 照搬汇流 LibMathUtils.randomFromTo：以 base 为中心，随机取 [min,max] 或 [-max,-min] */
    private static double randomFromTo(net.minecraft.util.RandomSource random, double min, double max) {
        if (random.nextBoolean()) {
            return net.minecraft.util.Mth.nextDouble(random, min, max);
        }
        return net.minecraft.util.Mth.nextDouble(random, -max, -min);
    }
}