package net.crossbound.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import javax.annotation.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * 宝藏袋的掉落实体，对应汇流来世的 TreasureBagItemEntity。
 *
 * 和原版 ItemEntity 的区别：
 *  1. 自带发光描边（setGlowingTag）；
 *  2. 记录「真正的主人」，用 SynchedEntityData 同步，客户端才能真正读到
 *     （上一版用 getPersistentData 就死在这里 —— 那个不跨端）；
 *  3. 只有主人能捡起来（playerTouch 拦截）；
 *  4. 爆炸不销毁。
 *
 * 注意：1.20.1 的 defineSynchedData 是无参的，没有 Builder 版本。
 */
public class TreasureBagEntity extends ItemEntity {
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
            SynchedEntityData.defineId(TreasureBagEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    public TreasureBagEntity(EntityType<? extends TreasureBagEntity> type, Level level) {
        super(type, level);
        this.setGlowingTag(true);
    }

    public TreasureBagEntity(Level level, Vec3 pos, ItemStack stack, @Nullable Player owner) {
        this(net.crossbound.init.CrossboundBagContent.TREASURE_BAG.get(), level);
        this.setPos(pos.x, pos.y, pos.z);
        this.setDeltaMovement(level.random.nextDouble() * 0.2 - 0.1, 0.2, level.random.nextDouble() * 0.2 - 0.1);
        this.setItem(stack);
        this.setPickUpDelay(20);
        if (owner != null) {
            this.setThrower(owner.getUUID());
            this.setOwner(owner.getUUID());
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_OWNER, Optional.empty());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !source.is(DamageTypeTags.IS_EXPLOSION) && super.hurt(source, amount);
    }

    public void setOwner(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER, Optional.ofNullable(uuid));
    }

    /** 客户端读 owner（同步字段），公开掉落返回 empty */
    public java.util.Optional<UUID> getOwnerUUID() {
        return this.entityData.get(DATA_OWNER);
    }

    /**
     * 只有主人能看见：别人的客户端直接把渲染剔除掉。
     * 汇流用的是同一个思路（客户端拿不到服务端 NBT，所以 owner 必须走 SynchedEntityData）。
     */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        if (this.level() != null && this.level().isClientSide) {
            Boolean hidden = DistExecutor.unsafeCallWhenOn(Dist.CLIENT,
                    () -> () -> net.crossbound.client.TreasureBagVisibility.isHiddenFromLocal(this));
            if (Boolean.TRUE.equals(hidden)) {
                return false;
            }
        }
        return super.shouldRenderAtSqrDistance(distance);
    }

    /** 没有记录主人时视为公开掉落，谁都能捡 */
    public boolean isOwner(@Nullable Player player) {
        if (player == null) return false;
        Optional<UUID> uuid = this.entityData.get(DATA_OWNER);
        return uuid.isEmpty() || uuid.get().equals(player.getUUID());
    }

    @Override
    public void playerTouch(Player player) {
        if (this.isOwner(player)) {
            super.playerTouch(player);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        this.entityData.get(DATA_OWNER).ifPresent(uuid -> compound.putUUID("ActuallyOwner", uuid));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.hasUUID("ActuallyOwner")) {
            this.entityData.set(DATA_OWNER, Optional.of(compound.getUUID("ActuallyOwner")));
        }
    }
}
