package net.crossbound.geckolib;

import net.crossbound.entity.StormlionEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/** 风暴蚁狮的 GeckoLib 模型：geo / 贴图 / 动画都来自 stormlion.bbmodel 的转换产物 */
public class StormlionGeoModel extends GeoModel<StormlionEntity> {
	public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/stormlion.geo.json");
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entities/stormlion.png");
	public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/stormlion.animation.json");

	@Override
	public ResourceLocation getModelResource(StormlionEntity animatable) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(StormlionEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(StormlionEntity animatable) {
		return ANIMATION;
	}
}
