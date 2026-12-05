// 沙漠祸害的视觉与碰撞箱：同步一个 nuisance 标记，渲染缩小、碰撞箱缩小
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

const F = 'src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java';

patch(F, [
  [`	private static final net.minecraft.network.syncher.EntityDataAccessor<Float> DATA_HEAD_YAW =`,
   `	/** 沙漠祸害标记：客户端据此缩小模型与阴影（服务端行为不走同步） */
	private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> DATA_NUISANCE =
			net.minecraft.network.syncher.SynchedEntityData.defineId(DesertScourgeEntity.class,
					net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
	private static final net.minecraft.network.syncher.EntityDataAccessor<Float> DATA_HEAD_YAW =`,
   'DATA_NUISANCE 定义'],

  [`		this.entityData.define(DATA_HEAD_PITCH, 0.0F);
		this.entityData.define(DATA_HEAD_YAW, 0.0F);`,
   `		this.entityData.define(DATA_HEAD_PITCH, 0.0F);
		this.entityData.define(DATA_HEAD_YAW, 0.0F);
		this.entityData.define(DATA_NUISANCE, false);`,
   'DATA_NUISANCE 初始化'],

  [`	public void setNuisance(boolean value) {
		this.nuisance = value;`,
   `	public void setNuisance(boolean value) {
		this.nuisance = value;
		if (!this.level().isClientSide()) this.entityData.set(DATA_NUISANCE, value);`,
   'setNuisance 同步'],

  [`	public boolean isNuisance() {
		return this.nuisance;
	}`,
   `	public boolean isNuisance() {
		return this.level().isClientSide() ? this.entityData.get(DATA_NUISANCE) : this.nuisance;
	}

	/** 沙漠祸害只有本体六成大小 */
	@Override
	public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
		if (this.isNuisance()) return net.minecraft.world.entity.EntityDimensions.scalable(1.8F, 1.8F);
		return super.getDimensions(pose);
	}`,
   'isNuisance 同步读取 + 碰撞箱'],

  [`			seg.setSegmentInfo(i, total);`,
   `			seg.setSegmentInfo(i, total);
			seg.nuisanceSegment = this.nuisance;`,
   '体节标记祸害']
]);

// 体节：加 nuisance 标记（只影响渲染缩放）
patch('src/main/java/net/build/crossbound/entity/DesertScourgeBodyEntity.java', [
  [`	public DesertScourgeEntity head;`,
   `	public DesertScourgeEntity head;
	/** 属于沙漠祸害的体节：渲染时整体缩小 */
	public boolean nuisanceSegment = false;`,
   '体节 nuisance 字段']
]);

// 头部渲染：祸害整体缩到 0.62
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeRenderer.java', [
  [`		this.withScale(1.35F);`,
   `		// 本体 1.35 倍；沙漠祸害在 scale() 里再乘 0.62
		this.withScale(1.35F);`,
   '渲染器注释']
]);

// 体节渲染：祸害的体节缩到 0.62
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeBodyRenderer.java', [
  [`		this.withScale(1.35F);`,
   `		// 本体 1.35 倍；沙漠祸害的体节在 scale() 里再乘 0.62
		this.withScale(1.35F);`,
   '体节渲染器注释']
]);
