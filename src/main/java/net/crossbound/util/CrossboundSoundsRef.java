package net.crossbound.util;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 直接引用《汇流来世》的音效 id，而不是把它们的音频文件拷进我们包里。
 *
 * <p>这样做的两个理由：① 音频是别人的版权素材，拷贝等于重新分发；
 * ② 玩家装没装汇流都能跑 —— 查不到就回落到原版音效，游戏不会因为缺音效崩掉。</p>
 */
public final class CrossboundSoundsRef {

	private CrossboundSoundsRef() {
	}

	@Nullable
	private static SoundEvent confluence(String path) {
		return ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.fromNamespaceAndPath("confluence", path));
	}

	/** 汇流 Boss 的常规受伤音（BaseMonster#getHurtSound 统一返回它）。 */
	public static SoundEvent routineHurt() {
		SoundEvent sound = confluence("routine_hurt");
		return sound != null ? sound : SoundEvents.GENERIC_HURT;
	}

	/** 汇流的蠕虫挖掘音（WormDigSoundHandler 用的那个）。 */
	public static SoundEvent dig() {
		SoundEvent sound = confluence("dig_sound");
		return sound != null ? sound : SoundEvents.GRAVEL_STEP;
	}

	public static boolean hasConfluence() {
		return confluence("routine_hurt") != null;
	}
}
