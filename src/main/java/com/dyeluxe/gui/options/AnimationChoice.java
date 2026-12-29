package com.dyeluxe.gui.options;

import com.dyeluxe.config.Settings;
import com.dyeluxe.dungeon.drop.DungeonDrops;
import com.dyeluxe.other.OtherDrops;
import com.dyeluxe.slayer.SlayerDrops;
import net.minecraft.network.chat.Component;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

record AnimationChoice(Supplier<Settings.Animation> chosen, Consumer<Settings.Animation> choose,
		Map<Settings.Animation, Component> hints) {
	static final AnimationChoice DYES = new AnimationChoice(Settings::animation, Settings::setAnimation, hints(
			"Pops the totem of undying animation for the dye on screen.",
			"Yes, the pirate token animation plays for the dye.",
			"No animation gets played on dye drop."));
	static final AnimationChoice SLAYERS = new AnimationChoice(Settings::slayerAnimation, AnimationChoice::setSlayers, hints(
			"Plays a small totem pop when you get a rare drop from a slayer boss.",
			"Plays the pirate token animation when you get a rare drop from a slayer boss.",
			"No animation gets played on slayer drops."));
	static final AnimationChoice DUNGEONS = new AnimationChoice(Settings::dungeonAnimation, AnimationChoice::setDungeons, hints(
			"Plays a small totem pop when you get one of the rarest dungeon drops.",
			"Plays the pirate token animation when you get one of the rarest dungeon drops.",
			"No animation gets played on dungeon drops."));

	static final AnimationChoice OTHERS = new AnimationChoice(Settings::otherAnimation, AnimationChoice::setOthers, hints(
			"Plays a small totem pop when you get one of these drops.",
			"Plays the pirate token animation when you get one of these drops.",
			"No animation gets played on these drops."));

	private static Map<Settings.Animation, Component> hints(String totem, String pirate, String none) {
		return Map.of(
				Settings.Animation.TOTEM, Component.literal(totem),
				Settings.Animation.PIRATE, Component.literal(pirate),
				Settings.Animation.NONE, Component.literal(none));
	}

	private static void setSlayers(Settings.Animation animation) {
		Settings.setSlayerAnimation(animation);
		if (Settings.slayersAnimated()) SlayerDrops.warmHeads();
	}

	private static void setDungeons(Settings.Animation animation) {
		Settings.setDungeonAnimation(animation);
		if (Settings.dungeonsAnimated()) DungeonDrops.warmHeads();
	}

	private static void setOthers(Settings.Animation animation) {
		Settings.setOtherAnimation(animation);
		if (Settings.othersAnimated()) OtherDrops.warmHeads();
	}

	Settings.Animation now() {
		return chosen.get();
	}

	void set(Settings.Animation animation) {
		choose.accept(animation);
	}

	Component hint() {
		return hints.get(now());
	}
}
