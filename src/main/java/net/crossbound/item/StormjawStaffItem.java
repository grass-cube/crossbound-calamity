package net.crossbound.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.entity.BabyStormlionMinion;
import net.crossbound.init.CrossboundExtraMinions;
import org.confluence.mod.common.item.summon.SummonerWeaponItem;
import org.confluence.mod.common.summoner.SummonerHelper;
import org.confluence.mod.common.summoner.attachmentEntity.PathNode;
import org.confluence.mod.common.summoner.minion.MinionSlotType;

/**
 * 风暴之颚法杖（Stormjaw Staff）。
 *
 * <p>直接继承汇流的 {@link SummonerWeaponItem}，所以右键流程（冷却 4 tick → swing → Shift 召回 / 否则召唤
 * → 玩家坐标播音效 → sidedSuccess）整条都是汇流的。我们只覆盖两个消费器：
 * <ul>
 *   <li>{@link #summon}：{@code createMinion} 建实例（含稀有前缀加成）→ 判槽位 {@code canSummon} →
 *       槽满就 actionbar 提示、**不顶掉旧的** → 出生点在玩家包围盒中心外随机水平 1~2 格 → {@code init(path)} → {@code helper.add}。</li>
 *   <li>{@link #remove}：{@code SummonerHelper#remove(type)}，只召回这一种召唤物，和汇流一致。</li>
 * </ul>
 *
 * <p>槽位走汇流真正的 {@code MinionSlotType.Minion}，所以饰品/药水加召唤位对这根法杖同样生效。
 */
public class StormjawStaffItem extends SummonerWeaponItem<BabyStormlionMinion> {
	public StormjawStaffItem() {
		super(ConfluenceCompat.value(ConfluenceCompat.rarity(new Item.Properties().stacksTo(1), "green"), 4000),
				CrossboundExtraMinions.BABY_STORMLION,
				MinionSlotType.Minion,
				5.5F, 0.4F, 0.0F, // 泰拉 11 伤，按要求整体下调 50%
				() -> net.crossbound.init.CrossboundModSounds.STORMLION_DEATH.get(),
				null, null);
	}

	@Override
	public void summon(Player player, ItemStack stack) {
		if (player.level().isClientSide()) {
			return;
		}
		BabyStormlionMinion minion = this.createMinion(player, stack);
		SummonerHelper helper = SummonerHelper.get(player);
		MinionSlotType slot = this.getSlotType(stack);
		if (!helper.canSummon(slot, minion.getSlotCost())) {
			player.displayClientMessage(Component.translatable("message.crossbound.stormjaw_full"), true);
			return;
		}
		Vec3 center = player.getBoundingBox().getCenter();
		double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
		double radius = 1.0D + player.getRandom().nextDouble();
		Vec3 spawn = center.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
		minion.init(new PathNode(spawn, player.getYRot(), 0.0F, 0.0F));
		helper.add(minion);
		net.crossbound.CrossboundMod.LOGGER.info("[crossbound] 召唤幼年风暴蚁狮 at {} 已用槽位={}/{}",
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
		tooltip.add(Component.translatable("item.crossbound.stormjaw_staff.desc").withStyle(ChatFormatting.GRAY));
	}
}
