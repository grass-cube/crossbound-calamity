package net.crossbound.entity.goal;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.crossbound.entity.BabyStormlionMinion;
import org.confluence.mod.common.summoner.attachmentEntity.AttachmentEntityGoal;

/**
 * 幼年风暴蚁狮：待机跟班。
 * 照汇流 {@code DesertTigerIdleGoal} 的写法 —— 没有目标时，在主人背后按召唤序号错开站位；
 * 走不到位置就 {@code moveTo}，到了就朝主人看。
 */
public class BabyStormlionIdleGoal extends AttachmentEntityGoal<BabyStormlionMinion> {
	private static final float SPEED = 0.38F;

	public BabyStormlionIdleGoal(BabyStormlionMinion minion) {
		super(minion);
	}

	@Override
	public boolean canUse() {
		return this.minion.getTarget() == null && this.minion.getOwner() != null;
	}

	@Override
	public boolean canContinueToUse() {
		return canUse();
	}

	@Override
	public void tick() {
		Player owner = this.minion.getOwner();
		if (owner == null) {
			return;
		}
		Vec3 forward = Vec3.directionFromRotation(0.0F, owner.getYRot());
		double spacing = 1.7D + 0.7D * this.minion.getOrder();
		double side = (this.minion.getOrder() % 2 == 0 ? 0.8D : -0.8D);
		Vec3 right = new Vec3(-forward.z, 0.0D, forward.x);
		Vec3 home = owner.position().subtract(forward.scale(spacing)).add(right.scale(side));
		if (this.minion.getPos().distanceToSqr(home) > 0.8D) {
			this.minion.moveTo(home, SPEED);
		} else {
			this.minion.lookAtPos(owner.getEyePosition());
		}
	}
}
