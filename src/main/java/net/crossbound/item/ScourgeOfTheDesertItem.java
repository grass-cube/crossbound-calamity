package net.crossbound.item;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TridentItem;

import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.crossbound.client.renderer.ScourgeItemRenderer;
import net.crossbound.entity.ScourgeJavelinEntity;

/**
 * 沙漠之灾标枪。
 *
 * <p>手感照原版三叉戟：{@code extends TridentItem} 拿来 {@code UseAnim.SPEAR} 的蓄力动作、
 * 右键进入 using 状态；但松手时力度恒为满——「开始蓄力的瞬间就已经蓄满」。
 * 投掷逻辑在 {@link #releaseUsing}，不调 super（否则会再丢一把原版三叉戟）。
 * 泰拉没有耐久度，所以不扣耐久、也不给 durability。</p>
 *
 * <p>渲染照汇流长矛：物品模型用 {@code forge:separate_transforms}，GUI/地面/固定视角走普通
 * {@code item/generated}（原版绘制，与其它物品完全一致），只有手上才进 GeckoLib 画 3D 模型。</p>
 */
public class ScourgeOfTheDesertItem extends TridentItem implements GeoItem {

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public ScourgeOfTheDesertItem(Properties properties) {
		super(properties);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// 标枪是静态模型，没有骨骼动画
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new ScourgeItemRenderer());
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(this)) {
			return InteractionResultHolder.fail(stack);
		}
		// 保留三叉戟的蓄力姿态（UseAnim.SPEAR），只是松手时一律按满力投出
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(stack);
	}

	/**
	 * 松手投出。
	 *
	 * <p>蓄力只用于摆出举枪的姿势，力度恒为满：{@code timeLeft} 不影响伤害与速度，
	 * 因此「开始蓄力的瞬间就已经蓄满」，点一下右键立刻松手也是满力。</p>
	 */
	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
		if (!(user instanceof Player player)) {
			return;
		}
		if (player.getCooldowns().isOnCooldown(this)) {
			return;
		}
		this.throwJavelin(level, player, stack, 1.0F);
		// 攻击冷却 20 tick（1 秒）：标枪不再回收，靠冷却限制投掷频率。
		player.getCooldowns().addCooldown(this, 20);
		player.swing(InteractionHand.MAIN_HAND, true);
	}

	/** 投出一支标枪（不再回收，靠 20 tick 冷却限制频率）。 */
	private void throwJavelin(Level level, Player player, ItemStack stack, float power) {
		if (level.isClientSide()) {
			return;
		}
		ScourgeJavelinEntity javelin = new ScourgeJavelinEntity(level, player, stack);
		javelin.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.0F + power * 1.2F, 0.6F);
		level.addFreshEntity(javelin);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.0F / (level.random.nextFloat() * 0.4F + 1.2F));
	}

	@Override
	public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(Component.translatable("item.crossbound.scourge_of_the_desert.desc")
				.withStyle(ChatFormatting.GRAY));
	}

	/** 不走原版 trident 的附魔/耐久逻辑：泰拉武器没有耐久。 */
	@Override
	public boolean isEnchantable(ItemStack stack) {
		return stack.getMaxStackSize() == 1;
	}

	/** 泰拉武器没有耐久度：SwordItem 会按 Tiers 自动套上耐久（铁 250），这里一律关掉 */
	@Override
	public boolean canBeDepleted() {
		return false;
	}
}
