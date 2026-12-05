// 修正：荒漠灾虫保持原模型；沙漠祸害改用 desert_nuisance_* 六件套（按标记切换）
const fs = require('fs');

function patch(file, pairs) {
  let s = fs.readFileSync(file, 'utf8');
  for (const [from, to, tag] of pairs) {
    if (!s.includes(from)) { console.log('MISS  ' + tag); continue; }
    s = s.split(from).join(to);
    console.log('OK    ' + tag);
  }
  fs.writeFileSync(file, s);
}

// ---------- 头部 GeoModel：两套并存 ----------
patch('src/main/java/net/build/crossbound/geckolib/DesertScourgeHeadGeoModel.java', [
  [`	public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/desert_nuisance_head.geo.json");
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");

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
	}`,
   `	/** 荒漠灾虫本体 */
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
	}`,
   '头部两套并存'],
  [` * 骨架：head（68 块）→ Mandible_l / Mandible_r（各 8 块），共 84 块，来自 desert_nuisance_all.bbmodel。`,
   ` * 本体骨架：1head（87 块）→ Mandible_l / Mandible_r（各 8 块）/ mouth_tooth（4 块）。
 * 沙漠祸害骨架：head（68 块）→ Mandible_l / Mandible_r（各 8 块），共 84 块。`,
   '头部注释']
]);

// ---------- 体节 GeoModel：两套并存 ----------
patch('src/main/java/net/build/crossbound/geckolib/DesertScourgeBodyGeoModel.java', [
  [`	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");

	private static final ResourceLocation BODY1 = geo("desert_nuisance_body1");
	private static final ResourceLocation BODY2 = geo("desert_nuisance_body2");
	private static final ResourceLocation BODY3 = geo("desert_nuisance_body3");
	private static final ResourceLocation TAIL = geo("desert_nuisance_tail");
	private static final ResourceLocation TAIL_END = geo("desert_nuisance_tail_end");`,
   `	/** 荒漠灾虫本体 */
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
	private static final ResourceLocation N_TAIL_END = geo("desert_nuisance_tail_end");`,
   '体节两套并存'],
  [`		if (index <= 0) return BODY1;
		if (index == 1) return BODY2;
		if (index >= total - 1) return TAIL_END;
		if (index == total - 2) return TAIL;
		return BODY3;`,
   `		if (animatable.isNuisanceSegment()) {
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
		return BODY3;`,
   '体节映射分支'],
  [`	@Override
	public ResourceLocation getTextureResource(DesertScourgeBodyEntity animatable) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(DesertScourgeBodyEntity animatable) {
		return ANIMATION;
	}`,
   `	@Override
	public ResourceLocation getTextureResource(DesertScourgeBodyEntity animatable) {
		return animatable.isNuisanceSegment() ? NUISANCE_TEXTURE : TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(DesertScourgeBodyEntity animatable) {
		return animatable.isNuisanceSegment() ? NUISANCE_ANIMATION : ANIMATION;
	}`,
   '体节贴图/动画分支'],
  [` *   倒数第 2 节    → tail
 *   最后一节        → tail_end`,
   ` *   本体：倒数第 2 节 → body4，最后一节 → tail
 *   祸害：倒数第 2 节 → tail，最后一节 → tail_end`,
   '体节注释']
]);
