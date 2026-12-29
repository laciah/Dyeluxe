package com.dyeluxe.rare.sound;

import com.dyeluxe.config.Settings;
import net.minecraft.sounds.SoundEvent;

record SoundCue(double seconds, SoundEvent sound, float pitch, float loudness) {
	void play() {
		LoudSound.play(sound, pitch, loudness * Settings.animationLoudness());
	}
}
