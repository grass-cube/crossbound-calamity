package net.crossbound.client;

import net.minecraft.sounds.Music;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import org.mesdag.portlib.event.client.PortSelectMusicEvent;

/**
 * 照抄汇流音乐模组的「压制原版音乐」这一环。
 *
 * <p>汇流音乐模组的做法（反编译 {@code org.confluence.music.client.MusicPlayer#tick}）：
 * 自己在 {@code SoundManager} 里播一段 {@code SoundInstance}，然后每 tick 在
 * {@code PortSelectMusicEvent} 上把原版情景音乐**置空并 cancel**，否则原版
 * {@code MusicManager} 会在 delay 到点后又挑一首，两层叠在一起。</p>
 *
 * <p>我们自己只负责我们那段 Boss 曲的音量与淡入淡出，压制交给这个监听器；
 * 只有在我们确实在放 Boss 曲时才压制，放完立刻放开，避免把平时音乐也掐了。</p>
 */
@Mod.EventBusSubscriber(modid = "crossbound", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ScourgeMusicSuppressor {
	private ScourgeMusicSuppressor() {
	}

	@SubscribeEvent
	public static void selectMusic(PortSelectMusicEvent event) {
		if (!ScourgeMusic.isPlayingBossMusic()) {
			return;
		}
		Music current = event.getMusic();
		if (current != null) {
			// overrideMusic(null) = setMusic(null) + setCanceled(true)
			// PortLib 的 mixin 看到 null 会 stopPlaying() 并取消这一 tick 的原版选曲
			event.overrideMusic(null);
		}
	}
}
