package net.crossbound.geckolib;

import net.crossbound.item.SaharaSlicersItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * 撒哈拉双刀的 3D 手持模型。
 * <p>
 * 两套贴图：本体（暖金）与交替版（赤铁），由 {@code SlicerItemRenderer} 按物品 NBT 选择。
 * geo 只有一根骨 {@code blade}，不含动画（空动画表也要给，GeckoLib 会去读）。
 */
public class SaharaSlicersGeoModel extends GeoModel<SaharaSlicersItem> {
		public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/item/sahara_slicers.animation.json");
	/** 本体：原贴图挤出体。 */
	public static final ResourceLocation MODEL_MAIN = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/item/sahara_slicers.geo.json");
	public static final ResourceLocation TEXTURE_MAIN = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/item/sahara_slicers_hand.png");
	/** 交替版：另一张原贴图的挤出体。 */
	public static final ResourceLocation MODEL_ALT = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/item/sahara_slicers_alt.geo.json");
	public static final ResourceLocation TEXTURE_ALT = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/item/sahara_slicers_hand_alt.png");
	/** 本体贴图。 */
		/** 交替贴图（命中一次换成这一张）。 */
	
	private final ResourceLocation model;
	private final ResourceLocation texture;

	public SaharaSlicersGeoModel(ResourceLocation model, ResourceLocation texture) {
		this.model = model;
		this.texture = texture;
	}

	@Override
	public ResourceLocation getModelResource(SaharaSlicersItem animatable) {
		return model;
	}

	@Override
	public ResourceLocation getTextureResource(SaharaSlicersItem animatable) {
		return texture;
	}

	@Override
	public ResourceLocation getAnimationResource(SaharaSlicersItem animatable) {
		return ANIMATION;
	}
}
