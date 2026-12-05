package net.crossbound.client;


import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.crossbound.entity.DesertScourgeEntity;

/**
 * 荒漠灾虫在场时的「作战场景」：天空与雾染成暗黄、雾拉近。
 *
 * 注意：这里**不再往屏幕上盖半透明色块**。之前用 RenderGuiEvent.Pre 铺全屏加深，
 * 会把物品栏和文字一起压掉（HUD 画在那层之下时就整块看不见）。现在只改雾与天空颜色，
 * 画面同样会变暗变黄，但 HUD 完全不受影响。
 */
@Mod.EventBusSubscriber(modid = "crossbound", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ScourgeAmbience {
	/** 暗黄色的 RGB（0–1） */
	private static final float TINT_R = 0.66F;
	private static final float TINT_G = 0.47F;
	private static final float TINT_B = 0.13F;
	/** 渲染判定半径（格） */
	private static final double RANGE = 96.0D;

	private static float intensity = 0.0F;
	private static float targetIntensity = 0.0F;

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		net.crossbound.client.ScourgeRenderConfig.tick();
		if (event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || mc.isPaused()) {
			intensity = 0.0F;
			targetIntensity = 0.0F;
			return;
		}
		boolean near = !mc.level
				.getEntitiesOfClass(DesertScourgeEntity.class, mc.player.getBoundingBox().inflate(RANGE), Entity::isAlive)
				.isEmpty();
		targetIntensity = near ? 1.0F : 0.0F;
		// 每 tick 靠近 6%，进出场大约 1 秒多
		intensity += (targetIntensity - intensity) * 0.06F;
		if (Math.abs(targetIntensity - intensity) < 0.004F) intensity = targetIntensity;
	}

	@SubscribeEvent
	public static void onFogColor(ViewportEvent.ComputeFogColor event) {
		if (intensity <= 0.001F) return;
		float k = intensity * 0.9F;
		event.setRed(lerp(event.getRed(), TINT_R, k));
		event.setGreen(lerp(event.getGreen(), TINT_G, k));
		event.setBlue(lerp(event.getBlue(), TINT_B, k));
	}

	@SubscribeEvent
	public static void onRenderFog(ViewportEvent.RenderFog event) {
		if (intensity <= 0.001F) return;
		if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
		// 雾往回收，视野压缩，压迫感更强
		event.scaleFarPlaneDistance(1.0F - 0.42F * intensity);
	}

	private static float lerp(float from, float to, float t) {
		return from + (to - from) * t;
	}

}
