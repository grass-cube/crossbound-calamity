package net.crossbound.client;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.crossbound.entity.DesertScourgeBodyEntity;
import net.crossbound.entity.DesertScourgeEntity;
import net.crossbound.util.CrossboundSoundsRef;

/**
 * 蠕虫钻地时的挖掘声，逻辑照抄《汇流来世》的 {@code WormDigSoundHandler}：
 * <ul>
 *   <li>纯客户端判断——服务端不知道玩家能不能听见，也没必要发网络包；</li>
 *   <li>只有「在实心方块里 + 正在移动 + 离玩家 16 格内」的体节才发声；</li>
 *   <li>同一条虫的所有体节共用一个播放间隔，避免几十节各响一次变成噪音；</li>
 *   <li>间隔按距离缩放：泰拉的 10–20 tick 换算成 MC 的 4–7 tick。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "crossbound", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ScourgeDigSound {
	private static final double SOUND_RANGE_SQUARED = 16.0 * 16.0;
	/** 每条虫的上次播放时间（key 用虫头，体节共享） */
	private static final Map<Entity, Long> NEXT_SOUND = new IdentityHashMap<>();
	private static ClientLevel soundLevel;
	private static long tick;
	private static long nextPlayTick;

	private ScourgeDigSound() {
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != soundLevel || minecraft.player == null) {
			NEXT_SOUND.clear();
			soundLevel = minecraft.level;
			tick = nextPlayTick = 0;
		}
		if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
			return;
		}
		tick++;
		NEXT_SOUND.entrySet().removeIf(entry -> entry.getKey().level() != soundLevel
				|| !entry.getKey().isAlive() || entry.getKey().isRemoved() || tick > entry.getValue() + 20);
		if (tick < nextPlayTick) {
			return;
		}

		Entity source = null;
		Entity owner = null;
		double nearest = SOUND_RANGE_SQUARED;
		for (Entity entity : minecraft.level.entitiesForRendering()) {
			boolean ours = entity instanceof DesertScourgeEntity || entity instanceof DesertScourgeBodyEntity;
			if (!ours || !entity.isAlive() || entity.isRemoved() || entity.isSilent()) {
				continue;
			}
			Entity head = entity instanceof DesertScourgeBodyEntity body && body.head != null
					? body.head
					: entity;
			if (head == null || !head.isAlive() || tick < NEXT_SOUND.getOrDefault(head, 0L)) {
				continue;
			}
			double distance = entity.distanceToSqr(minecraft.player);
			if (distance > nearest || !isMoving(entity) || !insideSolid(entity)) {
				continue;
			}
			source = entity;
			owner = head;
			nearest = distance;
		}
		if (source == null) {
			return;
		}
		minecraft.getSoundManager().play(new EntityBoundSoundInstance(CrossboundSoundsRef.dig(),
				SoundSource.HOSTILE, 0.75F, 1.0F, source, SoundInstance.createUnseededRandom().nextLong()));
		NEXT_SOUND.put(owner, tick + intervalTicks(owner.distanceTo(minecraft.player)));
		// 多条虫也不同帧叠播
		nextPlayTick = tick + 4;
	}

	/** 体节靠位置同步移动，速度向量基本是 0，只能比上一刻坐标 */
	private static boolean isMoving(Entity entity) {
		double dx = entity.getX() - entity.xOld;
		double dy = entity.getY() - entity.yOld;
		double dz = entity.getZ() - entity.zOld;
		return dx * dx + dy * dy + dz * dz >= 1.0E-6;
	}

	private static int intervalTicks(double distanceBlocks) {
		return (int) Math.ceil(Mth.clamp(distanceBlocks * 16.0 / 40.0, 10.0, 20.0) / 3.0);
	}

	/** 只认真正有碰撞形状的方块，空气和液体不算「在土里」 */
	private static boolean insideSolid(Entity entity) {
		var bounds = entity.getBoundingBox();
		var entityShape = Shapes.create(bounds);
		for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(bounds.minX), Mth.floor(bounds.minY), Mth.floor(bounds.minZ),
				Mth.floor(bounds.maxX), Mth.floor(bounds.maxY), Mth.floor(bounds.maxZ))) {
			if (!entity.level().getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
				continue;
			}
			var shape = entity.level().getBlockState(pos).getCollisionShape(entity.level(), pos);
			if (!shape.isEmpty() && Shapes.joinIsNotEmpty(entityShape, shape.move(pos.getX(), pos.getY(), pos.getZ()), BooleanOp.AND)) {
				return true;
			}
		}
		return false;
	}
}
