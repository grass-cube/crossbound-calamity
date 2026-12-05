package net.crossbound.client;

import javax.annotation.Nullable;

import net.crossbound.entity.DesertScourgeBodyEntity;
import net.crossbound.entity.DesertScourgeEntity;
import net.crossbound.init.CrossboundModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

/**
 * Boss 战音乐：用一个 {@link TickableSoundInstance} 自己播，而不是交给 {@code MusicManager}。
 *
 * <p>为什么必须是 Tickable：原版 {@code SoundEngine.tickNonPaused()} 里**只有**
 * {@code tickingSounds} 里的实例会每 tick 被 {@code setVolume(calculateVolume(instance))}；
 * 普通 SoundInstance 的音量只在 {@code play()} 那一刻取一次。之前用普通实例 + 起始音量 0，
 * 等于永远 0 音量 —— 这就是「完全没声音」的原因。</p>
 */
public final class ScourgeMusic {
	private static final double RANGE = 64.0;
	private static final int SCAN_INTERVAL = 20;

	private static boolean inCombat;
	private static int lastScanTick = Integer.MIN_VALUE;
	@Nullable
	private static FadingMusic instance;

	private ScourgeMusic() {
	}

	/** 供 {@link ScourgeMusicSuppressor} 判断要不要压制原版情景音乐 */
	public static boolean isPlayingBossMusic() {
		return instance != null;
	}

	/** 由客户端 tick 事件每 tick 调用 */
	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
			release();
			return;
		}

		int now = (int) minecraft.level.getGameTime();
		if (lastScanTick == Integer.MIN_VALUE || now - lastScanTick >= SCAN_INTERVAL || now < lastScanTick) {
			lastScanTick = now;
			inCombat = scan(minecraft);
		}

		if (instance != null && instance.isStopped()) {
			instance = null;
		}

		if (inCombat) {
			if (instance == null) {
				minecraft.getMusicManager().stopPlaying();
				FadingMusic music = new FadingMusic(CrossboundModSounds.MUSIC_DESERT_SCOURGE.get());
				instance = music;
				minecraft.getSoundManager().play(music);
				System.out.println("[crossbound] 开始 Boss 战音乐（淡入）");
			} else {
				instance.setWantPlaying(true);
			}
		} else if (instance != null) {
			instance.setWantPlaying(false);
		}
	}

	private static void release() {
		if (instance != null) {
			instance.forceStop();
			instance = null;
		}
		inCombat = false;
	}

	private static boolean scan(Minecraft minecraft) {
		int found = 0;
		for (Entity entity : minecraft.level.entitiesForRendering()) {
			if (!entity.isAlive()) {
				continue;
			}
			if (!(entity instanceof DesertScourgeEntity) && !(entity instanceof DesertScourgeBodyEntity)) {
				continue;
			}
			if (entity.distanceToSqr(minecraft.player) <= RANGE * RANGE) {
				found++;
			}
		}
		return found > 0;
	}

	/** 音量可实时变化的循环音乐 */
	private static final class FadingMusic extends AbstractTickableSoundInstance {
		private static final float FADE_IN_STEP = 0.010F;
		private static final float FADE_OUT_STEP = 0.0075F;

		private float currentVolume;
		private boolean wantPlaying = true;
		private boolean halted;
		private boolean loggedEnd;

		FadingMusic(SoundEvent event) {
			super(event, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
			this.looping = true;
			this.relative = true;
			this.attenuation = SoundInstance.Attenuation.NONE;
		}

		@Override
		public float getVolume() {
			return currentVolume;
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}

		@Override
		public void tick() {
			if (wantPlaying) {
				currentVolume = Math.min(1.0F, currentVolume + FADE_IN_STEP);
			} else {
				currentVolume -= FADE_OUT_STEP;
				if (currentVolume <= 0.0F) {
					currentVolume = 0.0F;
					this.stop();
					if (!loggedEnd) {
						loggedEnd = true;
						System.out.println("[crossbound] Boss 战音乐已淡出结束");
					}
				}
			}
		}

		void setWantPlaying(boolean want) {
			this.wantPlaying = want;
		}

		void forceStop() {
			this.stop();
		}
	}
}
