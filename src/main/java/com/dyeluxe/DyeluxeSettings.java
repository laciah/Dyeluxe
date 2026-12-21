package com.dyeluxe;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;

final class DyeluxeSettings {
	private static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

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
	private static boolean auraOthers = true;
	private static boolean autoScreenshot = true;
	private static boolean testsToOthers = false;
	private static String accentDye = "";

	private static final Map<String, Long> seenDyes = new HashMap<>();

	private DyeluxeSettings() {}

	static synchronized Map<String, Long> firstSeen(Collection<String> names) {
		boolean firstTime = seenDyes.isEmpty();
		long today = LocalDate.now().toEpochDay();
		boolean changed = false;
		for (String n : names) {
			if (!seenDyes.containsKey(n)) {
				seenDyes.put(n, firstTime ? 0L : today);
				changed = true;
			}
		}
		if (changed) save();
		return Map.copyOf(seenDyes);
	}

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

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("dyeluxe").resolve("settings.properties");
	}

	static void load() {
		Path file = file();
		if (!Files.exists(file)) return;
		Properties p = new Properties();
		try (Reader in = Files.newBufferedReader(file)) {
			p.load(in);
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
			auraOthers = Boolean.parseBoolean(p.getProperty("auraOthers", "true"));
			autoScreenshot = Boolean.parseBoolean(p.getProperty("autoScreenshot", "true"));
			testsToOthers = Boolean.parseBoolean(p.getProperty("testsToOthers", "false"));
			seenDyes.clear();
			for (String part : p.getProperty("seenDyes", "").split(";")) {
				int eq = part.lastIndexOf('=');
				if (eq <= 0) continue;
				try {
					seenDyes.put(part.substring(0, eq), Long.parseLong(part.substring(eq + 1)));
				} catch (NumberFormatException ignored) {
				}
			}
		} catch (IOException | IllegalArgumentException e) {
			LOGGER.warn("[Dyeluxe] Ignoring unreadable {}", file, e);
		}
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
		p.setProperty("auraOthers", String.valueOf(auraOthers));
		p.setProperty("autoScreenshot", String.valueOf(autoScreenshot));
		p.setProperty("testsToOthers", String.valueOf(testsToOthers));
		StringBuilder seen = new StringBuilder();
		for (Map.Entry<String, Long> e : new TreeMap<>(seenDyes).entrySet()) {
			if (seen.length() > 0) seen.append(';');
			seen.append(e.getKey()).append('=').append(e.getValue());
		}
		p.setProperty("seenDyes", seen.toString());
		try {
			Files.createDirectories(file().getParent());
			java.nio.file.Path tmp = file().resolveSibling(file().getFileName() + ".tmp");
			try (Writer out = Files.newBufferedWriter(tmp)) {
				p.store(out, "Dyeluxe settings (change them in game with /dyeluxe)");
			}
			try {
				Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
			} catch (java.nio.file.AtomicMoveNotSupportedException e) {
				Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			LOGGER.warn("[Dyeluxe] Could not save {}", file(), e);
		}
	}
}
