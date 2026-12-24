package com.dyeluxe.dye;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Dyes {
	private static final Map<String, Dye> BY_NAME = DyeFile.read().stream()
			.collect(Collectors.toUnmodifiableMap(Dye::name, Function.identity()));
	private static final List<String> SHOWN = BY_NAME.keySet().stream().sorted(String::compareToIgnoreCase).toList();
	private static final List<String> COUNTED = SHOWN.stream().filter(Dyes::counted).toList();
	private static final List<String> GROUPS = Arrays.stream(DyeGroup.values()).map(group -> group.label).toList();

	private Dyes() {}

	public static List<String> shown() {
		return SHOWN;
	}

	public static List<String> counted() {
		return COUNTED;
	}

	public static List<String> groups() {
		return GROUPS;
	}

	public static String group(String dyeName) {
		Dye dye = named(dyeName);
		return (dye == null ? DyeGroup.OTHER : dye.group()).label;
	}

	public static boolean bought(String dyeName) {
		Dye dye = named(dyeName);
		return dye != null && dye.group() == DyeGroup.BOUGHT;
	}

	public static boolean displayOnly(String dyeName) {
		Dye dye = named(dyeName);
		return dye != null && dye.displayOnly();
	}

	static boolean counted(String dyeName) {
		Dye dye = named(dyeName);
		return dye != null && !dye.displayOnly();
	}

	static Dye named(String dyeName) {
		return BY_NAME.get(dyeName);
	}
}
