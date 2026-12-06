package net.crossbound.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.crossbound.CrossboundMod;
import net.crossbound.loot.TreasureBagLoot;

import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.compat.RainbowText;

public class TreasurebagdesertscourgeItem extends Item {
	/** confluence:terra_operation —— 照抄汇流的开包音效；没装汇流时退回原版拾取音 */
	private static final SoundEvent TERRA_OPERATION = resolveTerraOperation();

	private static SoundEvent resolveTerraOperation() {
		SoundEvent sound = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS
				.getValue(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("confluence", "terra_operation"));
		return sound != null ? sound : SoundEvents.ITEM_PICKUP;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return false;
	}

	public TreasurebagdesertscourgeItem() {
		// 可堆叠 64；掉进火里/岩浆里不会被烧掉
		super(ConfluenceCompat.loot(ConfluenceCompat.value(ConfluenceCompat.rarity(new Item.Properties().stacksTo(64), "rainbow"), 10000), ResourceLocation.fromNamespaceAndPath("crossbound", "treasure_bag/desert_scourge"))); // 彩虹稀有度 + 售价 1 金
	}

	/**
	 * 开包：照抄《汇流来世》TreasureBagItem 的做法 —— 服务端摇战利品表，客户端只放音效。
	 * 每个玩家、每个袋子各摇一次，所以同一个 Boss 掉的袋子开出来的东西不一样。
	 */
	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		ItemStack held = entity.getItemInHand(hand);

		if (world instanceof ServerLevel serverLevel) {
			TreasureBagLoot.open(serverLevel, entity, held);
		} else {
			// 客户端只放音效，实际发物品在服务端做，避免双端重复
			entity.playSound(TERRA_OPERATION, 0.5F, 1.0F);
		}

		entity.swing(InteractionHand.MAIN_HAND, true);
		return InteractionResultHolder.success(held);
	}


	/** 泰拉 rainbow 稀有度：名字逐字渐变 */
	@Override
	public Component getName(ItemStack stack) {
		return RainbowText.of(super.getName(stack).getString());
	}
}
