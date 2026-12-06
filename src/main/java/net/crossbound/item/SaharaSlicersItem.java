package net.crossbound.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.GeoItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;

import org.confluence.lib.common.component.ModRarity;
import org.confluence.mod.common.item.sword.BaseSwordItem;
import org.confluence.lib.common.LibAttributes;
import org.mesdag.portlib.wrapper.world.entity.ai.attributes.PortAttributeModifier;
import org.confluence.mod.common.item.sword.SwordDefinition;


import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.entity.SaharaBoltEntity;
import net.crossbound.init.CrossboundExtraProjectiles;

/**
 * 萨哈拉切割者（Sahara Slicers）。
 *
 * <p>照灾厄 wiki：短剑（近战），伤害 20、击退 6、暴击 4%、使用时间 12、稀有度 2（绿）、售价 40 银，
 * 荒漠灾虫 25% / 宝藏袋 33.33%。</p>
 *
 * <p>机制：左键是普通短剑攻击（{@link BaseSwordItem} + {@code withoutSweep()}，短剑不横扫）；
 * 每命中一个敌人存 2 把飞刀（上限 10），右键把其中一把按视线方向掷出，
 * 掷出的飞刀造成 100% 武器伤害。</p>
 */
public class SaharaSlicersItem extends BaseSwordItem implements GeoItem {

	/** 飞刀存量上限。 */
	public static final int MAX_BOLTS = 10;
	/** 每命中一次获得的飞刀数。 */
	public static final int BOLTS_PER_HIT = 2;
	/** 飞刀存货的 NBT 键。 */
	public static final String BOLTS_KEY = "SlicerBolts";
	/** 当前手持那把刀的 NBT 键：0 = hand，1 = hand_alt。 */
	public static final String ALT_KEY = "SlicerAlt";

	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

	public SaharaSlicersItem() {
		// 汇流口径：第 3 参是「总伤害」（内部 getAttackDamage = 值 − 阶级加成 − 1，再由 SwordItem 补齐回原值），
		// 第 4 参是「每秒攻击次数」（内部 getAttackSpeed = 值 − 4，4.0 为不加速的基准）。短剑统一传 3.0。
		// 泰拉 20 伤；汇流把泰拉短剑按约 ×0.5 折算（铜 5→2、铁 8→4、金 12→6、铂金 13→7），故 20 → 10
		super(Tiers.IRON, ModRarity.GREEN, 10, 3.0F,
				SwordDefinition.builder()
						.withoutSweep()
						// wiki：击退 6（Average）。MC 的 ATTACK_KNOCKBACK 基数为 0，折半记 +3（与灾厄其它近战一致的手感）。
						.attribute(Attributes.ATTACK_KNOCKBACK, 3.0F, PortAttributeModifier.Operation.ADD_VALUE)
						// wiki：暴击率 4%。汇流的暴击是玩家属性 CRITICAL_CHANCE，由引擎统一掷骰，
						// 武器只需要挂一条加法修正（SoulLanternItem 就是这么写的）。
						.attribute(LibAttributes.getCriticalChance(), 4.0F, PortAttributeModifier.Operation.ADD_VALUE)
						.properties(properties -> {
							properties.stacksTo(1);
							ConfluenceCompat.value(properties, 4000);
						}));
	}

	/** 当前存货。 */
	public static int getBolts(ItemStack stack) {
		if (stack.getTag() == null || !stack.getTag().contains(BOLTS_KEY)) {
			return 0;
		}
		return Math.max(0, Math.min(MAX_BOLTS, stack.getTag().getInt(BOLTS_KEY)));
	}

	private static void setBolts(ItemStack stack, int bolts) {
		stack.getOrCreateTag().putInt(BOLTS_KEY, Math.max(0, Math.min(MAX_BOLTS, bolts)));
	}

	/** 当前手持的是哪一把：0 = hand，1 = hand_alt。 */
	public static int getAlt(ItemStack stack) {
		if (stack.getTag() == null || !stack.getTag().contains(ALT_KEY)) {
			return 0;
		}
		return stack.getTag().getInt(ALT_KEY) == 0 ? 0 : 1;
	}

	/** 换手：攻击一次就换成另一把（停手后保持最后那把）。 */
	public static void toggleAlt(ItemStack stack) {
		stack.getOrCreateTag().putInt(ALT_KEY, getAlt(stack) == 0 ? 1 : 0);
	}

	/** 命中一次 +2 把，封顶 10；顺带换到另一把刀。 */
	@Override
	protected void onDamage(ItemStack stack, LivingEntity attacker, LivingEntity target, DamageSource source) {
		super.onDamage(stack, attacker, target, source);
		int current = getBolts(stack);
		if (current < MAX_BOLTS) {
			setBolts(stack, current + BOLTS_PER_HIT);
		}
		toggleAlt(stack);
	}

	/** 右键：掷出一把飞刀（存货不足则什么也不做）。 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (getBolts(stack) <= 0) {
			return InteractionResultHolder.fail(stack);
		}
		if (player.getCooldowns().isOnCooldown(this)) {
			return InteractionResultHolder.fail(stack);
		}
		if (!level.isClientSide()) {
			SaharaBoltEntity bolt = new SaharaBoltEntity(level, player, this.getDamage());
			bolt.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.8F, 0.4F);
			level.addFreshEntity(bolt);
			level.playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.7F,
					1.2F / (level.random.nextFloat() * 0.4F + 1.2F));
			setBolts(stack, getBolts(stack) - 1);
		}
		player.getCooldowns().addCooldown(this, 4);
		player.swing(hand, true);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	/**
	 * 照抄汇流的短剑：把 {@code ShortSwordInHandRenderer.INSTANCE} 作为本物品的
	 * {@link net.minecraftforge.client.extensions.common.IClientItemExtensions}。
	 *
	 * <p>它自己不画任何东西，只做两件事：{@code applyForgeHandTransform} 给出第一/第三人称的握持
	 * 偏移与倾角（第一人称戳刺时手的位置就是这套），以及配合 HumanoidModelMixin 调整挥砍时的右臂角度。
	 * 因为我们在 {@code confluence:short_sword} 标签里，进去后所有判断都成立。</p>
	 */
	@Override
	public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
		consumer.accept(net.crossbound.client.renderer.SlicerItemRenderer.INSTANCE);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// 手持只有静态姿势，不需要控制器
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return geoCache;
	}

	@Override
	public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState state, Level level, net.minecraft.core.BlockPos pos,
			Player player) {
		return !player.isCreative();
	}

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
