package net.crossbound.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 「传颂之物」的首次击杀记录（世界存档级，跨重启保留）。
 *
 * <p>为什么不用 {@code player.getPersistentData()}：玩家身上的 ForgeData 在部分退出/重进路径上
 * 会丢（实测重启游戏后首次击杀被重新计算）。{@link SavedData} 由 {@code DimensionDataStorage}
 * 直接写进 {@code <world>/data/crossbound_lore_kills.dat}，是官方给「世界级持久记录」用的容器。</p>
 *
 * <p>结构：{@code Player -> "PlayerKills" : List<String> (实体 id)}。</p>
 */
public class LoreKillsData extends SavedData {
	private static final String NAME = "crossbound_lore_kills";
	private static final String KEY_PLAYER = "Player";
	private static final String KEY_KILLS = "PlayerKills";

	private final Map<UUID, Set<String>> kills = new HashMap<>();

	public static LoreKillsData get(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		return overworld.getDataStorage().computeIfAbsent(LoreKillsData::load, LoreKillsData::new, NAME);
	}

	public static LoreKillsData load(CompoundTag tag) {
		LoreKillsData data = new LoreKillsData();
		ListTag players = tag.getList(KEY_PLAYER, Tag.TAG_COMPOUND);
		for (int i = 0; i < players.size(); i++) {
			CompoundTag entry = players.getCompound(i);
			if (!entry.hasUUID("UUID")) {
				continue;
			}
			UUID uuid = entry.getUUID("UUID");
			Set<String> set = new HashSet<>();
			ListTag list = entry.getList(KEY_KILLS, Tag.TAG_STRING);
			for (int j = 0; j < list.size(); j++) {
				set.add(list.getString(j));
			}
			data.kills.put(uuid, set);
		}
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		ListTag players = new ListTag();
		kills.forEach((uuid, set) -> {
			CompoundTag entry = new CompoundTag();
			entry.putUUID("UUID", uuid);
			ListTag list = new ListTag();
			for (String id : set) {
				list.add(StringTag.valueOf(id));
			}
			entry.put(KEY_KILLS, list);
			players.add(entry);
		});
		tag.put(KEY_PLAYER, players);
		return tag;
	}

	/** 该玩家是否已经拿过这个实体的传颂之物 */
	public boolean has(UUID player, String entityId) {
		Set<String> set = kills.get(player);
		return set != null && set.contains(entityId);
	}

	/** 记录一次首次击杀（会自动标脏存档） */
	public void mark(UUID player, String entityId) {
		kills.computeIfAbsent(player, k -> new HashSet<>()).add(entityId);
		this.setDirty();
	}
}
