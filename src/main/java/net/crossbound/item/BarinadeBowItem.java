package net.crossbound.item;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.confluence.mod.common.entity.projectile.arrow.BaseArrowEntity;
import org.confluence.mod.common.item.arrow.BaseTerraArrowItem;
import org.confluence.mod.common.item.bow.BaseTerraBowItem;

import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.entity.FinWingArrowEntity;
import net.crossbound.init.CrossboundExtraProjectiles;

/**
 * 巴林内德弓（Barinade）。
 *
 * <p>整个弓的行为照抄汇流的 {@link BaseTerraBowItem}（拉弓、蓄力、附魔、多矢、偏移、
 * 命中效果全走它的管线；汇流没有耐久度概念，所以我们也不设耐久），我们只提供三个常量式的覆写：
 * <ul>
 *   <li>多矢数 2 —— 一发普通箭变成两支；</li>
 *   <li>侧向偏移 —— 两支箭各偏一点，射出去后靠 {@link FinWingArrowEntity} 的追踪收回准星；</li>
 *   <li>弹幕换成鳍翼箭 —— 高速、无重力、不穿透。</li>
 * </ul>
 * wiki：伤害 5、击退 2.2、使用时间 24、稀有度 2（绿）、售价 40 银。
 */
public class BarinadeBowItem extends BaseTerraBowItem {
	/** 多矢的侧向偏移，照 TheBeesKnees 的写法每支递减 0.25（单位是「射击本地坐标」的 x） */
	private static final float SPREAD = 0.25F;

	public BarinadeBowItem(Item.Properties properties) {
		// BaseTerraBowItem 的 getFullDrawDamage() = baseDamage * 3，多矢再按数量均分。
		// 灾厄 wiki 的 5 是「每支鳍翼箭」的伤害，两支合计 10，所以满蓄力总伤害要给到 10：
		// 10 / 3 = 3.3333f → 满蓄力 10 → 每支 5（不再覆写 customArrow 硬写伤害）。
		super(10.0F / 3.0F, properties);
	}

	@Override
	protected int getMultiShootCount() {
		return 2;
	}

	/** 只有普通箭会被拆成两支；汇流的特殊箭（BaseTerraArrowItem）保持它自己的表现 */
	@Override
	protected boolean canMultiShoot(ItemStack ammoStack) {
		return !(ammoStack.getItem() instanceof BaseTerraArrowItem);
	}

	@Override
	protected Vec3 getMultiShootOffset(int index, int count) {
		return new Vec3(-index * SPREAD, 0.0D, 0.0D);
	}

	@Override
	public BaseArrowEntity createCustomArrow(LivingEntity shooter, ItemStack bowStack, ItemStack ammoStack) {
		return new FinWingArrowEntity(CrossboundExtraProjectiles.FIN_WING_ARROW.get(), shooter,
				bowStack.copyWithCount(1), ammoStack);
	}

	/** BaseTerraBowItem 在建好箭、定好 fullPull 之后回调这里，正好用来塞汇聚点 */
	@Override
	public void modifyArrowEntity(BaseArrowEntity arrow) {
		if (!(arrow instanceof FinWingArrowEntity fin)) {
			return;
		}
		fin.setConvergePoint(computeAimPoint(arrow.getOwner()));
	}

	/**
	 * 与汇流肌腱弓一致：满蓄力时在玩家坐标播一次 {@code confluence:bow_cooldown_recovery}
	 * （即「弦拉满了」的提示音）。这个开关默认 false，只有覆写成 true，
	 * {@code BaseTerraBowItem#onUseTick} 里那段
	 * {@code hasFullPullHitEffect() && charge >= 16 && charge - 1 < 16} 才会放行。
	 * 其余音效（松手时的射击声、音调随蓄力值变化）全部走它自己的 releaseUsing，不需要我们插手。
	 */
	@Override
	protected boolean hasFullPullHitEffect() {
		return true;
	}

	/**
	 * 伤害显示：每支鳍翼箭的满蓄力伤害 × 玩家的远程伤害加成。
	 *
	 * <p>满蓄力总伤害 10、两支均分 = 每支 5，正好是灾厄 wiki 的 5 点；乘上
	 * {@code confluence:ranged_damage} 之后，身上每多一件远程加成装备，数字就跟着涨，
	 * 与汇流自己的弓（肌腱弓 15.6 → 带 19.8% 加成时 18.68）是同一套口径。
	 *
	 * <p>这个乘数<b>不需要</b>我们往箭身上再乘一次：汇流的
	 * {@code LibGameEvents} 在 LivingHurt 阶段会对所有
	 * {@code DamageTypeTags.IS_PROJECTILE} 的伤害调用
	 * {@code LibAttributes.applyRangedDamage(attacker, source, amount)}，
	 * 内部就是 {@code amount * attacker.getAttributeValue(ranged_damage)}。
	 * 箭本身就是弹射物伤害源，所以打出去的伤害已经吃过这层加成了；这里只负责让显示跟上。
	 */
	@Override
	public double getTooltipDamage(ItemStack stack, double rangedMultiplier) {
		return getFullDrawDamage() / (double) getMultiShootCount() * rangedMultiplier;
	}


	/** 准星落点：射线打到方块就是命中点，打到空气就取「视线 48 格」上的点 */
	private static Vec3 computeAimPoint(@Nullable net.minecraft.world.entity.Entity owner) {
		if (owner instanceof Player player) {
			HitResult hit = player.pick(48.0D, 0.0F, false);
			if (hit.getType() == HitResult.Type.BLOCK) {
				return ((BlockHitResult) hit).getLocation();
			}
			return player.getEyePosition().add(player.getLookAngle().scale(48.0D));
		}
		if (owner != null) {
			return owner.getEyePosition().add(owner.getLookAngle().scale(48.0D));
		}
		return Vec3.ZERO;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.crossbound.barinade.desc").withStyle(ChatFormatting.GRAY));
	}

	/** 泰拉武器没有耐久度：SwordItem 会按 Tiers 自动套上耐久（铁 250），这里一律关掉 */
	@Override
	public boolean canBeDepleted() {
		return false;
	}
}
