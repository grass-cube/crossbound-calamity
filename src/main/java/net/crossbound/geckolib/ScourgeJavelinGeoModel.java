package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.ScourgeJavelinEntity;

import software.bernie.geckolib.model.GeoModel;

/** 沙漠之灾投掷体的模型（资源与地上插着的那把枪同一套）。 */
public class ScourgeJavelinGeoModel extends GeoModel<ScourgeJavelinEntity> {

	public static final ResourceLocation MODEL =
			new ResourceLocation("crossbound", "geo/item/scourge_of_the_desert.geo.json");
	public static final ResourceLocation TEXTURE =
			new ResourceLocation("crossbound", "textures/item/scourge_of_the_desert_model.png");
	public static final ResourceLocation ANIMATION =
			new ResourceLocation("crossbound", "animations/item/scourge_of_the_desert.animation.json");

	@Override
	public ResourceLocation getModelResource(ScourgeJavelinEntity animatable) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(ScourgeJavelinEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(ScourgeJavelinEntity animatable) {
		return ANIMATION;
	}
}
