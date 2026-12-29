package com.dyeluxe.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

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
				return NONE;
			}
		}

		private static Animation readSwitch(String saved) {
			boolean wasTurnedOn = Boolean.parseBoolean(saved);
			return wasTurnedOn ? TOTEM : read(saved);
		}

		private String saved() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	private static final String FILE = "settings.properties";
	private static final String REMOVED_BADGE = "badge";
	private static final int FULL_VOLUME = 100;
	private static final List<SavedValue<?>> OPTIONS = new ArrayList<>();

	private static final SavedValue<String> ACCENT_DYE = add(new SavedValue<>("accentDye", "", "", text -> text, text -> text));
	private static final SavedValue<Animation> ANIMATION = add(
			new SavedValue<>("dropAnimation", Animation.NONE, Animation.TOTEM, Animation::read, Animation::saved));
	private static final SavedValue<Boolean> AURA_PARTICLES = offForNewPlayers("auraParticles");
	private static final SavedValue<Boolean> ANIMATE_BOUGHT = offForNewPlayers("animateBought");
	private static final SavedValue<Boolean> PURCHASE_MESSAGE = offForNewPlayers("purchaseMessage");
	private static final SavedValue<Boolean> HIDE_DROP_MESSAGE = offForNewPlayers("hideDropMessage");
	private static final SavedValue<Boolean> ARCHFIEND_HELMET = offForNewPlayers("archfiendHelmet");
	private static final SavedValue<Animation> SLAYER_ANIMATION = add(
			new SavedValue<>("slayerDrops", Animation.NONE, Animation.NONE, Animation::readSwitch, Animation::saved));
	private static final SavedValue<Boolean> SLAYER_NAMES = offForNewPlayers("slayerNames");
	private static final SavedValue<Boolean> SLAYER_HELMET = offForNewPlayers("slayerHelmet");
	private static final SavedValue<Set<String>> SLAYER_DROPS_OFF = add(
			new SavedValue<>("slayerDropsOff", Set.of(), Set.of(), Settings::readNames, names -> String.join(",", names)));
	private static final SavedValue<Animation> DUNGEON_ANIMATION = add(
			new SavedValue<>("dungeonDrops", Animation.NONE, Animation.NONE, Animation::read, Animation::saved));
	private static final SavedValue<Boolean> DUNGEON_NAMES = off("dungeonNames");
	private static final SavedValue<Boolean> DUNGEON_HELMET = off("dungeonHelmet");
	private static final SavedValue<Animation> OTHER_ANIMATION = add(
			new SavedValue<>("otherDrops", Animation.NONE, Animation.NONE, Animation::read, Animation::saved));
	private static final SavedValue<Boolean> OTHER_NAMES = off("otherNames");
	private static final SavedValue<Boolean> OTHER_HELMET = off("otherHelmet");
	private static final SavedValue<Boolean> HIDE_OTHER_MESSAGE = off("hideOtherMessage");
	private static final SavedValue<Set<String>> OTHER_DROPS_OFF = add(
			new SavedValue<>("otherDropsOff", Set.of(), Set.of(), Settings::readNames, names -> String.join(",", names)));
	private static final SavedValue<Boolean> CASE_OPENING = off("caseOpening");
	private static final SavedValue<Boolean> CASE_IN_CROESUS = offForNewPlayers("caseInCroesus");
	private static final SavedValue<Boolean> AURA_OTHERS = offForNewPlayers("auraOthers");
	private static final SavedValue<Boolean> AUTO_SCREENSHOT = offForNewPlayers("autoScreenshot");
	private static final SavedValue<Integer> ANIMATION_VOLUME = add(
			new SavedValue<>("animationVolume", FULL_VOLUME, FULL_VOLUME, Settings::readVolume, String::valueOf));
	private static final SavedValue<Boolean> WORK_OUTSIDE = off("workOutside");
	private static final SavedValue<Boolean> DYELUXE_SERVER = on("dyeluxeServer");
	private static final SavedValue<Boolean> UNDERSTOOD_EFFECTS = off("understoodEffects");
	private static final SavedValue<Boolean> UNDERSTOOD_SLAYERS = off("understoodSlayers");
	private static final SavedValue<Boolean> UNDERSTOOD_DUNGEONS = off("understoodDungeons");

	private Settings() {}

	private static SavedValue<Boolean> on(String key) {
		return onOff(key, true, true);
	}

	private static SavedValue<Boolean> off(String key) {
		return onOff(key, false, false);
	}

	private static SavedValue<Boolean> offForNewPlayers(String key) {
		return onOff(key, false, true);
	}

	private static SavedValue<Boolean> onOff(String key, boolean forNewPlayers, boolean forCurrentPlayers) {
		return add(new SavedValue<>(key, forNewPlayers, forCurrentPlayers, Boolean::parseBoolean, String::valueOf));
	}

	private static int readVolume(String saved) {
		try {
			return Math.clamp(Long.parseLong(saved), 0, FULL_VOLUME);
		} catch (NumberFormatException error) {
			return FULL_VOLUME;
		}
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

	public static Animation slayerAnimation() { return SLAYER_ANIMATION.get(); }
	public static void setSlayerAnimation(Animation animation) { change(SLAYER_ANIMATION, animation); }
	public static boolean slayersAnimated() { return slayerAnimation() != Animation.NONE; }

	public static boolean slayerNames() { return SLAYER_NAMES.get(); }
	public static void setSlayerNames(boolean on) { change(SLAYER_NAMES, on); }

	public static boolean slayerHelmet() { return SLAYER_HELMET.get(); }
	public static void setSlayerHelmet(boolean on) { change(SLAYER_HELMET, on); }

	public static boolean slayerDropAnimated(String drop) { return !SLAYER_DROPS_OFF.get().contains(drop); }
	public static void setSlayerDropsAnimated(Collection<String> drops, boolean on) { switchDrops(SLAYER_DROPS_OFF, drops, on); }

	public static Animation dungeonAnimation() { return DUNGEON_ANIMATION.get(); }
	public static void setDungeonAnimation(Animation animation) { change(DUNGEON_ANIMATION, animation); }
	public static boolean dungeonsAnimated() { return dungeonAnimation() != Animation.NONE; }

	public static boolean dungeonNames() { return DUNGEON_NAMES.get(); }
	public static void setDungeonNames(boolean on) { change(DUNGEON_NAMES, on); }

	public static boolean dungeonHelmet() { return DUNGEON_HELMET.get(); }
	public static void setDungeonHelmet(boolean on) { change(DUNGEON_HELMET, on); }

	public static Animation otherAnimation() { return OTHER_ANIMATION.get(); }
	public static void setOtherAnimation(Animation animation) { change(OTHER_ANIMATION, animation); }
	public static boolean othersAnimated() { return otherAnimation() != Animation.NONE; }

	public static boolean otherNames() { return OTHER_NAMES.get(); }
	public static void setOtherNames(boolean on) { change(OTHER_NAMES, on); }

	public static boolean otherHelmet() { return OTHER_HELMET.get(); }
	public static void setOtherHelmet(boolean on) { change(OTHER_HELMET, on); }

	public static boolean hideOtherMessage() { return HIDE_OTHER_MESSAGE.get(); }
	public static void setHideOtherMessage(boolean on) { change(HIDE_OTHER_MESSAGE, on); }

	public static boolean otherDropAnimated(String drop) { return !OTHER_DROPS_OFF.get().contains(drop); }
	public static void setOtherDropsAnimated(Collection<String> drops, boolean on) { switchDrops(OTHER_DROPS_OFF, drops, on); }

	public static boolean caseOpening() { return CASE_OPENING.get(); }
	public static void setCaseOpening(boolean on) { change(CASE_OPENING, on); }

	public static boolean caseInCroesus() { return CASE_IN_CROESUS.get(); }
	public static void setCaseInCroesus(boolean on) { change(CASE_IN_CROESUS, on); }

	public static boolean autoScreenshot() { return AUTO_SCREENSHOT.get(); }
	public static void setAutoScreenshot(boolean on) { change(AUTO_SCREENSHOT, on); }

	public static int animationVolume() { return ANIMATION_VOLUME.get(); }
	public static void setAnimationVolume(int percent) { change(ANIMATION_VOLUME, percent); }
	public static float animationLoudness() { return animationVolume() / (float) FULL_VOLUME; }

	public static boolean pirateTokenChosen() {
		return Stream.of(animation(), slayerAnimation(), dungeonAnimation(), otherAnimation()).anyMatch(Animation.PIRATE::equals);
	}

	public static boolean workOutside() { return WORK_OUTSIDE.get(); }
	public static void setWorkOutside(boolean on) { change(WORK_OUTSIDE, on); }

	public static boolean dyeluxeServer() { return DYELUXE_SERVER.get(); }
	public static void setDyeluxeServer(boolean on) { change(DYELUXE_SERVER, on); }

	public static boolean understoodEffects() { return UNDERSTOOD_EFFECTS.get(); }
	public static void understandEffects() { change(UNDERSTOOD_EFFECTS, true); }

	public static boolean understoodSlayers() { return UNDERSTOOD_SLAYERS.get(); }
	public static void understandSlayers() { change(UNDERSTOOD_SLAYERS, true); }

	public static boolean understoodDungeons() { return UNDERSTOOD_DUNGEONS.get(); }
	public static void understandDungeons() { change(UNDERSTOOD_DUNGEONS, true); }

	private static void switchDrops(SavedValue<Set<String>> switchedOff, Collection<String> drops, boolean on) {
		Set<String> off = new TreeSet<>(switchedOff.get());
		if (on) off.removeAll(drops);
		else off.addAll(drops);
		change(switchedOff, off);
	}

	private static <Value> void change(SavedValue<Value> option, Value now) {
		option.set(now);
		save();
	}

	public static void load() {
		Path file = SafeFile.config(FILE);
		if (!Files.exists(file)) {
			boolean playedBefore = Files.isDirectory(file.getParent());
			start(playedBefore);
			save();
			return;
		}
		Properties saved = SafeFile.load(file);
		if (saved == null) start(true);
		else if (read(saved)) save();
	}

	private static void start(boolean playedBefore) {
		for (SavedValue<?> option : OPTIONS) option.start(playedBefore);
	}

	static boolean read(Properties saved) {
		for (SavedValue<?> option : OPTIONS) option.readFrom(saved);
		Set<String> oldLines = new TreeSet<>(saved.stringPropertyNames());
		oldLines.removeAll(values().stringPropertyNames());
		if (oldLines.isEmpty()) return false;
		boolean onlyTheBadge = oldLines.equals(Set.of(REMOVED_BADGE));
		if (!onlyTheBadge) WORK_OUTSIDE.set(false);
		return true;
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
