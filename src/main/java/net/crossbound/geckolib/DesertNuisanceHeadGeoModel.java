package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.DesertScourgeEntity;

import software.bernie.geckolib.model.GeoModel;

/** 沙漠祸害头部模型（固定用 desert_nuisance 那套，不看实体标记） */
public class DesertNuisanceHeadGeoModel extends GeoModel<DesertScourgeEntity> {
	private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/desert_nuisance_head.geo.json");
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");

	@Override
	public ResourceLocation getModelResource(DesertScourgeEntity animatable) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(DesertScourgeEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(DesertScourgeEntity animatable) {
		return ANIMATION;
	}
}
