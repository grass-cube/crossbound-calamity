package net.crossbound.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;


import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.compat.RainbowText;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * 海波项链（crossbound:ocean_crest）。
 *
 * 效果按泰拉瑞亚维基（Ocean Crest）还原：
 *   1. 站在水下静止时持续恢复氧气（不是「无条件回氧」）；
 *   2. 潮湿状态下挖掘速度 +15%（不是移动速度）。
 *
 * 为什么没有移速：维基上没有这条，之前是我按名字猜的。1.20.1 也没有「挖掘速度」这个属性，
 * 只能挂 PlayerEvent.BreakSpeed，代码在 curio/OceanCrestEvents。
 */
public class OceanCrestItem extends Item implements ICurioItem {
	/** 潮湿时挖掘速度加成（+15%） */
	public static final float WET_MINING_BONUS = 0.15F;

	public OceanCrestItem() {
		super(ConfluenceCompat.value(ConfluenceCompat.rarity(new Item.Properties().stacksTo(1), "rainbow"), 4000));
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
		// 维基没有给这件饰品任何属性加成，效果全部是「能力」而不是属性
		return ImmutableMultimap.of();
	}

	/**
	 * 禁止重复佩戴（照搬 TerraCurio 的 BaseCurioItem#canEquip）：
	 * 那里是 `ctx.cosmetic() || CuriosUtils.noSameCurio(entity, this)`，
	 * 我们改成数一数身上是否已经有同一件饰品。
	 */
	@Override
	public boolean canEquip(SlotContext slotContext, ItemStack stack) {
		if (slotContext.cosmetic()) {
			return true;
		}
		LivingEntity entity = slotContext.entity();
		if (entity == null) {
			return true;
		}
		return !hasSameCurio(entity, this);
	}

	public static boolean hasSameCurio(LivingEntity entity, Item item) {
		return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(entity).map(handler -> {
			for (top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler stacksHandler : handler.getCurios().values()) {
				net.minecraftforge.items.IItemHandler stacks = stacksHandler.getStacks();
				for (int i = 0; i < stacks.getSlots(); i++) {
					if (stacks.getStackInSlot(i).is(item)) {
						return true;
					}
				}
			}
			return false;
		}).orElse(false);
	}

	public static boolean isWearing(LivingEntity entity) {
		return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(entity)
				.map(handler -> handler.findFirstCurio(net.crossbound.init.CrossboundModItems.OCEAN_CREST.get()).isPresent())
				.orElse(false);
	}

	/**
	 * 允许右键直接佩戴。
	 * Curios 的这条默认值是 **false**（ICurio#canRightClickEquip 默认返回 0），
	 * ICurioItem#canEquipFromUse 也只是转调它，所以不覆写就只会在饰品栏里显示、右键毫无反应。
	 */
	@Override
	public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level level,
			java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
		super.appendHoverText(stack, level, tooltip, flag);
		tooltip.add(net.minecraft.network.chat.Component.translatable("item.crossbound.ocean_crest.desc1")
				.withStyle(net.minecraft.ChatFormatting.GRAY));
		tooltip.add(net.minecraft.network.chat.Component.translatable("item.crossbound.ocean_crest.desc2")
				.withStyle(net.minecraft.ChatFormatting.GRAY));
	}

	@Override
	public boolean canRightClickEquip(ItemStack stack) {
		return true;
	}

	/**
	 * 水下回氧：只在「眼睛在水里 + 基本没在动」时补满，出水或游动时按原版消耗。
	 */
	@Override
	public void curioTick(SlotContext slotContext, ItemStack stack) {
		LivingEntity entity = slotContext.entity();
		if (entity == null || entity.level().isClientSide()) return;
		// 维基：standing completely still underwater —— 必须整个人没在水里（脚 + 眼），不是只露眼睛
		if (!entity.isInWater() || !entity.isEyeInFluid(FluidTags.WATER)) return;
		double horizontal = entity.getDeltaMovement().horizontalDistanceSqr();
		boolean standingStill = horizontal < 4.0E-4D && Math.abs(entity.getDeltaMovement().y) < 0.02D;
		if (standingStill) {
			entity.setAirSupply(entity.getMaxAirSupply());
		}
	}
	/**
	 * 手上 / 背包里的彩色流光：照抄汇流 —— 把渲染扩展换成
	 * {@code MutableRenderTypeItemExtension}，第二遍用 {@code GLINT_RAINBOW} 重画模型。
	 * 颜色循环由汇流自己的客户端 tick 驱动，我们不用管。
	 */
	@Override
	public void initializeClient(java.util.function.Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new net.crossbound.client.RainbowGlintExtension());
	}

	/** 泰拉 rainbow 稀有度：名字逐字渐变，任何时候（tooltip / 手持浮层 / curio 面板）都走这里 */
	@Override
	public Component getName(ItemStack stack) {
		return RainbowText.of(super.getName(stack).getString());
	}
}
