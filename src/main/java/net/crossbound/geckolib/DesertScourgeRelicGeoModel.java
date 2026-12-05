package net.crossbound.geckolib;

import net.minecraft.resources.ResourceLocation;

import net.crossbound.block.entity.DesertScourgeRelicBlockEntity;

import software.bernie.geckolib.model.GeoModel;

/**
 * 荒漠灾虫圣物的 GeckoLib 模型。
 *
 * 注意：这个文件故意放在 net.crossbound.geckolib 包里，而不是 client/model 包里。
 * 构建脚本每次生成代码都会重建 client/model 目录（那里放的是自动生成的实体模型），
 * 手写文件放在那儿会被删掉，直接编译报 cannot find symbol。
 *
 * 要换贴图 / 换模型 / 换动画，只改下面三个 ResourceLocation 就行。
 */
public class DesertScourgeRelicGeoModel extends GeoModel<DesertScourgeRelicBlockEntity> {
	public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/block/desert_scourge_relic.geo.json");
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/block/desert_scourge_relic.png");
	public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/block/desert_scourge_relic.animation.json");

	@Override
	public ResourceLocation getModelResource(DesertScourgeRelicBlockEntity animatable) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(DesertScourgeRelicBlockEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(DesertScourgeRelicBlockEntity animatable) {
		return ANIMATION;
	}
}
