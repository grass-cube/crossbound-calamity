package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.DesertScourgeBodyEntity;

import software.bernie.geckolib.model.GeoModel;

/** 沙漠祸害体节模型（固定用 desert_nuisance 那套） */
public class DesertNuisanceBodyGeoModel extends GeoModel<DesertScourgeBodyEntity> {
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");

	private static final ResourceLocation BODY1 = geo("desert_nuisance_body1");
	private static final ResourceLocation BODY2 = geo("desert_nuisance_body2");
	private static final ResourceLocation BODY3 = geo("desert_nuisance_body3");
	private static final ResourceLocation TAIL = geo("desert_nuisance_tail");
	private static final ResourceLocation TAIL_END = geo("desert_nuisance_tail_end");

	private static ResourceLocation geo(String name) {
		return ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/" + name + ".geo.json");
	}

	@Override
	public ResourceLocation getModelResource(DesertScourgeBodyEntity animatable) {
		int index = animatable.getSegmentIndex();
		int total = Math.max(1, animatable.getSegmentTotal());
		if (index <= 0) return BODY1;
		if (index == 1) return BODY2;
		if (index >= total - 1) return TAIL_END;
		if (index == total - 2) return TAIL;
		return BODY3;
	}

	@Override
	public ResourceLocation getTextureResource(DesertScourgeBodyEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(DesertScourgeBodyEntity animatable) {
		return ANIMATION;
	}
}
