package com.dyeluxe.gui.options;

import com.dyeluxe.config.Settings;
import com.dyeluxe.dungeon.drop.DungeonDrops;
import com.dyeluxe.kuudra.KuudraDrops;
import com.dyeluxe.skill.Skill;
import com.dyeluxe.skill.SkillDrops;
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
			"Plays the totem pop animation when you get a rare drop from a slayer boss.",
			"Plays the pirate token animation when you get a rare drop from a slayer boss.",
			"No animation gets played on slayer drops."));
	static final AnimationChoice DUNGEONS = new AnimationChoice(Settings::dungeonAnimation, AnimationChoice::setDungeons, hints(
			"Plays the totem pop animation when you get a rare dungeon drop.",
			"Plays the pirate token animation when you get a rare dungeon drop.",
			"No animation gets played on dungeon drops."));
	static final AnimationChoice KUUDRA = new AnimationChoice(Settings.KUUDRA::animation, AnimationChoice::setKuudra, hints(
			"Plays the totem pop animation when you get a rare Kuudra drop.",
			"Plays the pirate token animation when you get a rare Kuudra drop.",
			"No animation gets played on Kuudra drops."));

	static AnimationChoice of(Skill skill) {
		return new AnimationChoice(skill.settings()::animation, animation -> set(skill, animation), hints(
				"Plays the totem pop animation when you get one or more of your selected drops.",
				"Plays the pirate token animation when you get one or more of your selected drops.",
				"No animation gets played on these drops."));
	}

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

	private static void setKuudra(Settings.Animation animation) {
		Settings.KUUDRA.setAnimation(animation);
		if (Settings.KUUDRA.animated()) KuudraDrops.warmHeads();
	}

	private static void set(Skill skill, Settings.Animation animation) {
		skill.settings().setAnimation(animation);
		if (skill.settings().animated()) SkillDrops.warmHeads(skill);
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
