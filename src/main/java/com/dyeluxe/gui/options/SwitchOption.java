package com.dyeluxe.gui.options;

import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.motion.SwitchMotion;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class SwitchOption extends Option {
	private final BooleanSupplier on;
	private final BooleanConsumer set;

	final SwitchMotion motion = new SwitchMotion();
	final HitBox row = new HitBox();

	public SwitchOption(String name, String hint, BooleanSupplier on, BooleanConsumer set) {
		this(name, always(Component.literal(hint)), on, set);
	}

	SwitchOption(String name, Supplier<Component> hint, BooleanSupplier on, BooleanConsumer set) {
		super(name, hint);
		this.on = on;
		this.set = set;
	}

	private static Supplier<Component> always(Component hint) {
		return () -> hint;
	}

	boolean on() {
		return on.getAsBoolean();
	}

	void flip() {
		set.accept(!on());
	}
}
