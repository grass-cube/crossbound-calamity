// 沙漠祸害的渲染数学全部照抄荒漠灾虫（去掉额外缩放与额外抬高）+ 中文译名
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

// 1) 头部渲染器：去掉祸害额外缩放
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeRenderer.java', [
  [`		// 沙漠祸害只有本体六成大
		if (entity.isNuisance()) poseStack.scale(0.62F, 0.62F, 0.62F);

		poseStack.translate`,
   `		poseStack.translate`,
   '去掉头部祸害缩放']
]);

// 2) 体节渲染器：去掉祸害额外缩放
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeBodyRenderer.java', [
  [`		// 沙漠祸害的体节只有本体六成大
		if (entity.isNuisanceSegment()) poseStack.scale(0.62F, 0.62F, 0.62F);

`,
   ``,
   '去掉体节祸害缩放']
]);

// 3) 祸害碰撞箱覆盖删掉：类型本身就声明了 1.8，渲染与数学跟本体一致
patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [
  [`	/** 沙漠祸害只有本体六成大小 */
	@Override
	public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
		if (this.isNuisance()) return net.minecraft.world.entity.EntityDimensions.scalable(1.8F, 1.8F);
		return super.getDimensions(pose);
	}

`,
   ``,
   '删掉 getDimensions 覆盖']
]);

// 4) 祸害渲染器不再抬高头部
patch('src/main/java/net/build/crossbound/client/CrossboundNuisanceRenderers.java', [
  [`	/** 祸害的头部比本体再抬高这么多格（用户反馈「头部偏低」） */
	private static final float HEAD_LIFT = 0.6F;

`,
   ``,
   '删掉 HEAD_LIFT 常量'],
  [`				context -> new DesertScourgeRenderer(context, new DesertNuisanceHeadGeoModel(), HEAD_LIFT));`,
   `				context -> new DesertScourgeRenderer(context, new DesertNuisanceHeadGeoModel(), 0.0F));`,
   '渲染器不再抬高']
]);

// 5) lang：中文/英文译名
for (const [file, name, body, egg] of [
  ['src/main/resources/assets/crossbound/lang/zh_cn.json', '沙漠祸害', '沙漠祸害体节', '沙漠祸害刷怪蛋'],
  ['src/main/resources/assets/crossbound/lang/en_us.json', 'Desert Nuisance', 'Desert Nuisance Body', 'Desert Nuisance Spawn Egg']
]) {
  const s = fs.readFileSync(file, 'utf8');
  const j = JSON.parse(s);
  j['entity.crossbound.desert_nuisance'] = name;
  j['entity.crossbound.desert_nuisance_body'] = body;
  j['item.crossbound.desert_nuisance_spawn_egg'] = egg;
  // 保持原有键序：把新键插在 desert_scourge 相关键之后
  fs.writeFileSync(file, JSON.stringify(j, null, 2) + '\n');
  console.log('OK    lang ' + file + ' -> ' + name);
}
