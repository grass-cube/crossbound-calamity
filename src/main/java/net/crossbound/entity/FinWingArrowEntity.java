package net.crossbound.entity;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.confluence.lib.util.LibMathUtils;
import org.confluence.mod.api.ITrackType;
import org.confluence.mod.common.entity.projectile.arrow.BaseArrowEntity;
import org.confluence.mod.util.track.variant.BasisTrack;


/**
 * 巴林内德弓射出的「鳍翼箭」。
 *
 * <p>继承汇流的 {@link BaseArrowEntity}（和 {@code BeeArrowEntity} 同一条继承链），
 * 转向直接复用汇流的追踪体系 {@link ITrackType#calDeltaMovement(Vec3, Vec3, double)} +
 * {@link BasisTrack}（30° 内转向、power 0.2），只是把「追踪实体」换成「追踪一个固定落点」。
 * 我们自己的部分只有三件事：固定高速、无重力、命中即消失（不穿透、不留箭）。
 */
public class FinWingArrowEntity extends BaseArrowEntity {
	/** 每 tick 位移（格/tick），3.2 ≈ 64 格/秒 */
	private static final double SPEED = 3.2D;
	/** 汇聚持续的 tick 数，过了就按最后的直线飞出去，不会绕着落点打转 */
	private static final int CONVERGE_TICKS = 20;
	/** 照抄 BeeArrowEntity 的追踪参数：30° 内开始修正，每 tick 修正 20% */
	private static final ITrackType TRACK = new BasisTrack(30.0D, 0.2D);

	@Nullable
	private Vec3 convergePoint;
	private int convergeLeft;

	public FinWingArrowEntity(EntityType<? extends AbstractArrow> type, Level level) {
		super(type, level);
		this.pickup = AbstractArrow.Pickup.DISALLOWED;
	}

	public FinWingArrowEntity(EntityType<? extends AbstractArrow> type, LivingEntity shooter, ItemStack bowStack,
			ItemStack ammoStack) {
		super(type, shooter, bowStack, ammoStack);
		this.pickup = AbstractArrow.Pickup.DISALLOWED;
	}

	/** 不受重力影响 */
	@Override
	public double getDefaultGravity() {
		return 0.0D;
	}

	/** 不穿透 */
	@Override
	public boolean canPenetrate() {
		return false;
	}

	/**
	 * 存活上限，照 {@code BeeArrowEntity} 的 50 tick（2.5 秒）。
	 * 父类默认 1200 tick，对一支 3.2 格/tick 无重力、射空不落地的箭来说是 3840 格，太久了。
	 */
	@Override
	protected int getAutoDiscardTick() {
		return 50;
	}


	public void setConvergePoint(@Nullable Vec3 point) {
		this.convergePoint = point;
		this.convergeLeft = point == null ? 0 : CONVERGE_TICKS;
	}

	@Nullable
	public Vec3 getConvergePoint() {
		return this.convergePoint;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() || this.convergePoint == null || this.convergeLeft <= 0) {
			return;
		}
		this.convergeLeft--;
		Vec3 toAim = this.convergePoint.subtract(this.position());
		if (toAim.lengthSqr() < 1.0E-4D) {
			return;
		}
		Vec3 motion = this.getDeltaMovement();
		double angle = LibMathUtils.angleBetween(motion, toAim);
		Vec3 steered = TRACK.calDeltaMovement(motion, toAim, angle);
		if (steered.lengthSqr() < 1.0E-6D) {
			steered = toAim;
		}
		// 速度恒定：转向只借汇流的数学，长度由我们自己定（两只高速箭）
		this.setDeltaMovement(steered.normalize().scale(SPEED));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("ConvergeLeft", this.convergeLeft);
		if (this.convergePoint != null) {
			tag.putDouble("ConvergeX", this.convergePoint.x);
			tag.putDouble("ConvergeY", this.convergePoint.y);
			tag.putDouble("ConvergeZ", this.convergePoint.z);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.convergeLeft = tag.getInt("ConvergeLeft");
		if (tag.contains("ConvergeX")) {
			this.convergePoint = new Vec3(tag.getDouble("ConvergeX"), tag.getDouble("ConvergeY"),
					tag.getDouble("ConvergeZ"));
		}
	}
}
