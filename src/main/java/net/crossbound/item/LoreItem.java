package net.crossbound.item;

import net.crossbound.compat.LoreTexts;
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
 * 通用的「传颂之物」：悬停显示一行提示，按住 Shift 展开正文。
 *
 * <p>正文按 {@code key} 从 {@link LoreTexts} 取；文本全部来自 Calamity 2.2.4 的 Lore 条目译文。</p>
 */
public class LoreItem extends Item {
	private final String key;

	public LoreItem(String key) {
		super(net.crossbound.compat.ConfluenceCompat.rarity(
				new Item.Properties().stacksTo(1), net.crossbound.compat.LoreTexts.tier(key)));
		this.key = key;
	}

	public String key() {
		return key;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
		if (ClientShift.held()) {
			for (String line : LoreTexts.zh(key)) {
				tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
			}
		} else {
			tooltip.add(Component.translatable("item.crossbound.lore.hint").withStyle(ChatFormatting.DARK_GRAY));
		}
	}

	private static final class ClientShift {
		private ClientShift() {
		}

		static boolean held() {
			return FMLEnvironment.dist == Dist.CLIENT && net.minecraft.client.gui.screens.Screen.hasShiftDown();
		}
	}
}
