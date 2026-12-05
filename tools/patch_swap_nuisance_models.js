// 把荒漠灾虫的渲染换成 desert_nuisance_* 六件套，并给沙漠祸害加整体缩放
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

// ---------- 1. 头部 GeoModel ----------
patch('src/main/java/net/build/crossbound/geckolib/DesertScourgeHeadGeoModel.java', [
  [`	public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/desert_scourge_head.geo.json");
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entities/unified_carapace.png");
	public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_scourge.animation.json");`,
   `	public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("crossbound", "geo/entity/desert_nuisance_head.geo.json");
	public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");`,
   '头部改指 desert_nuisance_head'],
  [` * 骨架：1head（87 块）→ Mandible_l / Mandible_r（各 8 块）/ mouth_tooth（4 块）。`,
   ` * 骨架：head（68 块）→ Mandible_l / Mandible_r（各 8 块），共 84 块，来自 desert_nuisance_all.bbmodel。`,
   '头部注释更新']
]);

// ---------- 2. 体节 GeoModel ----------
patch('src/main/java/net/build/crossbound/geckolib/DesertScourgeBodyGeoModel.java', [
  [`	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entities/unified_carapace.png");
	private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_scourge.animation.json");

	private static final ResourceLocation BODY1 = geo("desert_scourge_body1");
	private static final ResourceLocation BODY2 = geo("desert_scourge_body2");
	private static final ResourceLocation BODY3 = geo("desert_scourge_body3");
	private static final ResourceLocation BODY4 = geo("desert_scourge_body4");
	private static final ResourceLocation TAIL = geo("desert_scourge_tail");`,
   `	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("crossbound", "textures/entity/desert_nuisance.png");
	private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("crossbound", "animations/entity/desert_nuisance.animation.json");

	private static final ResourceLocation BODY1 = geo("desert_nuisance_body1");
	private static final ResourceLocation BODY2 = geo("desert_nuisance_body2");
	private static final ResourceLocation BODY3 = geo("desert_nuisance_body3");
	private static final ResourceLocation TAIL = geo("desert_nuisance_tail");
	private static final ResourceLocation TAIL_END = geo("desert_nuisance_tail_end");`,
   '体节改指 desert_nuisance_*'],
  [`		if (index <= 0) return BODY1;
		if (index == 1) return BODY2;
		if (index >= total - 1) return TAIL;
		if (index == total - 2) return BODY4;
		return BODY3;`,
   `		if (index <= 0) return BODY1;
		if (index == 1) return BODY2;
		if (index >= total - 1) return TAIL_END;
		if (index == total - 2) return TAIL;
		return BODY3;`,
   '体节映射 tail_end'],
  [` *   倒数第 2 节    → body4
 *   最后一节        → tail`,
   ` *   倒数第 2 节    → tail
 *   最后一节        → tail_end`,
   '体节注释']
]);

// ---------- 3. 头部渲染：祸害缩小 ----------
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeRenderer.java', [
  [`		poseStack.translate(0.0D, ScourgeRenderConfig.yOffsetHead, 0.0D);`,
   `		// 沙漠祸害只有本体六成大
		if (entity.isNuisance()) poseStack.scale(0.62F, 0.62F, 0.62F);

		poseStack.translate(0.0D, ScourgeRenderConfig.yOffsetHead, 0.0D);`,
   '头部祸害缩放']
]);

// ---------- 4. 体节实体：同步祸害标记 ----------
patch('src/main/java/net/build/crossbound/entity/DesertScourgeBodyEntity.java', [
  [`	public boolean nuisanceSegment = false;`,
   `	public boolean nuisanceSegment = false;
	private static final EntityDataAccessor<Boolean> DATA_NUISANCE = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.BOOLEAN);

	/** 客户端也能读到，供渲染器缩放 */
	public boolean isNuisanceSegment() {
		return this.level().isClientSide() ? this.entityData.get(DATA_NUISANCE) : this.nuisanceSegment;
	}

	public void setNuisanceSegment(boolean value) {
		this.nuisanceSegment = value;
		if (!this.level().isClientSide()) this.entityData.set(DATA_NUISANCE, value);
	}`,
   '体节祸害标记 + 同步']
]);
