package com.dyeluxe.dye;

import com.dyeluxe.dye.DyeSources.Paragraph;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

final class SourcePage {
	private static final Pattern STARTS_PARAGRAPH = Pattern.compile("^(?:1/|[\\d.]+%)");

	private final List<Paragraph> paragraphs = new ArrayList<>();
	private StringBuilder current;
	private boolean spaceAboveCurrent;
	private boolean blankBefore;

	private SourcePage() {}

	static List<Component> firstLines(String markup) {
		List<Component> lines = new ArrayList<>();
		for (String line : markup.split("\n")) {
			if (line.isBlank()) break;
			lines.add(SourceMarkup.read(line));
		}
		return List.copyOf(lines);
	}

	static List<Paragraph> paragraphs(String markup) {
		SourcePage page = new SourcePage();
		for (String line : markup.split("\n")) page.add(line.stripTrailing());
		page.endParagraph();
		return List.copyOf(page.paragraphs);
	}

	private void add(String line) {
		if (line.isBlank()) {
			endParagraph();
			blankBefore = true;
			return;
		}
		if (current != null && STARTS_PARAGRAPH.matcher(SourceMarkup.plain(line)).find()) endParagraph();
		if (current == null) startParagraph(line);
		else current.append(' ').append(line);
	}

	private void startParagraph(String line) {
		current = new StringBuilder(line);
		spaceAboveCurrent = blankBefore && !paragraphs.isEmpty();
		blankBefore = false;
	}

	private void endParagraph() {
		if (current != null) paragraphs.add(new Paragraph(SourceMarkup.read(current.toString()), spaceAboveCurrent));
		current = null;
	}
}
