package net.crossbound.compat;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.confluence.mod.common.component.ValueComponent;
import org.confluence.mod.common.init.ModDataMaps;
import org.mesdag.portlib.diff.datamap.PortDataMapLoader;
import org.mesdag.portlib.event.registries.PortDataMapsUpdatedEvent;

import java.util.List;
import java.util.Map;

/**
 * 给原版珊瑚补汇流价格。
 *
 * <p>汇流的价格是数据表（data map）：{@code data/confluence/data_maps/item/value.json}，
 * 运行时挂在 {@link ModDataMaps#VALUE} 这张表上，目录名绑死命名空间
 * （{@code getFolderLocation} 会把 id 的命名空间拼进路径），所以别的模组既不能在自己的
 * 命名空间里追加条目，也不能覆盖那份文件（会顶掉汇流全部 1500+ 条价格）。
 *
 * <p>这里走 PortLib 的公开接口 {@link PortDataMapLoader#getDataMap} 拿到底层那张活表，
 * 直接把原版珊瑚的条目塞进去。{@code ValueComponent.getValueLong} 的取值顺序是
 * 「物品自身的 VALUE 组件 → Holder 数据表」，珊瑚没有自己的组件，所以一定会落到表上。
 *
 * <p>注意两处坑：
 * <ul>
 *   <li>{@code PortDataMapsUpdatedEvent#ifRegistry} 会把 {@code PortRegistry} 强转成
 *       {@code net.minecraft.core.Registry} 而抛 {@code ClassCastException}，而这个异常会
 *       一路冒泡到 {@code WorldLoader}，直接让世界加载失败（表现就是“世界已损坏”）。所以
 *       这里只比 {@code getRegistryKey()}，不碰 ifRegistry。</li>
 *   <li>表不存在时 {@code getDataMap} 返回的是 {@code Map.of()}（不可变），
 *       {@code putIfAbsent} 会抛 {@code UnsupportedOperationException}。全部兜住，绝不外抛。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = net.crossbound.CrossboundMod.MODID)
public final class VanillaPrices {
    /** 泰拉「珊瑚」卖出价 = 2 银。汇流货币 1 金 = 100 银 = 10000 铜，故 200。 */
    private static final int CORAL_COPPER = 200;

    /** 原版五色活珊瑚（对应泰拉可放置的珊瑚）。枯珊瑚不计。 */
    private static final List<ResourceKey<Item>> CORALS = List.of(
            key("tube_coral"),
            key("brain_coral"),
            key("bubble_coral"),
            key("fire_coral"),
            key("horn_coral")
    );

    private VanillaPrices() {
    }

    private static ResourceKey<Item> key(String path) {
        return ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("minecraft", path));
    }

    /** 世界加载完（数据表已就绪）补一次 */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        inject("ServerStarted");
    }

    /** /reload 之后数据表会重建，重建完再补一次 */
    @SubscribeEvent
    public static void onDataMapsUpdated(PortDataMapsUpdatedEvent event) {
        if (!Registries.ITEM.equals(event.getRegistryKey())) return;
        inject("DataMapsUpdated");
    }

    private static void inject(String phase) {
        try {
            PortDataMapLoader loader = PortDataMapLoader.getInstance();
            if (loader == null) return;
            Map<ResourceKey<Item>, ValueComponent> values = loader.getDataMap(Registries.ITEM, ModDataMaps.VALUE);
            if (values == null || values.isEmpty()) return;
            int added = 0;
            for (ResourceKey<Item> coral : CORALS) {
                if (values.putIfAbsent(coral, new ValueComponent(CORAL_COPPER)) == null) added++;
            }
            if (added > 0 && "ServerStarted".equals(phase)) {
                net.crossbound.CrossboundMod.LOGGER.info("[Crossbound] 已为 {} 种原版珊瑚写入价格 {} 铜", added, CORAL_COPPER);
            }
        } catch (UnsupportedOperationException e) {
            net.crossbound.CrossboundMod.LOGGER.warn("[Crossbound] 珊瑚价格注入跳过（{}）：value 表此刻不可写", phase);
        } catch (Throwable t) {
            // 绝不把异常放回事件总线：数据表 apply() 抛异常会让世界加载直接失败
            net.crossbound.CrossboundMod.LOGGER.warn("[Crossbound] 珊瑚价格注入失败（{}）：{}", phase, t.toString());
        }
    }
}
