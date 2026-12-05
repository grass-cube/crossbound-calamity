package net.crossbound.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * 荒漠灾虫的渲染微调参数，从 config/crossbound-render.json 读。
 *
 * 存在的理由：模型朝向、俯仰方向、旋转支点这三件事没法靠读代码确定，
 * 必须进游戏看。把这三个数放进配置文件，改完重启游戏就能看到效果，
 * 不用每次改 Java 再重编译（一次编译安装要两分钟）。
 *
 * 文件不存在时会自动生成一份带注释说明的默认值。
 */
public final class ScourgeRenderConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** 模型朝向修正（度）：模型不是朝 -Z 时用这个转回来。常用值 0 / 90 / 180 / -90 */
	public static float yawOffsetDeg = 0.0F;
	/** 俯仰方向反了就设 -1；头和体节分开调，因为只有头看得出上下颠倒 */
	public static float pitchScaleHead = 1.0F;
	public static float pitchScaleBody = 1.0F;
	/** 头部偏航是否跟随链条切线（true = 朝游动方向；false = 朝实体瞄准方向，即盯着玩家） */
	public static boolean followChainYaw = true;
	/** 偏航修正方向，反了就设 -1 */
	public static float yawScaleHead = 1.0F;
	/** 旋转支点高度（格，模型空间）。体节模型 y 中心是 1.0，头是 1.5 */
	public static float pivotBody = 1.0F;
	public static float pivotHead = 1.5F;
	/** 整体垂直偏移（格），负数下沉 */
	public static float yOffsetBody = -0.5F;
	public static float yOffsetHead = -1.0F;
	/** 诊断用：每 100 tick 在日志里打一次俯仰值 */
	public static boolean debugLog = false;

	private static boolean loaded = false;
	private static long lastStamp = -1L;
	private static int tickCounter = 0;

	private ScourgeRenderConfig() {
	}

	public static void load() {
		Path path = FMLPaths.CONFIGDIR.get().resolve("crossbound-render.json");
		try {
			if (!Files.exists(path)) {
				JsonObject defaults = new JsonObject();
				defaults.addProperty("_comment", "改完重启游戏生效。yawOffsetDeg: 0/90/180/-90；pitchScaleHead/pitchScaleBody: 1 或 -1（负数=反向下俯）");
				defaults.addProperty("yawOffsetDeg", 0.0D);
				defaults.addProperty("pitchScaleHead", 1.0D);
				defaults.addProperty("pitchScaleBody", 1.0D);
				defaults.addProperty("followChainYaw", true);
				defaults.addProperty("yawScaleHead", 1.0D);
				defaults.addProperty("pivotBody", 1.0D);
				defaults.addProperty("pivotHead", 1.5D);
				defaults.addProperty("yOffsetBody", -0.5D);
				defaults.addProperty("yOffsetHead", -1.0D);
				defaults.addProperty("debugLog", false);
				Files.createDirectories(path.getParent());
				Files.write(path, GSON.toJson(defaults).getBytes(StandardCharsets.UTF_8));
			}
			lastStamp = Files.getLastModifiedTime(path).toMillis();
			JsonObject o = GSON.fromJson(new String(Files.readAllBytes(path), StandardCharsets.UTF_8), JsonObject.class);
			if (o != null) {
				yawOffsetDeg = getF(o, "yawOffsetDeg", yawOffsetDeg);
				followChainYaw = getB(o, "followChainYaw", followChainYaw);
				yawScaleHead = getF(o, "yawScaleHead", yawScaleHead);
				pitchScaleHead = getF(o, "pitchScaleHead", pitchScaleHead);
				pitchScaleBody = getF(o, "pitchScaleBody", pitchScaleBody);
				pivotBody = getF(o, "pivotBody", pivotBody);
				pivotHead = getF(o, "pivotHead", pivotHead);
				yOffsetBody = getF(o, "yOffsetBody", yOffsetBody);
				yOffsetHead = getF(o, "yOffsetHead", yOffsetHead);
				debugLog = o.has("debugLog") && o.get("debugLog").getAsBoolean();
			}
			loaded = true;
			System.out.println("[crossbound] 渲染配置已加载: yawOffset=" + yawOffsetDeg + " pitchScaleHead=" + pitchScaleHead + " pitchScaleBody=" + pitchScaleBody
					+ " pivotBody=" + pivotBody + " pivotHead=" + pivotHead + " yBody=" + yOffsetBody + " yHead=" + yOffsetHead);
		} catch (IOException e) {
			System.out.println("[crossbound] 读取渲染配置失败，用默认值: " + e);
			loaded = true;
		}
	}

	/** 客户端每 tick 调；每 20 tick 看一次文件有没有被改过，改了就重读 */
	public static void tick() {
		if (++tickCounter % 20 != 0) return;
		try {
			Path p = FMLPaths.CONFIGDIR.get().resolve("crossbound-render.json");
			if (!Files.exists(p)) return;
			long stamp = Files.getLastModifiedTime(p).toMillis();
			if (stamp != lastStamp) {
				lastStamp = stamp;
				load();
				System.out.println("[crossbound] 渲染配置已重新加载: pitchHead=" + pitchScaleHead
						+ " yawHead=" + yawScaleHead + " followChainYaw=" + followChainYaw);
			}
		} catch (Exception ignored) {
		}
	}

	private static boolean getB(JsonObject o, String key, boolean def) {
		try {
			return o.has(key) ? o.get(key).getAsBoolean() : def;
		} catch (Exception ignored) {
			return def;
		}
	}

	private static float getF(JsonObject o, String key, float fallback) {
		return o.has(key) ? (float) o.get(key).getAsDouble() : fallback;
	}

	public static boolean isLoaded() {
		return loaded;
	}
}
