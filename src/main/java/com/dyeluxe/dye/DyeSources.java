package com.dyeluxe.dye;

import com.dyeluxe.config.SafeFile;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

public final class DyeSources {
	public record Paragraph(Component text, boolean spaceAbove) {}

	private static final String FILE = "odds.properties";
	private static final String FILE_HEADING =
			"Dyeluxe: how to get each dye (read from Vincent's dye list, /dyes on SkyBlock)";
	private static final int LONGEST_TEXT = 8000;

	private static final Map<String, String> TEXTS = bundled();
	private static final Map<String, String> LEARNED = new TreeMap<>();
	private static final Map<String, List<Component>> FIRST_LINES = new HashMap<>();
	private static final Map<String, List<Paragraph>> PARAGRAPHS = new HashMap<>();
	private static boolean unsaved;

	private DyeSources() {}

	private static Map<String, String> bundled() {
		Map<String, String> texts = new HashMap<>();
		for (String dye : Dyes.shown()) texts.put(dye, Dyes.named(dye).sources());
		return texts;
	}

	public static synchronized List<Component> firstLines(String dye) {
		return FIRST_LINES.computeIfAbsent(dye, name -> {
			String text = TEXTS.get(name);
			return text == null ? List.of() : SourcePage.firstLines(text);
		});
	}

	public static synchronized List<Paragraph> paragraphs(String dye) {
		return PARAGRAPHS.computeIfAbsent(dye, name -> {
			String text = TEXTS.get(name);
			return text == null ? List.of() : SourcePage.paragraphs(text);
		});
	}

	static synchronized boolean learn(String dye, List<Component> lore) {
		if (TEXTS.containsKey(dye) && VincentLore.isCollapsed(lore)) return false;
		String text = VincentLore.sources(lore);
		if (text.isEmpty() || text.length() > LONGEST_TEXT || text.equals(TEXTS.get(dye))) return false;
		keep(dye, text);
		FIRST_LINES.remove(dye);
		PARAGRAPHS.remove(dye);
		unsaved = true;
		return true;
	}

	private static void keep(String dye, String text) {
		TEXTS.put(dye, text);
		LEARNED.put(dye, text);
	}

	public static synchronized void load() {
		Properties saved = SafeFile.load(SafeFile.config(FILE));
		if (saved == null) return;
		read(saved);
		save();
	}

	static synchronized void read(Properties saved) {
		for (String dye : saved.stringPropertyNames()) {
			String line = saved.getProperty(dye);
			if (line.isBlank() || line.length() > LONGEST_TEXT || !Dyes.counted(dye)) continue;
			String text = VincentLore.withoutHidden(line);
			if (!text.equals(line)) unsaved = true;
			if (!text.isEmpty() && !text.equals(TEXTS.get(dye))) keep(dye, text);
		}
		FIRST_LINES.clear();
		PARAGRAPHS.clear();
	}

	static synchronized void save() {
		if (!unsaved) return;
		unsaved = false;
		Properties learned = new Properties();
		learned.putAll(LEARNED);
		SafeFile.save(SafeFile.config(FILE), learned, FILE_HEADING);
	}
}
