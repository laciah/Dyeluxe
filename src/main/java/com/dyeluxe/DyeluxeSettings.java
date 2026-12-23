package com.dyeluxe;

import java.util.Properties;

final class DyeluxeSettings {
	private static final String FILE = "settings.properties";
	private static boolean devMode;

	enum Animation {
		TOTEM("Totem Pop"), PIRATE("Pirate Token"), NONE("None");

		final String label;

		Animation(String label) {
			this.label = label;
		}
	}

	private static Animation animation = Animation.TOTEM;
	private static boolean auraParticles = true;
	private static boolean animateBought = true;
	private static boolean purchaseMessage = true;
	private static boolean hideDropMessage = true;
	private static boolean archfiendHelmet = true;
	private static boolean slayerDrops = false;
	private static boolean slayerNames = true;
	private static boolean auraOthers = true;
	private static boolean autoScreenshot = true;
	private static boolean testsToOthers = false;
	private static boolean workOutside = false;
	private static String accentDye = "";

	private DyeluxeSettings() {}

	static boolean devMode() {
		return devMode;
	}

	static String accentDye() {
		return accentDye;
	}

	static void setAccentDye(String dye) {
		accentDye = dye == null ? "" : dye;
		save();
	}

	static void setDevMode(boolean on) {
		devMode = on;
		save();
	}

	static Animation animation() {
		return animation;
	}

	static void setAnimation(Animation a) {
		animation = a;
		save();
	}

	static boolean auraParticles() {
		return auraParticles;
	}

	static void setAuraParticles(boolean on) {
		auraParticles = on;
		save();
	}

	static boolean testsToOthers() {
		return devMode && testsToOthers;
	}

	static boolean testsToOthersSwitch() {
		return testsToOthers;
	}

	static void setTestsToOthers(boolean on) {
		testsToOthers = on;
		save();
	}

	static boolean workOutside() {
		return devMode && workOutside;
	}

	static boolean workOutsideSwitch() {
		return workOutside;
	}

	static void setWorkOutside(boolean on) {
		workOutside = on;
		save();
	}

	static boolean autoScreenshot() {
		return autoScreenshot;
	}

	static void setAutoScreenshot(boolean on) {
		autoScreenshot = on;
		save();
	}

	static boolean auraOthers() {
		return auraOthers;
	}

	static void setAuraOthers(boolean on) {
		auraOthers = on;
		save();
	}

	static boolean hideDropMessage() {
		return hideDropMessage;
	}

	static void setHideDropMessage(boolean on) {
		hideDropMessage = on;
		save();
	}

	static boolean archfiendHelmet() {
		return archfiendHelmet;
	}

	static void setArchfiendHelmet(boolean on) {
		archfiendHelmet = on;
		save();
	}

	static boolean slayerDrops() {
		return slayerDrops;
	}

	static void setSlayerDrops(boolean on) {
		slayerDrops = on;
		save();
	}

	static boolean slayerNames() {
		return slayerNames;
	}

	static void setSlayerNames(boolean on) {
		slayerNames = on;
		save();
	}

	static boolean purchaseMessage() {
		return purchaseMessage;
	}

	static void setPurchaseMessage(boolean on) {
		purchaseMessage = on;
		save();
	}

	static boolean animateBought() {
		return animateBought;
	}

	static void setAnimateBought(boolean on) {
		animateBought = on;
		save();
	}

	static void load() {
		Properties p = SafeFile.load(SafeFile.config(FILE));
		if (p == null) return;
		devMode = Boolean.parseBoolean(p.getProperty("devMode", "false"));
		accentDye = p.getProperty("accentDye", "");
		try {
			animation = Animation.valueOf(p.getProperty("dropAnimation", "TOTEM").toUpperCase(java.util.Locale.ROOT));
		} catch (IllegalArgumentException e) {
			animation = Animation.TOTEM;
		}
		auraParticles = Boolean.parseBoolean(p.getProperty("auraParticles", "true"));
		animateBought = Boolean.parseBoolean(p.getProperty("animateBought", "true"));
		purchaseMessage = Boolean.parseBoolean(p.getProperty("purchaseMessage", "true"));
		hideDropMessage = Boolean.parseBoolean(p.getProperty("hideDropMessage", "true"));
		archfiendHelmet = Boolean.parseBoolean(p.getProperty("archfiendHelmet", "true"));
		slayerDrops = Boolean.parseBoolean(p.getProperty("slayerDrops", "false"));
		slayerNames = Boolean.parseBoolean(p.getProperty("slayerNames", "true"));
		auraOthers = Boolean.parseBoolean(p.getProperty("auraOthers", "true"));
		autoScreenshot = Boolean.parseBoolean(p.getProperty("autoScreenshot", "true"));
		testsToOthers = Boolean.parseBoolean(p.getProperty("testsToOthers", "false"));
		workOutside = Boolean.parseBoolean(p.getProperty("workOutside", "false"));
	}

	private static void save() {
		Properties p = new Properties();
		p.setProperty("devMode", String.valueOf(devMode));
		p.setProperty("accentDye", accentDye);
		p.setProperty("dropAnimation", animation.name().toLowerCase(java.util.Locale.ROOT));
		p.setProperty("auraParticles", String.valueOf(auraParticles));
		p.setProperty("animateBought", String.valueOf(animateBought));
		p.setProperty("purchaseMessage", String.valueOf(purchaseMessage));
		p.setProperty("hideDropMessage", String.valueOf(hideDropMessage));
		p.setProperty("archfiendHelmet", String.valueOf(archfiendHelmet));
		p.setProperty("slayerDrops", String.valueOf(slayerDrops));
		p.setProperty("slayerNames", String.valueOf(slayerNames));
		p.setProperty("auraOthers", String.valueOf(auraOthers));
		p.setProperty("autoScreenshot", String.valueOf(autoScreenshot));
		p.setProperty("testsToOthers", String.valueOf(testsToOthers));
		p.setProperty("workOutside", String.valueOf(workOutside));
		SafeFile.save(SafeFile.config(FILE), p, "Dyeluxe settings (change them in game with /dyeluxe)");
	}
}
