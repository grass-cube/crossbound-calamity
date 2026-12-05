package net.crossbound.geckolib;

import java.util.function.Consumer;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * 照抄汇流的 {@code org.confluence.mod.client.renderer.item.SimpleGeoItemRenderer}。
 *
 * <p>它本身不做任何摆放，只负责：拿到物品、用三个 {@link ResourceLocation} 现场拼一个匿名
 * {@link GeoModel}，然后懒创建一个<b>原版</b> {@link GeoItemRenderer}。
 * 摆放（gui / 第一人称 / 第三人称 / 地面 / 展示框）全部写在物品模型 JSON 的 {@code display} 段里，
 * 这一层一行变换都不写 —— 汇流就是这么做的。</p>
 */
public class SimpleGeoItemRenderer<T extends net.minecraft.world.item.Item & GeoAnimatable> implements IClientItemExtensions {

	private final ResourceLocation[] locations;
	private BlockEntityWithoutLevelRenderer renderer;

	/** @param locations 依次为 geo、贴图、动画 */
	public SimpleGeoItemRenderer(ResourceLocation... locations) {
		this.locations = locations;
	}

	@Override
	public BlockEntityWithoutLevelRenderer getCustomRenderer() {
		if (this.renderer == null) {
			this.renderer = new GeoItemRenderer<T>(new SimpleModel<T>(this.locations));
		}
		return this.renderer;
	}

	/** 直接给物品用的便捷入口：{@code initializeClient} 里一行即可。 */
	public static <T extends net.minecraft.world.item.Item & GeoAnimatable> void accept(Consumer<IClientItemExtensions> consumer, ResourceLocation... locations) {
		consumer.accept(new SimpleGeoItemRenderer<T>(locations));
	}

	private static class SimpleModel<T extends GeoAnimatable> extends GeoModel<T> {
		private final ResourceLocation[] locations;

		private SimpleModel(ResourceLocation[] locations) {
			this.locations = locations;
		}

		@Override
		public ResourceLocation getModelResource(T animatable) {
			return this.locations[0];
		}

		@Override
		public ResourceLocation getTextureResource(T animatable) {
			return this.locations[1];
		}

		@Override
		public ResourceLocation getAnimationResource(T animatable) {
			return this.locations.length > 2 ? this.locations[2] : null;
		}
	}
}
