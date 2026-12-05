package net.crossbound.init;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import net.crossbound.CrossboundMod;
import net.crossbound.entity.BabyStormlionMinion;
import net.crossbound.entity.BrittleStarMinion;
import org.confluence.mod.common.summoner.attachmentEntity.AttachmentEntityType;
import org.confluence.mod.common.summoner.register.SummonerRegistries;

/**
 * 召唤物（AttachmentEntity）注册。
 *
 * <p>汇流的召唤物不是 Minecraft 实体，而是挂在玩家身上的 {@code AttachmentEntity}，注册表是
 * {@link SummonerRegistries#ATTACHMENT_ENTITY_TYPE_KEY}。
 *
 * <p><b>必须用我们自己的 DeferredRegister（命名空间 crossbound）</b>，不能用汇流的
 * {@code SummonerAttachmentEntityTypes.TYPES}：那个是 {@code DeferredRegister.create(key, "confluence")}，
 * 条目 id 会变成 {@code confluence:baby_stormlion}，而同步包里带的是
 * {@code AttachmentEntityType.location}（我们传的 {@code crossbound:baby_stormlion}），
 * 客户端 {@code AttachmentEntityData.applyPendingSync} 按 location 反查注册表会查不到 →
 * {@code Cannot invoke "AttachmentEntityType.factory()" because "entityType" is null} 直接崩。
 * 换句话说：**registry id 必须等于 location**。
 *
 * <p>显示名 key 是 {@code summon.<namespace>.<path>}，即 {@code summon.crossbound.baby_stormlion}。
 */
public final class CrossboundExtraMinions {
	private CrossboundExtraMinions() {
	}

	public static final ResourceLocation BABY_STORMLION_ID = ResourceLocation.fromNamespaceAndPath(CrossboundMod.MODID, "baby_stormlion");

	public static final DeferredRegister<AttachmentEntityType<?>> REGISTRY =
			DeferredRegister.create(SummonerRegistries.ATTACHMENT_ENTITY_TYPE_KEY, CrossboundMod.MODID);

	public static final RegistryObject<AttachmentEntityType<BabyStormlionMinion>> BABY_STORMLION =
			REGISTRY.register("baby_stormlion", () -> new AttachmentEntityType<>(BABY_STORMLION_ID, BabyStormlionMinion::new));

	public static final ResourceLocation BRITTLE_STAR_ID = ResourceLocation.fromNamespaceAndPath(CrossboundMod.MODID, "brittle_star");

	/** 海蛇尾（Brittle Star Staff 召唤物） */
	public static final RegistryObject<AttachmentEntityType<BrittleStarMinion>> BRITTLE_STAR =
			REGISTRY.register("brittle_star", () -> new AttachmentEntityType<>(BRITTLE_STAR_ID, BrittleStarMinion::new));
}
