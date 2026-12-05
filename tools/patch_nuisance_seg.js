// 体节祸害标记的注册与使用 + 体节渲染缩放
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

patch('src/main/java/net/build/crossbound/entity/DesertScourgeBodyEntity.java', [
  [`		this.entityData.define(DATA_ROLL, 0.0F);`,
   `		this.entityData.define(DATA_ROLL, 0.0F);
		this.entityData.define(DATA_NUISANCE, false);`,
   '注册 DATA_NUISANCE']
]);

patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [
  [`			seg.nuisanceSegment = this.nuisance;`,
   `			seg.setNuisanceSegment(this.nuisance);`,
   '体节用 setter 同步']
]);

patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeBodyRenderer.java', [
  [`		super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);`,
   `		super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);

		// 沙漠祸害的体节只有本体六成大
		if (entity.isNuisanceSegment()) poseStack.scale(0.62F, 0.62F, 0.62F);`,
   '体节祸害缩放']
]);
