package net.crossbound.entity;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;

import net.crossbound.init.CrossboundModEntities;
import net.crossbound.init.CrossboundModBlocks;

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier.class)
public class SandBlastEntity extends AbstractArrow implements ItemSupplier {
	public static final ItemStack PROJECTILE_ITEM = new ItemStack(CrossboundModBlocks.DESERT_SCOURGE_RELIC.get());

	public SandBlastEntity(PlayMessages.SpawnEntity packet, Level world) {
		super(CrossboundModEntities.SAND_BLAST.get(), world);
	}

	public SandBlastEntity(EntityType<? extends SandBlastEntity> type, Level world) {
		super(type, world);
	}

	public SandBlastEntity(EntityType<? extends SandBlastEntity> type, double x, double y, double z, Level world) {
		super(type, x, y, z, world);
	}

	public SandBlastEntity(EntityType<? extends SandBlastEntity> type, LivingEntity entity, Level world) {
		super(type, entity, world);
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public ItemStack getItem() {
		return PROJECTILE_ITEM;
	}

	/**
	 * 灾虫的沙弹只打玩家，不打自己：否则弹幕会命中自己的头/体节，
	 * 体节把伤害转给头部，boss 就被自己的弹幕一点点磨血。
	 */
	@Override
	protected boolean canHitEntity(Entity target) {
		if (target instanceof DesertScourgeEntity) return false;
		if (target instanceof DesertScourgeBodyEntity) return false;
		return super.canHitEntity(target);
	}

	/** inGround 是 protected，boss 那边要用，就开个口子 */
	public boolean isStuckInGround() {
		return this.inGround;
	}

	@Override
	protected ItemStack getPickupItem() {
		return PROJECTILE_ITEM;
	}

	@Override
	protected void doPostHurtEffects(LivingEntity entity) {
		super.doPostHurtEffects(entity);
		entity.setArrowCount(entity.getArrowCount() - 1);
	}

	/** 硬寿命（tick）。 boss 那边 100 tick 就会清，但 boss 一旦死亡/卸载/切状态，弹丸就没人管了 */
	public static final int MAX_LIFE = 120;
	/** 离发射者太远也销毁，避免飞出视距后永远存在 */
	public static final double MAX_DISTANCE_SQR = 128.0 * 128.0;

	@Override
	public void tick() {
		super.tick();
		if (this.inGround) {
			this.discard();
			return;
		}
		// 客户端只负责画拖尾
		if (this.level().isClientSide()) {
			this.spawnSandTrail();
			return;
		}
		// 服务端：三重兜底，任何一条命中就销毁
		if (this.tickCount > MAX_LIFE) {
			this.discard();
			return;
		}
		// 速度被方块吃掉（卡在方块里）→ 销毁，否则就是原地停着一颗沙弹
		if (this.getDeltaMovement().lengthSqr() < 1.0E-4) {
			this.discard();
			return;
		}
		Entity owner = this.getOwner();
		if (owner != null && owner.distanceToSqr(this) > MAX_DISTANCE_SQR) {
			this.discard();
		}
	}

	/** 拖尾：沙子悬空时那种掉落的沙尘粒子，多一点才看得清轨迹 */
	private void spawnSandTrail() {
		BlockParticleOption dust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
		for (int i = 0; i < 6; i++) {
			double dx = (this.random.nextDouble() - 0.5) * 0.55;
			double dy = (this.random.nextDouble() - 0.5) * 0.55;
			double dz = (this.random.nextDouble() - 0.5) * 0.55;
			this.level().addParticle(dust, this.getX() + dx, this.getY() + dy, this.getZ() + dz, 0.0, -0.02, 0.0);
		}
		if (this.random.nextInt(2) == 0) {
			this.level().addParticle(ParticleTypes.CLOUD, this.getX(), this.getY(), this.getZ(), 0.0, -0.05, 0.0);
		}
	}

	public static SandBlastEntity shoot(Level world, LivingEntity entity, RandomSource source) {
		return shoot(world, entity, source, 1f, 5, 5);
	}

	public static SandBlastEntity shoot(Level world, LivingEntity entity, RandomSource source, float pullingPower) {
		return shoot(world, entity, source, pullingPower * 1f, 5, 5);
	}

	public static SandBlastEntity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
		SandBlastEntity entityarrow = new SandBlastEntity(CrossboundModEntities.SAND_BLAST.get(), entity, world);
		entityarrow.shoot(entity.getViewVector(1).x, entity.getViewVector(1).y, entity.getViewVector(1).z, power * 2, 0);
		entityarrow.setSilent(true);
		entityarrow.setCritArrow(true);
		entityarrow.setBaseDamage(damage);
		entityarrow.setKnockback(knockback);
		world.addFreshEntity(entityarrow);
		world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.parse("entity.arrow.shoot")), SoundSource.PLAYERS, 1, 1f / (random.nextFloat() * 0.5f + 1) + (power / 2));
		return entityarrow;
	}

	public static SandBlastEntity shoot(LivingEntity entity, LivingEntity target) {
		SandBlastEntity entityarrow = new SandBlastEntity(CrossboundModEntities.SAND_BLAST.get(), entity, entity.level());
		double dx = target.getX() - entity.getX();
		double dy = target.getY() + target.getEyeHeight() - 1.1;
		double dz = target.getZ() - entity.getZ();
		entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * 0.2F, dz, 1f * 2, 12.0F);
		entityarrow.setSilent(true);
		entityarrow.setBaseDamage(5);
		entityarrow.setKnockback(5);
		entityarrow.setCritArrow(true);
		entity.level().addFreshEntity(entityarrow);
		entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.parse("entity.arrow.shoot")), SoundSource.PLAYERS, 1, 1f / (RandomSource.create().nextFloat() * 0.5f + 1));
		return entityarrow;
	}
}