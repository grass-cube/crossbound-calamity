package net.crossbound.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 荒漠灾虫传说（Lore）。
 *
 * <p>灾厄的 Lore 物品是「放下后显示背景故事」；这里做成**物品信息**：
 * 悬停时只有一行提示，按住 Shift 才展开正文（与灾厄的 Lore 阅读体验接近，又不用额外 GUI）。
 * 原文取自 Calamity 2.2.4 的
 * {@code Localization/en-US/Mods.CalamityMod.Items.Lore.hjson:259 LoreDesertScourge}。</p>
 */
public class DesertScourgeLoreItem extends Item {
	private static final String[] ZH = {
			"它曾是一条威严的海蛇，除了被它吞食的微小生物，谁也不曾受它威胁。",
			"伊尔梅里斯被焚毁之后，它学会了猎杀。为了活下去，它很快懂得了去追逐更大的猎物。",
			"可惜对这只灾虫而言，它最终似乎也成了猎物——毕竟海里总会有更大的鱼。"
	};

	public DesertScourgeLoreItem() {
		super(net.crossbound.compat.ConfluenceCompat.rarity(new Item.Properties().stacksTo(1), "blue"));
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		if (ClientShift.held()) {
			for (String line : ZH) {
				tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			}
		} else {
			tooltip.add(Component.translatable("item.crossbound.desert_scourge_lore.hint")
					.withStyle(ChatFormatting.DARK_GRAY));
		}
	}

	/** Shift 状态只在客户端有意义；服务端调用时恒为 false，避免加载客户端类。 */
	private static boolean isClient() {
		return FMLEnvironment.dist == Dist.CLIENT;
	}

	private static final class ClientShift {
		private ClientShift() {
		}

		static boolean held() {
			return isClient() && net.minecraft.client.gui.screens.Screen.hasShiftDown();
		}
	}
}
