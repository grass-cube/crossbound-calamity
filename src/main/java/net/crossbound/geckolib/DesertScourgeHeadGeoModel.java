package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.DesertScourgeEntity;

import software.bernie.geckolib.model.GeoModel;

/**
 * 荒漠灾虫头部的 GeckoLib 模型（用户自制 bbmodel 转出来的 geo）。
 *
 * 本体骨架：1head（87 块）→ Mandible_l / Mandible_r（各 8 块）/ mouth_tooth（4 块）。
 * 沙漠祸害骨架：head（68 块）→ Mandible_l / Mandible_r（各 8 块），共 84 块。
 * 想换贴图只需要改 TEXTURE 一行。
 */
public class DesertScourgeHeadGeoModel extends GeoModel<DesertScourgeEntity> {
	/** 荒漠灾虫本体 */
	public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/desert_scourge_head.geo.json");
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entities/unified_carapace.png");
	public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_scourge.animation.json");

	/** 沙漠祸害（分裂出来的小虫），来自 desert_nuisance_all.bbmodel */
	public static final ResourceLocation NUISANCE_MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/desert_nuisance_head.geo.json");
	public static final ResourceLocation NUISANCE_TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	public static final ResourceLocation NUISANCE_ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");

	@Override
	public ResourceLocation getModelResource(DesertScourgeEntity animatable) {
		return animatable.isNuisance() ? NUISANCE_MODEL : MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(DesertScourgeEntity animatable) {
		return animatable.isNuisance() ? NUISANCE_TEXTURE : TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(DesertScourgeEntity animatable) {
		return animatable.isNuisance() ? NUISANCE_ANIMATION : ANIMATION;
	}
}
