const fs = require('fs');
const f = 'src/main/java/net/build/crossbound/entity/DesertScourgeEntity.java';
let s = fs.readFileSync(f, 'utf8');

// 1) 修正破土音条件：只有「上一帧还埋着、这一帧露头」才响一次
const badSound = `			// 5) 破土音：服务端 + 这一节刚露头（上一帧还埋着）
			if (!this.level().isClientSide() && exposed && this.stateTimer % 1 == 0
					&& !this.segAscending[i] && this.level().getGameTime() % 7 == 0) {
				this.level().playSound(null, seg.getX(), seg.getY(), seg.getZ(),
						net.minecraft.sounds.SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 0.8F);
			}`;
const goodSound = `			// 5) 破土音：服务端 + 这一节刚露头（上一帧还埋着）。毁灭者用的是 playVentOpeningSound，同理。
			if (!this.level().isClientSide() && exposed && !wasExposed) {
				this.level().playSound(null, sample.position().x, sample.position().y, sample.position().z,
						net.minecraft.sounds.SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 0.55F, 0.85F);
			}`;
if (!s.includes(badSound)) { console.error('MISS sound block'); process.exit(1); }
s = s.replace(badSound, goodSound);

// 2) 记录上一帧的 exposed
const badRead = `			boolean exposed = !this.isSolidAt(sample.position());`;
const goodRead = `			boolean wasExposed = this.segExposed[i];
			boolean exposed = !this.isSolidAt(sample.position());`;
if (!s.includes(badRead)) { console.error('MISS exposed read'); process.exit(1); }
s = s.replace(badRead, goodRead);

// 3) 补三个工具方法（毁灭者 DestroyerBody 的同名静态方法）
const anchor = `	private void resetSegmentStates(int count) {`;
const helpers = `	/** 采样点是否落在实心方块里（对应 DestroyerBody 里的 head.isSolid(Vec3)） */
	private boolean isSolidAt(net.minecraft.world.phys.Vec3 p) {
		net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(p);
		net.minecraft.world.level.block.state.BlockState state = this.level().getBlockState(pos);
		if (state.isAir()) return false;
		return !state.getCollisionShape(this.level(), pos).isEmpty();
	}

	/** Mth.wrapDegrees，毁灭者 wrapRoll 就是它 */
	private static float wrapRoll(float angle) {
		return net.minecraft.util.Mth.wrapDegrees(angle);
	}

	/** 照抄 DestroyerBody.followRoll：差角 >=20° 直接跳到 19.99°，否则每 tick 靠拢 18% */
	private static float followRoll(float previous, float current) {
		float gap = net.minecraft.util.Mth.wrapDegrees(previous - current);
		float step = Math.abs(gap) >= 20.0F ? gap - Math.copySign(19.99F, gap) : gap * 0.18F;
		return net.minecraft.util.Mth.wrapDegrees(current + step);
	}

	private void resetSegmentStates(int count) {`;
if (!s.includes(anchor)) { console.error('MISS anchor'); process.exit(1); }
s = s.replace(anchor, helpers);

fs.writeFileSync(f, s);
console.log('fixed');
