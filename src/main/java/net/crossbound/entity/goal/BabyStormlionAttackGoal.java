package net.crossbound.entity.goal;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import net.crossbound.entity.BabyStormlionMinion;
import net.crossbound.init.CrossboundModMobEffects;
import org.confluence.mod.common.summoner.attachmentEntity.AttachmentEntityGoal;

/**
 * 幼年风暴蚁狮：追击目标。
 * 照汇流 {@code DesertTigerAttackGoal} / {@code SpiderAttackGoal} 的写法 ——
 * 有目标就 {@code moveTo} 目标位置，进入攻击距离就 {@code attack}。
 */
public class BabyStormlionAttackGoal extends AttachmentEntityGoal<BabyStormlionMinion> {
	private static final double REACH_SQR = 2.6D * 2.6D;
	private static final float SPEED = 0.42F;
	private int cooldown;

	public BabyStormlionAttackGoal(BabyStormlionMinion minion) {
		super(minion);
	}

	@Override
	public boolean canUse() {
		LivingEntity target = this.minion.getTarget();
		return target != null && target.isAlive();
	}

	@Override
	public boolean canContinueToUse() {
		return canUse();
	}

	@Override
	public void tick() {
		LivingEntity target = this.minion.getTarget();
		if (target == null || !target.isAlive()) {
			return;
		}
		if (this.cooldown > 0) {
			this.cooldown--;
		}
		Vec3 targetPos = target.position();
		if (this.minion.getPos().distanceToSqr(targetPos) > REACH_SQR) {
			this.minion.moveTo(targetPos, SPEED);
			return;
		}
		this.minion.lookAtPos(targetPos);
		if (this.cooldown <= 0) {
			boolean hit = this.minion.attack(target, this.minion.getDamage(), 10);
			// 灾厄：命中 100% 施加 2 秒静电逸散（火花带电的设定）
			if (hit && !this.minion.getLevel().isClientSide()) {
				target.addEffect(new MobEffectInstance(
						CrossboundModMobEffects.STATIC_DISCHARGE.get(), 40, 0));
			}
			this.cooldown = 12;
		}
	}
}
