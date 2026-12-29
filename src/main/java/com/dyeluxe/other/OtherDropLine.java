package com.dyeluxe.other;

import com.dyeluxe.rare.DropText;
import com.dyeluxe.rare.DropTitle;
import com.dyeluxe.rare.HelmetLine;
import com.dyeluxe.rare.HelmetResult;
import net.minecraft.network.chat.Component;

public final class OtherDropLine {
	private static final String TITLE_WORD = "DROP!";
	private static final int GOLD = 0xFFAA00;

	private final HelmetResult helmetResult;
	private OtherDrop drop;
	private DropTitle title;

	public OtherDropLine(Component message) {
		String text = DropText.clean(message);
		helmetResult = readHelmetResult(text);
		if (text.contains(TITLE_WORD)) readDrop(message, text);
	}

	private static HelmetResult readHelmetResult(String text) {
		HelmetLine line = HelmetLine.read(text);
		OtherDrop drop = line == null ? null : OtherDrop.named(line.item());
		return drop == null ? null : new HelmetResult(drop, line.doubled());
	}

	private void readDrop(Component message, String text) {
		for (OtherDrop candidate : OtherDrop.values()) {
			String titleText = candidate.wording().titleIn(text);
			if (titleText == null) continue;
			drop = candidate;
			title = DropTitle.colouredLike(message, TITLE_WORD, titleText, GOLD);
			return;
		}
	}

	public OtherDrop drop() {
		return drop;
	}

	public DropTitle title() {
		return title;
	}

	public HelmetResult helmetResult() {
		return helmetResult;
	}
}
