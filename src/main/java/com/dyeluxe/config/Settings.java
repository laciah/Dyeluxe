package com.dyeluxe.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

public final class Settings {
	public enum Animation {
		TOTEM("Totem Pop"), PIRATE("Pirate Token"), NONE("None");

		public final String label;

		Animation(String label) {
			this.label = label;
		}

		private static Animation read(String saved) {
			try {
				return valueOf(saved.toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException error) {
				return TOTEM;
			}
		}

		private String saved() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	private static final String FILE = "settings.properties";
	private static final List<SavedValue<?>> OPTIONS = new ArrayList<>();

	private static final SavedValue<String> ACCENT_DYE = add(new SavedValue<>("accentDye", "", text -> text, text -> text));
	private static final SavedValue<Animation> ANIMATION = add(
			new SavedValue<>("dropAnimation", Animation.TOTEM, Animation::read, Animation::saved));
	private static final SavedValue<Boolean> AURA_PARTICLES = onOff("auraParticles", true);
	private static final SavedValue<Boolean> ANIMATE_BOUGHT = onOff("animateBought", true);
	private static final SavedValue<Boolean> PURCHASE_MESSAGE = onOff("purchaseMessage", true);
	private static final SavedValue<Boolean> HIDE_DROP_MESSAGE = onOff("hideDropMessage", true);
	private static final SavedValue<Boolean> ARCHFIEND_HELMET = onOff("archfiendHelmet", true);
	private static final SavedValue<Boolean> SLAYER_DROPS = onOff("slayerDrops", false);
	private static final SavedValue<Boolean> SLAYER_NAMES = onOff("slayerNames", true);
	private static final SavedValue<Boolean> SLAYER_HELMET = onOff("slayerHelmet", true);
	private static final SavedValue<Set<String>> SLAYER_DROPS_OFF = add(
			new SavedValue<>("slayerDropsOff", Set.of(), Settings::readNames, names -> String.join(",", names)));
	private static final SavedValue<Boolean> AURA_OTHERS = onOff("auraOthers", true);
	private static final SavedValue<Boolean> AUTO_SCREENSHOT = onOff("autoScreenshot", true);
	private static final SavedValue<Boolean> WORK_OUTSIDE = onOff("workOutside", false);
	private static final SavedValue<Boolean> UNDERSTOOD_EFFECTS = onOff("understoodEffects", false);
	private static final SavedValue<Boolean> UNDERSTOOD_SLAYERS = onOff("understoodSlayers", false);

	private Settings() {}

	private static SavedValue<Boolean> onOff(String key, boolean standard) {
		return add(new SavedValue<>(key, standard, Boolean::parseBoolean, String::valueOf));
	}

	private static Set<String> readNames(String saved) {
		Set<String> names = new TreeSet<>(List.of(saved.split(",")));
		names.remove("");
		return names;
	}

	private static <Value> SavedValue<Value> add(SavedValue<Value> option) {
		OPTIONS.add(option);
		return option;
	}

	public static String accentDye() { return ACCENT_DYE.get(); }
	public static void setAccentDye(String dye) { change(ACCENT_DYE, dye == null ? "" : dye); }

	public static Animation animation() { return ANIMATION.get(); }
	public static void setAnimation(Animation animation) { change(ANIMATION, animation); }

	public static boolean auraParticles() { return AURA_PARTICLES.get(); }
	public static void setAuraParticles(boolean on) { change(AURA_PARTICLES, on); }

	public static boolean auraOthers() { return AURA_OTHERS.get(); }
	public static void setAuraOthers(boolean on) { change(AURA_OTHERS, on); }

	public static boolean animateBought() { return ANIMATE_BOUGHT.get(); }
	public static void setAnimateBought(boolean on) { change(ANIMATE_BOUGHT, on); }

	public static boolean purchaseMessage() { return PURCHASE_MESSAGE.get(); }
	public static void setPurchaseMessage(boolean on) { change(PURCHASE_MESSAGE, on); }

	public static boolean hideDropMessage() { return HIDE_DROP_MESSAGE.get(); }
	public static void setHideDropMessage(boolean on) { change(HIDE_DROP_MESSAGE, on); }

	public static boolean archfiendHelmet() { return ARCHFIEND_HELMET.get(); }
	public static void setArchfiendHelmet(boolean on) { change(ARCHFIEND_HELMET, on); }

	public static boolean slayerDrops() { return SLAYER_DROPS.get(); }
	public static void setSlayerDrops(boolean on) { change(SLAYER_DROPS, on); }

	public static boolean slayerNames() { return SLAYER_NAMES.get(); }
	public static void setSlayerNames(boolean on) { change(SLAYER_NAMES, on); }

	public static boolean slayerHelmet() { return SLAYER_HELMET.get(); }
	public static void setSlayerHelmet(boolean on) { change(SLAYER_HELMET, on); }

	public static boolean slayerDropAnimated(String drop) { return !SLAYER_DROPS_OFF.get().contains(drop); }
	public static void setSlayerDropsAnimated(Collection<String> drops, boolean on) {
		Set<String> off = new TreeSet<>(SLAYER_DROPS_OFF.get());
		if (on) off.removeAll(drops);
		else off.addAll(drops);
		change(SLAYER_DROPS_OFF, off);
	}

	public static boolean autoScreenshot() { return AUTO_SCREENSHOT.get(); }
	public static void setAutoScreenshot(boolean on) { change(AUTO_SCREENSHOT, on); }

	public static boolean workOutside() { return WORK_OUTSIDE.get(); }
	public static void setWorkOutside(boolean on) { change(WORK_OUTSIDE, on); }

	public static boolean understoodEffects() { return UNDERSTOOD_EFFECTS.get(); }
	public static void understandEffects() { change(UNDERSTOOD_EFFECTS, true); }

	public static boolean understoodSlayers() { return UNDERSTOOD_SLAYERS.get(); }
	public static void understandSlayers() { change(UNDERSTOOD_SLAYERS, true); }

	private static <Value> void change(SavedValue<Value> option, Value now) {
		option.set(now);
		save();
	}

	public static void load() {
		Properties saved = SafeFile.load(SafeFile.config(FILE));
		if (saved != null && read(saved)) save();
	}

	static boolean read(Properties saved) {
		for (SavedValue<?> option : OPTIONS) option.readFrom(saved);
		boolean hasOldLines = !values().keySet().containsAll(saved.keySet());
		if (hasOldLines) WORK_OUTSIDE.set(false);
		return hasOldLines;
	}

	static Properties values() {
		Properties values = new Properties();
		for (SavedValue<?> option : OPTIONS) option.writeTo(values);
		return values;
	}

	private static void save() {
		SafeFile.save(SafeFile.config(FILE), values(), "Dyeluxe settings (change them in game with /dyeluxe)");
	}
}
