package net.crossbound.init;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.crossbound.CrossboundMod;
import net.crossbound.client.TreasureBagEntityRenderer;
import net.crossbound.entity.TreasureBagEntity;

/**
 * 宝藏袋掉落实体 + 隐藏图标物品的注册。
 *
 * 需要在 CrossboundMod 构造器的 user code 块里调用一次：
 *     CrossboundBagContent.register(bus);
 *
 * 为什么要有 BAG_ICON 这个「物品」：
 *   1.20.1 的 ModelBakery 只给 BuiltInRegistries.ITEM 里的每个物品烘焙
 *   models/item/<id>.json。宝藏袋本体是 builtin/entity 模型（没有几何体），
 *   而 BEWLR 需要一套真实的几何体来画，所以这里注册一个不出现在任何地方的
 *   隐藏物品，让它的模型被烘焙，渲染器再去取那一套。
 */
public class CrossboundBagContent {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CrossboundMod.MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CrossboundMod.MODID);

    public static final RegistryObject<EntityType<TreasureBagEntity>> TREASURE_BAG =
            ENTITY_TYPES.register("treasure_bag_drop",
                    () -> EntityType.Builder.<TreasureBagEntity>of(TreasureBagEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(6)
                            .updateInterval(20)
                            .build("treasure_bag_drop"));

    /** 隐藏物品：只为让 treasure_bag_deserts_courge_icon.json 被烘焙，玩家拿不到也看不到 */
    public static final RegistryObject<Item> BAG_ICON =
            ITEMS.register("treasure_bag_deserts_courge_icon", () -> new Item(new Item.Properties()));

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
        ITEMS.register(bus);
    }

    @Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientRenderers {
        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(TREASURE_BAG.get(), TreasureBagEntityRenderer::new);
        }
    }
}
