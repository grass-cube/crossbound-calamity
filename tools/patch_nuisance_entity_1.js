// 沙漠祸害拆成独立实体类型
const fs = require('fs');
const path = require('path');

function patch(file, pairs) {
  let s = fs.readFileSync(file, 'utf8');
  for (const [from, to, tag] of pairs) {
    if (!s.includes(from)) { console.log('MISS  ' + tag); continue; }
    s = s.split(from).join(to);
    console.log('OK    ' + tag);
  }
  fs.writeFileSync(file, s);
}

// ---------- 1. 体节创建抽成工厂方法 ----------
patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [
  [`			DesertScourgeBodyEntity seg = new DesertScourgeBodyEntity(CrossboundModEntities.DESERT_SCOURGE_BODY.get(), this.level());`,
   `			DesertScourgeBodyEntity seg = this.createBodySegment();`,
   '体节走工厂方法'],
  [`	public int segmentCount() {`,
   `	/** 体节实体工厂：沙漠祸害换成自己的实体类型 */
	protected DesertScourgeBodyEntity createBodySegment() {
		return new DesertScourgeBodyEntity(CrossboundModEntities.DESERT_SCOURGE_BODY.get(), this.level());
	}

	public int segmentCount() {`,
   '新增 createBodySegment'],
  // 分裂体改成独立实体
  [`			DesertScourgeEntity baby = new DesertScourgeEntity(CrossboundModEntities.DESERT_SCOURGE.get(), this.level());`,
   `			DesertScourgeEntity baby = new net.build.crossbound.entity.DesertNuisanceEntity(
					net.build.crossbound.init.CrossboundNuisanceEntities.DESERT_NUISANCE.get(), this.level());`,
   '分裂生成独立实体'],
  // 自己初始化状态时不要再调 setNuisance（子类构造里已置位）
  [`			baby.setNuisance(true);
			baby.moveTo(x, target.getY() - 3.0, z, this.random.nextFloat() * 360.0F, 0.0F);`,
   `			baby.moveTo(x, target.getY() - 3.0, z, this.random.nextFloat() * 360.0F, 0.0F);`,
   '去掉多余 setNuisance']
]);

// ---------- 2. 头部渲染器支持外部模型 + 额外抬高 ----------
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeRenderer.java', [
  [`	public DesertScourgeRenderer(EntityRendererProvider.Context context) {
		super(context, new DesertScourgeHeadGeoModel());`,
   `	protected final float headLift;

	public DesertScourgeRenderer(EntityRendererProvider.Context context) {
		this(context, new DesertScourgeHeadGeoModel(), 0.0F);
	}

	/** 供沙漠祸害复用：换模型 + 头部额外抬高（格） */
	public DesertScourgeRenderer(EntityRendererProvider.Context context,
			software.bernie.geckolib.model.GeoModel<DesertScourgeEntity> model, float headLift) {
		super(context, model);
		this.headLift = headLift;`,
   '头部渲染器可换模型'],
  [`		poseStack.translate(0.0D, ScourgeRenderConfig.yOffsetHead, 0.0D);`,
   `		poseStack.translate(0.0D, ScourgeRenderConfig.yOffsetHead + this.headLift, 0.0D);`,
   '头部额外抬高']
]);

// ---------- 3. 体节渲染器支持外部模型 ----------
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeBodyRenderer.java', [
  [`	public DesertScourgeBodyRenderer(EntityRendererProvider.Context context) {
		super(context, new DesertScourgeBodyGeoModel());`,
   `	public DesertScourgeBodyRenderer(EntityRendererProvider.Context context) {
		this(context, new DesertScourgeBodyGeoModel());
	}

	/** 供沙漠祸害复用：换模型 */
	public DesertScourgeBodyRenderer(EntityRendererProvider.Context context,
			software.bernie.geckolib.model.GeoModel<DesertScourgeBodyEntity> model) {
		super(context, model);`,
   '体节渲染器可换模型']
]);
