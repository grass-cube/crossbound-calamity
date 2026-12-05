package net.crossbound.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

/**
 * 宝藏袋开包逻辑，逐行照抄《汇流来世》{@code TreasureBagItem#use}：
 * <ul>
 *   <li>上下文用 {@link LootContextParamSets#GIFT}（不是 CHEST），并塞入玩家与玩家坐标；</li>
 *   <li>{@code count = 潜行 ? 整叠数量 : 1}，即潜行一次开整叠；</li>
 *   <li>每条战利品交给 {@code addItem}，装不下就 {@code drop} 到脚边；</li>
 *   <li>{@code shrink(count)} 无条件执行（创造模式也一样，这点跟原版汇流一致）。</li>
 * </ul>
 */
public final class TreasureBagLoot {
	/** 基础战利品表：data/crossbound/loot_tables/treasure_bag/desert_scourge.json */
	public static final String BASE_PATH = "treasure_bag/desert_scourge";
	/** 困难模式追加圣物：data/crossbound/loot_tables/treasure_bag/desert_scourge_hard.json */
	public static final String HARD_SUFFIX = "_hard";

	private TreasureBagLoot() {
	}

	/**
	 * 表 id 的来源与汇流一致：先读物品自带的 {@code LOOT} 组件，读不到才用默认路径。
	 * 之后仍按难度拼 {@code _hard} 后缀（我们的扩展，用于困难模式追加圣物）。
	 */
	public static ResourceLocation tableId(ServerLevel level, ItemStack stack) {
		ResourceLocation base = net.crossbound.compat.ConfluenceCompat.readLootTable(stack);
		if (base == null) {
			base = ResourceLocation.fromNamespaceAndPath("crossbound", BASE_PATH);
		}
		if (level.getDifficulty() == Difficulty.HARD) {
			return ResourceLocation.fromNamespaceAndPath(base.getNamespace(), base.getPath() + HARD_SUFFIX);
		}
		return base;
	}

	public static ResourceLocation tableId(ServerLevel level) {
		String suffix = level.getDifficulty() == Difficulty.HARD ? HARD_SUFFIX : "";
		return ResourceLocation.fromNamespaceAndPath("crossbound", BASE_PATH + suffix);
	}

	/**
	 * 打开宝藏袋。
	 *
	 * @return 实际开出的袋数（潜行时是整叠）
	 */
	public static int open(ServerLevel level, Player player, ItemStack stack) {
		LootParams params = new LootParams.Builder(level)
				.withParameter(LootContextParams.ORIGIN, player.position())
				.withParameter(LootContextParams.THIS_ENTITY, player)
				.withLuck(player.getLuck())
				.create(LootContextParamSets.GIFT);

		LootTable table = level.getServer().getLootData().getLootTable(tableId(level, stack));

		int count = player.isCrouching() ? stack.getCount() : 1;
		if (count <= 0) {
			return 0;
		}

		for (int i = 0; i < count; i++) {
			List<ItemStack> loot = table.getRandomItems(params);
			for (ItemStack drop : loot) {
				if (!drop.isEmpty() && !player.addItem(drop)) {
					player.drop(drop, false, true);
				}
			}
		}

		stack.shrink(count);
		return count;
	}
}
