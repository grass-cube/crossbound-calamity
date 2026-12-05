package net.crossbound.item;

import java.util.function.Consumer;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.crossbound.compat.ConfluenceCompat;
import net.crossbound.geckolib.DesertScourgeRelicGeoModel;
import net.crossbound.geckolib.SimpleGeoItemRenderer;

import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 荒漠灾虫圣物的物品形态，逐条照抄汇流 {@code RelicBlock$BItem}。
 *
 * <ul>
 *   <li>{@code extends BlockItem implements GeoAnimatable}；</li>
 *   <li>{@code registerControllers} 什么都不做（汇流字节码就是一句 {@code return}）——
 *       所以物品形态不上下飘动，只有方块形态播 idle；</li>
 *   <li>{@code initializeClient} 用 {@link SimpleGeoItemRenderer}（等价于汇流的
 *       {@code SimpleGeoItemRenderer}），摆放全部写在物品模型 JSON 的 {@code display} 段，
 *       渲染器里不加任何变换。</li>
 * </ul>
 */
public class DesertScourgeRelicItem extends BlockItem implements GeoItem {

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public DesertScourgeRelicItem(net.minecraft.world.level.block.Block block) {
		// 与汇流的圣物物品完全一致：裸 Property() + 数据表定价，既无稀有度也无 fireResistant。
		// 依据：RelicBlock$BItem 的构造字节码是 new Item$Properties() 直接交给 BlockItem，
		// 而 confluence 的 data_maps/item/value.json 里 11 件圣物统一是 10000（= 1 金）。
		super(block, ConfluenceCompat.value(new Item.Properties(), 10000));
	}

	/** 照抄汇流：物品形态不注册任何控制器（手上 / 背包里保持静止）。 */
	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// 有意留空
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		SimpleGeoItemRenderer.<DesertScourgeRelicItem> accept(consumer,
				DesertScourgeRelicGeoModel.MODEL,
				DesertScourgeRelicGeoModel.TEXTURE,
				DesertScourgeRelicGeoModel.ANIMATION);
	}

	/** 圣物不带附魔闪光（汇流那版也不带）。 */
	@Override
	public boolean isFoil(ItemStack stack) {
		return false;
	}
}
