package net.crossbound.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.crossbound.entity.TreasureBagEntity;

import java.util.Optional;
import java.util.UUID;

/**
 * 宝藏袋掉落物的可见性判定（只在客户端调用）。
 * 对应汇流来世 TreasureBagItemEntity 的「只有主人看得见」。
 */
public final class TreasureBagVisibility {

	private TreasureBagVisibility() {
	}

	public static boolean isHiddenFromLocal(TreasureBagEntity entity) {
		Player local = Minecraft.getInstance().player;
		if (local == null) {
			return true;
		}
		Optional<UUID> owner = entity.getOwnerUUID();
		return owner.isPresent() && !owner.get().equals(local.getUUID());
	}
}
