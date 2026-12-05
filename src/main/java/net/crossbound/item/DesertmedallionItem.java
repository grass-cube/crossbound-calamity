package net.crossbound.item; // 1. 包名改为 crossbound

import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand; // 2. 补上这个导入

// 3. 过程路径改为 crossbound
import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.procedures.DesertmedallionYouJiKongQiShiShiTiDeWeiZhiProcedure;

public class DesertmedallionItem extends Item {
	public DesertmedallionItem() {
		super(ConfluenceCompat.rarity(new Item.Properties().stacksTo(64), "green")); // 泰拉稀有度 2（绿）
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
		
		// 挥手动画
		entity.swing(InteractionHand.MAIN_HAND);
		
		// 执行召唤逻辑
		DesertmedallionYouJiKongQiShiShiTiDeWeiZhiProcedure.execute(world, entity);
		
		return ar;
	}
}