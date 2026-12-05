package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.entity.SaharaBoltEntity;

import software.bernie.geckolib.model.GeoModel;

/**
 * 飞刀（bolt）的模型：由 {@code SaharaSlicersBolt.bbmodel} 经 {@code tools/bbmodel2geo.js} 转换而来。
 *
 * <p>4 根骨（{@code bolt → grip / socket / blade}）、22 个方块，包围盒 11.2 × 36.55 × 4.6 单位，
 * 长轴是 +Y（36.55 单位 = 2.28 格），所以渲染器把 +Y 旋到飞行方向。</p>
 */
public class SaharaBoltGeoModel extends GeoModel<SaharaBoltEntity> {

	public static final ResourceLocation MODEL =
			new ResourceLocation("crossbound", "geo/entity/sahara_bolt.geo.json");
	public static final ResourceLocation TEXTURE =
			new ResourceLocation("crossbound", "textures/entity/projectile/sahara_bolt.png");
	public static final ResourceLocation ANIMATION =
			new ResourceLocation("crossbound", "animations/entity/sahara_bolt.animation.json");

	@Override
	public ResourceLocation getModelResource(SaharaBoltEntity animatable) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(SaharaBoltEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(SaharaBoltEntity animatable) {
		return ANIMATION;
	}
}
