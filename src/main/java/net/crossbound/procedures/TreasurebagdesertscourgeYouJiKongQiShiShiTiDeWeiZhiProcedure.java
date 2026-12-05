package net.crossbound.procedures;

import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.Difficulty;

import net.crossbound.init.CrossboundModItems;
import net.crossbound.init.CrossboundModBlocks;

public class TreasurebagdesertscourgeYouJiKongQiShiShiTiDeWeiZhiProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof Player) {
			if (entity instanceof Player _player) {
				ItemStack _setstack = new ItemStack(CrossboundModItems.OCEAN_CREST.get()).copy();
				_setstack.setCount(1);
				ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
			}
			if (entity instanceof Player _player) {
				// 获取物品
				ItemStack _setstack = new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("confluence", "lesser_healing_potion"))).copy();
				// 生成 1 到 8 之间的随机数（nextInt(9) 会生成 0-8，加 8 就是 1-8）
				_setstack.setCount(1 + _player.getRandom().nextInt(8));
				ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
			}
			if (world.getDifficulty() == Difficulty.HARD) {
				if (entity instanceof Player _player) {
					ItemStack _setstack = new ItemStack(CrossboundModBlocks.DESERT_SCOURGE_RELIC.get()).copy();
					_setstack.setCount(1);
					ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
				}
			}
		}
	}
}