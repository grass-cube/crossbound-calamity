package net.crossbound;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

/**
 * ParticleStorm 1.5.0 的惰性缓存是非线程安全的
 * （org.mesdag.particlestorm.data.description.DescriptionMaterial#values()）：
 *
 * <pre>
 * if (values == null) {
 *     ModLoader.postEvent(new RegisterCustomMaterialEvent(...));  // 往静态 list 里 add
 *     values = list.toArray(...);   // ← 线程 B 走到这里时 list 已被线程 A 置空 → NPE
 *     list = null;
 * }
 * </pre>
 *
 * 资源重载时多个 Worker-ResourceReload 线程同时解析粒子定义就会踩中这个竞态，
 * 表现为启动阶段 "Rendering overlay" 崩溃：
 * Cannot invoke "java.util.List.toArray(...)" because "...DescriptionMaterial.list" is null
 *
 * 单靠「提前调一次预热」只能把窗口缩小、不能真正消除：只要还有线程在我们调完之后
 * 才进入 values()，它就会读到 list == null。
 *
 * 所以这里的做法是：预热之后把 list 重新填成一个包含全部已注册材质的 ArrayList。
 * 这样即使别的线程晚一步进入 values()，它拿到的 list 也不会是 null，
 * toArray() 能正常返回（内容与我们的完全一致），竞态双方都安全。
 *
 * ParticleStorm 由《汇流来世》以 jarjar 形式内置（本模组把它当前置），这里仍然用反射，
 * 是因为它的类不在我们的 compileOnly 依赖里、签名也可能随版本变动；反射失败只丢日志不影响启动。
 */
@Mod.EventBusSubscriber(modid = CrossboundMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ParticleStormBootstrap {
	private static boolean warmed = false;

	@SubscribeEvent
	public static void onCommonSetup(FMLCommonSetupEvent event) {
		// 最早的安全点：此时资源重载还没开始，不可能有 Worker 线程在解析粒子定义
		warmUp("FMLCommonSetupEvent");
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		warmUp("FMLClientSetupEvent");
	}

	@SubscribeEvent
	public static void onLoadComplete(FMLLoadCompleteEvent event) {
		warmUp("FMLLoadCompleteEvent");
	}

	private static synchronized void warmUp(String from) {
		if (warmed)
			return;
		try {
			Class<?> cls = Class.forName("org.mesdag.particlestorm.data.description.DescriptionMaterial");
			Method values = cls.getMethod("values");
			Object[] resolved = (Object[]) values.invoke(null);

			// 把 list 重新填上同样的内容，堵死其它线程读到 null 的可能
			Field listField = cls.getDeclaredField("list");
			listField.setAccessible(true);
			if (listField.get(null) == null) {
				List<Object> refill = new ArrayList<>(Arrays.asList(resolved));
				listField.set(null, refill);
			}

			warmed = true;
			CrossboundMod.LOGGER.info("[Crossbound] ParticleStorm 材质缓存已预热（{}），共 {} 项；list 已回填以防竞态", from, resolved.length);
		} catch (Throwable t) {
			CrossboundMod.LOGGER.warn("[Crossbound] ParticleStorm 预热跳过（{}）：{}", from, t.toString());
		}
	}
}
