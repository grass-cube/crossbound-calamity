package net.crossbound.entity;

import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;

import net.crossbound.init.CrossboundNuisanceEntities;

/**
 * 沙漠祸害（Desert Nuisance）——荒漠灾虫半血时分裂出来的两只小虫。
 *
 * <p>它是**独立实体类型**（{@code crossbound:desert_nuisance}），而不是给荒漠灾虫打个标记：
 * 只有独立类型才能有自己的渲染器、自己的模型、自己的名字，
 * 客户端的出场字幕 / boss 血条也才不会误认成荒漠灾虫。</p>
 *
 * <p>行为上复用 {@link DesertScourgeEntity} 的全套 AI（追击、冲撞、钻地），
 * 通过 {@code setNuisance(true)} 关掉分裂、关掉落、关播报，并把节数压到 5。</p>
 */
public class DesertNuisanceEntity extends DesertScourgeEntity {

    /** 泰拉 1500 血 × 0.338 ≈ 507 */
    private static final float BASE_HEALTH = 507.0F;

    public DesertNuisanceEntity(EntityType<? extends DesertNuisanceEntity> type, Level world) {
        super(type, world);
        this.setNuisance(true);
        this.xpReward = 60;
        // 不显示 boss 血条
        this.bossInfo.setVisible(false);

        // 与荒漠灾虫共用同一张难度表（简单 0.80 / 普通 1.00 / 困难 1.60）
        float health = (float) (BASE_HEALTH * net.crossbound.util.DifficultyScaling.health(this.level().getDifficulty()));
        if (this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) != null) {
            this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(health);
            this.setHealth(health);
        }
        if (this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                    .setBaseValue(4.6D * net.crossbound.util.DifficultyScaling.damage(this.level().getDifficulty()));
        }
        if (this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR) != null) {
            this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(1.0D);
        }
    }

    /** 体节用自己的实体类型，这样体节也能有自己的渲染器 */
    @Override
    protected DesertScourgeBodyEntity createBodySegment() {
        return new DesertScourgeBodyEntity(CrossboundNuisanceEntities.DESERT_NUISANCE_BODY.get(), this.level());
    }

    /** 不往 boss 血条里塞玩家 */
    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    /** 名字、出场字幕都不要：覆盖父类的广播入口 */
    @Override
    public void setNuisance(boolean value) {
        super.setNuisance(true);
    }
}
