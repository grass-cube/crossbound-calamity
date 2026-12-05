package net.crossbound.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 萨哈拉切割者掷出的「飞刀（bolt）」。
 *
 * <p>泰拉里的 bolt 是一次性的投掷物：命中就消失、造成 100% 武器伤害。
 * 这里用 {@link AbstractArrow} 拿到原版的飞行、重力与命中判定，只把「插在地上」的行为去掉。</p>
 */
public class SaharaBoltEntity extends AbstractArrow implements GeoEntity {

	/** GeckoLib 实例缓存（飞刀没有动画，但接口要求）。 */
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	/** 命中即消失，不留地面残骸。 */
	public SaharaBoltEntity(EntityType<? extends SaharaBoltEntity> type, Level level) {
		super(type, level);
		this.pickup = AbstractArrow.Pickup.DISALLOWED;
	}

	public SaharaBoltEntity(Level level, LivingEntity shooter, float damage) {
		super(net.crossbound.init.CrossboundExtraProjectiles.SAHARA_BOLT.get(), shooter, level);
		this.pickup = AbstractArrow.Pickup.DISALLOWED;
		this.setBaseDamage(damage);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() && !this.inGround && this.tickCount % 2 == 0) {
			this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
		}
		if (!this.level().isClientSide() && this.tickCount > 100) {
			this.discard();
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		// 一次性：扎中就直接消失，不穿透、不回收
		if (!this.level().isClientSide()) {
			this.playSound(SoundEvents.TRIDENT_HIT, 0.9F, 1.3F);
			this.discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (!this.level().isClientSide()) {
			this.playSound(SoundEvents.TRIDENT_HIT_GROUND, 0.7F, 1.2F);
			this.discard();
		}
	}

	@Override
	protected ItemStack getPickupItem() {
		return ItemStack.EMPTY;
	}


	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		// 飞刀没有动画
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
