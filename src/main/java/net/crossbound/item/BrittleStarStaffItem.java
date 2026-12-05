package net.crossbound.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

import net.crossbound.CrossboundMod;
import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.entity.BrittleStarMinion;
import net.crossbound.init.CrossboundExtraMinions;
import org.confluence.mod.common.item.summon.SummonerWeaponItem;
import org.confluence.mod.common.summoner.SummonerHelper;
import org.confluence.mod.common.summoner.attachmentEntity.PathNode;
import org.confluence.mod.common.summoner.minion.MinionSlotType;

/**
 * 海蛇尾法杖（Brittle Star Staff）。
 *
 * <p>灾厄数据（[wiki](https://calamitymod.wiki.gg/wiki/Brittle_Star_Staff)）：召唤伤害 10、击退 2（Very Weak）、
 * 使用时间 36（Very Slow）、稀有度 2（绿）、卖出 40 银、荒漠灾虫 25% / 宝藏袋 33.33% 掉落。
 * 换算按本模组规则（伤害 ×0.338）：10 → 3.4；使用时间 36 帧 ≈ 12 tick。
 *
 * <p>流程同 {@link StormjawStaffItem}：冷却 → swing → Shift 召回 / 否则召唤 → 音效 → sidedSuccess。
 */
public class BrittleStarStaffItem extends SummonerWeaponItem<BrittleStarMinion> {
	public BrittleStarStaffItem() {
		super(ConfluenceCompat.value(ConfluenceCompat.rarity(new Item.Properties().stacksTo(1), "green"), 4000),
				CrossboundExtraMinions.BRITTLE_STAR,
				MinionSlotType.Minion,
				10.0F, 0.4F, 0.0F,
				() -> SoundEvents.SAND_BREAK,
				null, null);
	}

	@Override
	public void summon(Player player, ItemStack stack) {
		if (player.level().isClientSide()) {
			return;
		}
		BrittleStarMinion minion = this.createMinion(player, stack);
		SummonerHelper helper = SummonerHelper.get(player);
		MinionSlotType slot = this.getSlotType(stack);
		if (!helper.canSummon(slot, minion.getSlotCost())) {
			player.displayClientMessage(Component.translatable("message.crossbound.stormjaw_full"), true);
			return;
		}
		Vec3 center = player.getBoundingBox().getCenter();
		double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
		double radius = 1.2D + player.getRandom().nextDouble() * 0.8D;
		Vec3 spawn = center.add(Math.cos(angle) * radius, 0.6D, Math.sin(angle) * radius);
		minion.init(new PathNode(spawn, player.getYRot(), 0.0F, 0.0F));
		helper.add(minion);
		CrossboundMod.LOGGER.info("[crossbound] 召唤海蛇尾 at {} 已用槽位={}/{}",
				spawn, helper.getUsedSlots(slot), helper.getMaxCount(slot));
	}

	@Override
	public void remove(Player player, ItemStack stack) {
		if (player.level().isClientSide()) {
			return;
		}
		SummonerHelper.get(player).remove(this.getEntityType());
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(Component.translatable("item.crossbound.brittle_star_staff.desc").withStyle(ChatFormatting.GRAY));
	}
}
