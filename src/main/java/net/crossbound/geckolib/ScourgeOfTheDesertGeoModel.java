package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.item.ScourgeOfTheDesertItem;

import software.bernie.geckolib.model.GeoModel;

/** 沙漠之灾的手持模型（背包/地面/展示框用物品模型 JSON 里的 perspectives，不走这里）。 */
public class ScourgeOfTheDesertGeoModel extends GeoModel<ScourgeOfTheDesertItem> {

	public static final ResourceLocation MODEL =
			new ResourceLocation("crossbound", "geo/item/scourge_of_the_desert.geo.json");
	public static final ResourceLocation TEXTURE =
			new ResourceLocation("crossbound", "textures/item/scourge_of_the_desert_model.png");
	public static final ResourceLocation ANIMATION =
			new ResourceLocation("crossbound", "animations/item/scourge_of_the_desert.animation.json");

	@Override
	public ResourceLocation getModelResource(ScourgeOfTheDesertItem animatable) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(ScourgeOfTheDesertItem animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(ScourgeOfTheDesertItem animatable) {
		return ANIMATION;
	}
}
