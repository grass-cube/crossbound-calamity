package net.crossbound.event;

import net.crossbound.init.CrossboundModItems;
import net.crossbound.world.LoreKillsData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Boss 首次击杀掉落「传颂之物」。
 *
 * <p>灾厄里 Lore 物品是「每个玩家第一次击败该 Boss 时掉一份」，所以这里按玩家存标记。
 * 标记放在世界存档级的 {@link LoreKillsData}（SavedData，由 DimensionDataStorage 写到
 * {@code <world>/data/crossbound_lore_kills.dat}），而不是 {@code player.getPersistentData()}
 * —— 后者实测重启游戏后会丢，导致「首次击杀」被重新计算、反复掉落。</p>
 */
@Mod.EventBusSubscriber(modid = "crossbound")
public final class LoreDrops {
	private static final Map<String, Supplier<Item>> TABLE = new LinkedHashMap<>();

	static {
		TABLE.put("crossbound:desert_scourge", () -> CrossboundModItems.DESERT_SCOURGE_LORE.get());
		TABLE.put("confluence:king_slime", () -> CrossboundModItems.LORE_KING_SLIME.get());
		TABLE.put("confluence:eye_of_cthulhu", () -> CrossboundModItems.LORE_EYE_OF_CTHULHU.get());
		TABLE.put("confluence:eater_of_worlds", () -> CrossboundModItems.LORE_EATER_OF_WORLDS.get());
		TABLE.put("confluence:brain_of_cthulhu", () -> CrossboundModItems.LORE_BRAIN_OF_CTHULHU.get());
		TABLE.put("confluence:queen_bee", () -> CrossboundModItems.LORE_QUEEN_BEE.get());
		TABLE.put("confluence:skeletron", () -> CrossboundModItems.LORE_SKELETRON.get());
		TABLE.put("confluence:wall_of_flesh", () -> CrossboundModItems.LORE_WALL_OF_FLESH.get());
		TABLE.put("confluence:the_destroyer", () -> CrossboundModItems.LORE_DESTROYER.get());
		TABLE.put("confluence:skeletron_prime", () -> CrossboundModItems.LORE_SKELETRON_PRIME.get());
		TABLE.put("confluence:plantera", () -> CrossboundModItems.LORE_PLANTERA.get());
		TABLE.put("confluence:retinazer", () -> CrossboundModItems.LORE_TWINS.get());
		TABLE.put("confluence:spazmatism", () -> CrossboundModItems.LORE_TWINS.get());
	}

	private LoreDrops() {
	}

	@SubscribeEvent
	public static void onDeath(LivingDeathEvent event) {
		LivingEntity dead = event.getEntity();
		if (!(dead.level() instanceof ServerLevel serverLevel)) {
			return;
		}
		if (!(event.getSource().getEntity() instanceof Player killer)) {
			return;
		}
		// 沙漠祸害与荒漠灾虫共用实体类型，不能给它发传颂之物
		if (dead instanceof net.crossbound.entity.DesertScourgeEntity scourge && scourge.isNuisance()) {
			return;
		}
		ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(dead.getType());
		if (id == null) {
			return;
		}
		Supplier<Item> supplier = TABLE.get(id.toString());
		if (supplier == null) {
			return;
		}
		LoreKillsData data = LoreKillsData.get(serverLevel.getServer());
		if (data.has(killer.getUUID(), id.toString())) {
			return;
		}
		data.mark(killer.getUUID(), id.toString());
		serverLevel.addFreshEntity(new ItemEntity(serverLevel,
				dead.getX(), dead.getY() + 0.5D, dead.getZ(), new ItemStack(supplier.get())));
	}
}
