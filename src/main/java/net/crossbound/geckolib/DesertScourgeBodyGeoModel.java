package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.DesertScourgeBodyEntity;

import software.bernie.geckolib.model.GeoModel;

/**
 * 荒漠灾虫体节的 GeckoLib 模型。
 *
 * 一条虫子的体节按位置换模型（用户建模时分的五段）：
 *   第 0 节        → body1
 *   第 1 节        → body2
 *   本体：倒数第 2 节 → body4，最后一节 → tail
 *   祸害：倒数第 2 节 → tail，最后一节 → tail_end
 *   中间所有节      → body3（可重复，长度随难度变）
 *
 * {@link GeoModel#getModelResource} 是逐 animatable 取的，
 * 所以这里可以直接按体节序号返回不同的 geo，GeckoLib 内部按 ResourceLocation 缓存烘焙结果。
 */
public class DesertScourgeBodyGeoModel extends GeoModel<DesertScourgeBodyEntity> {
	/** 荒漠灾虫本体 */
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entities/unified_carapace.png");
	private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_scourge.animation.json");

	private static final ResourceLocation BODY1 = geo("desert_scourge_body1");
	private static final ResourceLocation BODY2 = geo("desert_scourge_body2");
	private static final ResourceLocation BODY3 = geo("desert_scourge_body3");
	private static final ResourceLocation BODY4 = geo("desert_scourge_body4");
	private static final ResourceLocation TAIL = geo("desert_scourge_tail");

	/** 沙漠祸害 */
	private static final ResourceLocation NUISANCE_TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	private static final ResourceLocation NUISANCE_ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");

	private static final ResourceLocation N_BODY1 = geo("desert_nuisance_body1");
	private static final ResourceLocation N_BODY2 = geo("desert_nuisance_body2");
	private static final ResourceLocation N_BODY3 = geo("desert_nuisance_body3");
	private static final ResourceLocation N_TAIL = geo("desert_nuisance_tail");
	private static final ResourceLocation N_TAIL_END = geo("desert_nuisance_tail_end");

	private static ResourceLocation geo(String name) {
		return ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/" + name + ".geo.json");
	}

	@Override
	public ResourceLocation getModelResource(DesertScourgeBodyEntity animatable) {
		int index = animatable.getSegmentIndex();
		int total = Math.max(1, animatable.getSegmentTotal());
		if (animatable.isNuisanceSegment()) {
			if (index <= 0) return N_BODY1;
			if (index == 1) return N_BODY2;
			if (index >= total - 1) return N_TAIL_END;
			if (index == total - 2) return N_TAIL;
			return N_BODY3;
		}
		if (index <= 0) return BODY1;
		if (index == 1) return BODY2;
		if (index >= total - 1) return TAIL;
		if (index == total - 2) return BODY4;
		return BODY3;
	}

	@Override
	public ResourceLocation getTextureResource(DesertScourgeBodyEntity animatable) {
		return animatable.isNuisanceSegment() ? NUISANCE_TEXTURE : TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(DesertScourgeBodyEntity animatable) {
		return animatable.isNuisanceSegment() ? NUISANCE_ANIMATION : ANIMATION;
	}
}
