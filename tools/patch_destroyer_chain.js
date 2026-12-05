const fs = require('fs');

function patch(file, pairs) {
  let s = fs.readFileSync(file, 'utf8');
  for (const [a, b] of pairs) {
    if (!s.includes(a)) { console.error('MISS in ' + file + ':\n' + a); process.exit(1); }
    if (s.includes(b)) { console.log('SKIP (already patched): ' + file); continue; }
    s = s.replace(a, b);
  }
  fs.writeFileSync(file, s);
  console.log('patched ' + file);
}

/* ---------------- 1) WormTrail: 对齐毁灭者常数 ---------------- */
patch('src/main/java/net/build/crossbound/util/WormTrail.java', [
  [
`    private static final double EPS = 1.0E-6;
    private static final int SMOOTHING_PASSES = 2;`,
`    private static final double EPS = 1.0E-6;
    /** 毁灭者 DestroyerBody: 头部移动 >= 0.15 格（distanceToSqr 0.0225）才压点，站着不动不堆点 */
    private static final double MIN_POINT_DISTANCE_SQR = 0.0225;
    /** 队列硬上限（DestroyerBody.MAX_TRAIL_SAMPLES = 2048） */
    private static final int MAX_TRAIL_SAMPLES = 2048;
    private static final int SMOOTHING_PASSES = 2;`
  ],
  [
`                } else if (sq > EPS) {
                    this.points.addFirst(head);
                }`,
`                } else if (sq >= MIN_POINT_DISTANCE_SQR) {
                    this.points.addFirst(head);
                }`
  ],
  [
`        this.trim(step * (count + 3));`,
`        while (this.points.size() > MAX_TRAIL_SAMPLES) this.points.removeLast();
        this.trim(step * (count + 3));`
  ],
]);

/* ---------------- 2) 头部：逐节的 埋/露、上升、滚筒 状态 ---------------- */
patch('src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java', [
  // 字段
  [
`	public final List<DesertScourgeBodyEntity> bodySegments = new java.util.concurrent.CopyOnWriteArrayList<>();`,
`	public final List<DesertScourgeBodyEntity> bodySegments = new java.util.concurrent.CopyOnWriteArrayList<>();
	/** 逐节状态，照抄毁灭者 DestroyerBody：exposed = 该节这一段是否露在地表（不在方块里） */
	private boolean[] segExposed = new boolean[0];
	/** ascending = 该节刚从土里钻出来、还没开始往下沉（决定要不要翻滚回正 + 冒沙） */
	private boolean[] segAscending = new boolean[0];
	/** 每节的滚筒角（度），沿链条轴向的自身旋转 */
	private float[] segRoll = new float[0];`
  ],
  // 生成后重置状态
  [
`		this.wormTrail.invalidate();
	}`,
`		this.resetSegmentStates(total);
		this.wormTrail.invalidate();
	}

	/** 节数变化时重置逐节状态（照抄 DestroyerBody.exposed/ascending 的初值语义：全部当作还埋在土里） */
	private void resetSegmentStates(int count) {
		this.segExposed = new boolean[count];
		this.segAscending = new boolean[count];
		this.segRoll = new float[count];
	}`
  ],
  // 采样循环里逐节算状态
  [
`			net.build.crossbound.util.WormTrail.Sample sample = samples.get(i);
			seg.moveToChain(sample.position(), sample.tangent());`,
`			net.build.crossbound.util.WormTrail.Sample sample = samples.get(i);
			if (i >= this.segExposed.length) this.resetSegmentStates(this.bodySegments.size());

			// —— 以下逐句对照 DestroyerBody.update() ——
			// 1) 这一段是否露在外面（isSolid(Vec3) 的反面）
			boolean exposed = !this.isSolidAt(sample.position());
			// 2) 从"埋着"变"露天" -> 标记为正在上升
			if (!this.segExposed[i] && exposed) this.segAscending[i] = true;
			// 3) 已经上升过、又开始下沉（采样点 y 不高于节身 y）-> 结束上升状态
			if (exposed && this.segAscending[i] && sample.position().y <= seg.getY()) this.segAscending[i] = false;

			// 4) 滚筒：露在外面且不在上升 -> 自己慢慢回正；否则跟随前一节（两节差角上限 20°）
			float roll;
			if (exposed && !this.segAscending[i]) {
				roll = wrapRoll(this.segRoll[i] + wrapDegrees(-this.segRoll[i]) * 0.18F);
			} else {
				roll = followRoll(i == 0 ? 0.0F : this.segRoll[i - 1], this.segRoll[i]);
			}
			this.segRoll[i] = roll;
			this.segExposed[i] = exposed;

			seg.moveToChain(sample.position(), sample.tangent(), roll, exposed);

			// 5) 破土音：服务端 + 这一节刚露头（上一帧还埋着）
			if (!this.level().isClientSide() && exposed && this.stateTimer % 1 == 0
					&& !this.segAscending[i] && this.level().getGameTime() % 7 == 0) {
				this.level().playSound(null, seg.getX(), seg.getY(), seg.getZ(),
						net.minecraft.sounds.SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 0.8F);
			}`
  ],
]);

/* ---------------- 3) 体节：接收 roll / exposed ---------------- */
patch('src/main/java/net/build/crossbound/entity/DesertScourgeBodyEntity.java', [
  [
`	private static final EntityDataAccessor<Float> DATA_PITCH = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.FLOAT);`,
`	private static final EntityDataAccessor<Float> DATA_PITCH = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.FLOAT);
	/** 滚筒角（度）：照抄毁灭者的逐节 roll，绕链条轴向自转 */
	private static final EntityDataAccessor<Float> DATA_ROLL = SynchedEntityData.defineId(DesertScourgeBodyEntity.class, EntityDataSerializers.FLOAT);`
  ],
  [
`		this.entityData.define(DATA_PITCH, 0.0F);`,
`		this.entityData.define(DATA_PITCH, 0.0F);
		this.entityData.define(DATA_ROLL, 0.0F);`
  ],
  [
`	public void moveToChain(Vec3 pos, Vec3 tangent) {
		this.setPos(pos.x, pos.y, pos.z);
		this.orientAlong(tangent);
	}`,
`	public void moveToChain(Vec3 pos, Vec3 tangent) {
		this.moveToChain(pos, tangent, this.getRoll(), this.exposed);
	}

	/** 由头部每 tick 调用（毁灭者版）：位置 + 切线朝向 + 滚筒角 + 是否露在地表 */
	public void moveToChain(Vec3 pos, Vec3 tangent, float roll, boolean exposed) {
		this.setPos(pos.x, pos.y, pos.z);
		this.orientAlong(tangent);
		this.setRoll(roll);
		// 埋在地下的那几节直接不画（毁灭者靠 shell/vent 表现，我们用隐身最省事且没有穿模）
		this.exposed = exposed;
	}`
  ],
  // roll 访问器 + exposed 字段
  [
`	/** 链式切线给出的俯仰角（度），客户端渲染器用它绕模型中心转整节 */`,
`	/** 该节当前是否露在地表；false = 埋在方块里，渲染器与 tick 都不画/不撞人 */
	public boolean exposed = true;
	/** 滚筒角（度），服务端写同步、客户端读 */
	private float roll = 0.0F;
	/** 上一 tick 的滚筒角，渲染按 partialTick 插值 */
	public float rollO = 0.0F;

	public float getRoll() {
		return this.entityData.get(DATA_ROLL);
	}

	public void setRoll(float value) {
		this.roll = value;
		if (!this.level().isClientSide()) this.entityData.set(DATA_ROLL, value);
	}

	/** 链式切线给出的俯仰角（度），客户端渲染器用它绕模型中心转整节 */`
  ],
  // tick：客户端插值 + 隐身合成
  [
`		this.chainPitchO = this.chainPitch;
		if (this.level().isClientSide()) {
			this.chainPitch = this.entityData.get(DATA_PITCH);
		}`,
`		this.chainPitchO = this.chainPitch;
		this.rollO = this.roll;
		if (this.level().isClientSide()) {
			this.chainPitch = this.entityData.get(DATA_PITCH);
			this.roll = this.entityData.get(DATA_ROLL);
		}`
  ],
  [
`		boolean hide = this.head.isInvisible();
		if (this.isInvisible() != hide) this.setInvisible(hide);`,
`		// 毁灭者语义：头部隐形（钻地）或这一节埋在地下 -> 都不画
		boolean hide = this.head.isInvisible() || !this.exposed;
		if (this.isInvisible() != hide) this.setInvisible(hide);`
  ],
]);

/* ---------------- 4) 渲染器：绕链条轴向加滚筒 ---------------- */
patch('src/main/java/net/build/crossbound/client/renderer/DesertScourgeBodyRenderer.java', [
  [
`		if (pitch != 0.0F) {
			float pivot = ScourgeRenderConfig.pivotBody;
			poseStack.translate(0.0D, pivot, 0.0D);
			poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
			poseStack.translate(0.0D, -pivot - 0.01D, 0.0D);
		}`,
`		if (pitch != 0.0F) {
			float pivot = ScourgeRenderConfig.pivotBody;
			poseStack.translate(0.0D, pivot, 0.0D);
			poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
			poseStack.translate(0.0D, -pivot - 0.01D, 0.0D);
		}

		// 滚筒（毁灭者逐节 roll）：绕视线轴自转，露在地表时缓慢回正、钻地时跟随前一节
		float roll = Mth.lerp(partialTick, entity.rollO, entity.getRoll());
		if (roll != 0.0F) {
			poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
		}`
  ],
]);

console.log('all done');
