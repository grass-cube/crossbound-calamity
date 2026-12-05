package net.crossbound.network;

import java.util.function.Supplier;

import net.crossbound.CrossboundMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

/**
 * 服务端 → 客户端：标枪碎裂时把「位置 + 出手速度」发给附近玩家，
 * 由客户端用我们自己建的 5 块碎片模型播物理碎裂（不走原版粒子）。
 */
public record ScourgeShardBurstPacket(double x, double y, double z, float mx, float my, float mz, int shards) {
	/** 满量碎裂（10 片）。 */
	public static final int FULL = 10;
	public static void encode(ScourgeShardBurstPacket msg, FriendlyByteBuf buf) {
		buf.writeDouble(msg.x);
		buf.writeDouble(msg.y);
		buf.writeDouble(msg.z);
		buf.writeFloat(msg.mx);
		buf.writeFloat(msg.my);
		buf.writeFloat(msg.mz);
		buf.writeVarInt(msg.shards);
	}

	public static ScourgeShardBurstPacket decode(FriendlyByteBuf buf) {
		return new ScourgeShardBurstPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(),
				buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt());
	}

	public static void handle(ScourgeShardBurstPacket msg, Supplier<NetworkEvent.Context> ctx) {
		NetworkEvent.Context context = ctx.get();
		context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
				() -> () -> net.crossbound.client.ScourgeShardFx.burst(msg.x, msg.y, msg.z, msg.mx, msg.my, msg.mz, msg.shards)));
		context.setPacketHandled(true);
	}

	public static void send(ServerLevel level, Vec3 pos, Vec3 motion) {
		send(level, pos, motion, FULL);
	}

	public static void send(ServerLevel level, Vec3 pos, Vec3 motion, int shards) {
		ScourgeShardBurstPacket packet = new ScourgeShardBurstPacket(pos.x, pos.y, pos.z,
				(float) motion.x, (float) motion.y, (float) motion.z, shards);
		for (ServerPlayer player : level.players()) {
			if (player.distanceToSqr(pos) <= 64.0D * 64.0D) {
				CrossboundMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), packet);
			}
		}
	}
}
