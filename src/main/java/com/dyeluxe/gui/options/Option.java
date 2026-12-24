package com.dyeluxe.gui.options;

import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.motion.HoverGlow;
import com.dyeluxe.gui.motion.SwitchMotion;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public abstract sealed class Option permits SwitchOption, DropdownOption, ButtonOption {
	private record Need(BooleanSupplier condition, Component hint) {
		boolean met() {
			return condition.getAsBoolean();
		}
	}

	private final Label name;
	private final Supplier<Component> description;
	private final List<Need> needs = new ArrayList<>();

	final HoverGlow glow = new HoverGlow();
	final SwitchMotion wakingUp = new SwitchMotion();

	Option(String name, Supplier<Component> description) {
		this.name = new Label(name);
		this.description = description;
	}

	public Option greyedOutUnless(BooleanSupplier condition, String hintWhileGrey) {
		needs.add(new Need(condition, Component.literal(hintWhileGrey)));
		return this;
	}

	boolean usable() {
		return needs.stream().allMatch(Need::met);
	}

	Label name() {
		return name;
	}

	Component description() {
		return description.get();
	}

	Component hint() {
		for (Need need : needs) {
			if (!need.met()) return need.hint();
		}
		return description();
	}

	boolean mentions(String search) {
		return has(name.text(), search) || has(description(), search);
	}

	static boolean has(Component text, String search) {
		return text.getString().toLowerCase(Locale.ROOT).contains(search);
	}
}
