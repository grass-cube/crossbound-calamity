package net.crossbound.entity.goal;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import net.crossbound.entity.BrittleStarMinion;
import org.confluence.lib.util.LibEntityUtils;
import org.confluence.mod.common.summoner.attachmentEntity.AttachmentEntityGoal;

/**
 * 海蛇尾攻击：位移逻辑照抄汇流 {@code ImpAttackGoal}（召唤的小鬼），把「吐火球」换成「冲撞」。
 *
 * <p>原版小鬼：追到目标身边 4 格处 → 每 20+rand(0..6) tick 搓一发 ImpFireball。
 * 这里换成：同样追到 4 格处 → 冷却到了就朝瞄准点给一记速度爆发（1.6/tick）→ 冲撞期间
 * 用包围盒中心距离判定命中，命中后把目标沿自身速度方向推开，并累计碎裂次数。
 *
 * <p>命中免疫 10 tick（{@code attack(entity, damage, 10)}），所以一次冲撞不会连续打两下。
 */
public class BrittleStarAttackGoal extends AttachmentEntityGoal<BrittleStarMinion> {
	private static final double HIT_RANGE_SQR = 1.7D;

	private int cooldown;
	private Vec3 offset = Vec3.ZERO;

	public BrittleStarAttackGoal(BrittleStarMinion minion) {
		super(minion);
	}

	@Override
	public boolean canUse() {
		return this.minion.getTarget() != null && !this.minion.isRegenerating();
	}

	@Override
	public void start() {
		LivingEntity target = this.minion.getTarget();
		if (target == null) {
			return;
		}
		Vec3 aim = LibEntityUtils.aimPoint(target, this.minion.getPos());
		Vec3 from = this.minion.getPos().add(BrittleStarIdleGoal.randomHorizontal(this.minion.getRandom(), 1.0F));
		Vec3 delta = from.subtract(aim);
		this.offset = delta.lengthSqr() < 1.0E-6D ? Vec3.ZERO : delta.normalize().scale(4.0D);
	}

	@Override
	public void tick() {
		LivingEntity target = this.minion.getTarget();
		if (target == null) {
			return;
		}
		Vec3 aim = LibEntityUtils.aimPoint(target, this.minion.getPos());
		this.minion.lookAtPos(aim);

		// 冲撞中：只做命中判定
		if (this.minion.isDashing()) {
			if (this.minion.getPos().distanceToSqr(target.getBoundingBox().getCenter()) < HIT_RANGE_SQR) {
				if (this.minion.attack(target, this.minion.getDamage(), 10)) {
					Vec3 velocity = this.minion.getVelocity();
					target.push(velocity.x * 0.5D, 0.2D, velocity.z * 0.5D);
					if (this.minion.onHitTarget()) {
						// 碎裂：停止出击，回到待机位置，冷却拉长到再生结束
						this.cooldown = BrittleStarMinion.REGEN_TICKS;
						this.start();
					}
				}
			}
			return;
		}

		// 悬停在目标 4 格外（照抄 ImpAttackGoal 的贴脸逻辑）
		Vec3 delta = aim.add(this.offset).subtract(this.minion.getPos());
		if (delta.lengthSqr() > 0.25D) {
			this.minion.addVelocity(delta.normalize().scale(0.16D));
		} else if (this.minion.getVelocity().length() < 0.01D) {
			this.start();
		}

		if (--this.cooldown <= 0) {
			this.cooldown = 20 + this.minion.getRandom().nextInt(7);
			Vec3 dir = aim.subtract(this.minion.getPos());
			this.minion.setVelocity((dir.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 0.1D) : dir.normalize()).scale(1.6D));
			this.minion.attackTime = this.minion.getTickCount();
			this.minion.getLevel().playSound(null, this.minion.getPos().x, this.minion.getPos().y, this.minion.getPos().z,
					SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 0.7F, 1.4F);
		}
	}
}
