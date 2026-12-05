package net.crossbound.entity.goal;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.crossbound.entity.BrittleStarMinion;
import org.confluence.mod.common.summoner.attachmentEntity.AttachmentEntityGoal;

/**
 * 海蛇尾待机：照抄汇流 {@code ImpIdleGoal}（召唤的小鬼）。
 *
 * <p>行为：悬停在主人头顶上方 1 格、水平方向随机偏一段，然后按「距离越远加速度越大」的方式追过去
 * （{@code 0.02 × min(1 + 距离×0.1, 8)}）；贴到 0.5 格内就把速度乘 0.6 刹车并看向主人眼睛。
 * 每次进入这个 goal 会重新摇一次落点（{@code start()} 里算 offset），所以浮空时会有轻微游动感。
 */
public class BrittleStarIdleGoal extends AttachmentEntityGoal<BrittleStarMinion> {
	private Vec3 offset = Vec3.ZERO;

	public BrittleStarIdleGoal(BrittleStarMinion minion) {
		super(minion);
	}

	@Override
	public boolean canUse() {
		// 碎裂再生期间也回到主人身边待着，只是不出击
		return true;
	}

	@Override
	public void start() {
		Player owner = this.minion.getOwner();
		if (owner == null) {
			return;
		}
		Vec3 center = owner.getBoundingBox().getCenter();
		Vec3 home = center.add(0.0D, owner.getBbHeight() + 1.0D, 0.0D)
				.add(randomHorizontal(this.minion.getRandom(), owner.getBbWidth() * 2.0F));
		Vec3 delta = home.subtract(this.minion.getPos());
		this.offset = delta.lengthSqr() < 1.0E-6D
				? Vec3.ZERO
				: delta.normalize().scale(1.25D).add(home).subtract(center);
	}

	@Override
	public void tick() {
		Player owner = this.minion.getOwner();
		if (owner == null) {
			return;
		}
		Vec3 home = owner.getBoundingBox().getCenter().add(this.offset);
		Vec3 delta = home.subtract(this.minion.getPos());
		if (delta.lengthSqr() > 0.25D) {
			this.minion.addVelocity(delta.normalize().scale(0.08D * Math.min(1.0D + delta.length() * 0.1D, 8.0D)));
			this.minion.lookAtPos(home);
		} else {
			this.minion.setVelocity(this.minion.getVelocity().scale(0.6D));
			this.minion.lookAtPos(owner.getEyePosition());
		}
	}

	static Vec3 randomHorizontal(RandomSource random, float radius) {
		double x = random.nextDouble() - 0.5D;
		double z = random.nextDouble() - 0.5D;
		double len = Math.sqrt(x * x + z * z);
		if (len < 1.0E-6D) {
			return Vec3.ZERO;
		}
		double scale = radius / len;
		return new Vec3(x * scale, 0.0D, z * scale);
	}
}
