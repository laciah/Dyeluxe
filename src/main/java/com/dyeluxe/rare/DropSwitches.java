package com.dyeluxe.rare;

import com.dyeluxe.config.Settings;

import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public record DropSwitches(Predicate<String> isOn, BiConsumer<Collection<String>, Boolean> change) {
	public static final DropSwitches SLAYERS = new DropSwitches(Settings::slayerDropAnimated, Settings::setSlayerDropsAnimated);
	public static final DropSwitches SKILLS = new DropSwitches(Settings::skillDropAnimated, Settings::setSkillDropsAnimated);

	boolean isOn(String drop) {
		return isOn.test(drop);
	}

	void set(Collection<String> drops, boolean on) {
		change.accept(drops, on);
	}
}
