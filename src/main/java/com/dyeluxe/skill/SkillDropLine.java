package com.dyeluxe.skill;

import com.dyeluxe.rare.DropText;
import com.dyeluxe.rare.DropTitle;
import com.dyeluxe.rare.HelmetLine;
import com.dyeluxe.rare.HelmetResult;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class SkillDropLine {
	private static final List<String> DROP_WORDS = List.of("DROP!", "CATCH!", "dug out");
	private static final String PET_TITLE = "PET DROP!";
	private static final int GOLD = 0xFFAA00;

	private HelmetResult helmetResult;
	private SkillDrop helmetDrop;
	private SkillDrop drop;
	private DropTitle title;

	public SkillDropLine(Component message, String ownName) {
		String text = DropText.clean(message);
		readHelmetResult(text);
		if (DROP_WORDS.stream().anyMatch(text::contains)) readDrop(message, text);
		else readAnnouncement(text, ownName);
	}

	private void readHelmetResult(String text) {
		HelmetLine line = HelmetLine.read(text);
		if (line != null) helmetDrop = SkillDrop.named(line.item());
		if (helmetDrop != null) helmetResult = new HelmetResult(helmetDrop, line.doubled());
	}

	private void readDrop(Component message, String text) {
		for (SkillDrop candidate : SkillDrop.values()) {
			String titleText = candidate.wording().titleIn(text);
			if (titleText == null) continue;
			drop = candidate;
			title = DropTitle.colouredLike(message, lastWord(titleText), titleText, GOLD);
			return;
		}
	}

	private static String lastWord(String title) {
		return title.substring(title.lastIndexOf(' ') + 1);
	}

	private void readAnnouncement(String text, String ownName) {
		PetAnnouncement announcement = PetAnnouncement.read(text);
		if (announcement == null || !announcement.player().equals(ownName)) return;
		drop = SkillDrop.named(announcement.pet() + SkillDrop.PET);
		if (drop != null) title = new DropTitle(PET_TITLE, GOLD);
	}

	public SkillDrop about() {
		return drop == null ? helmetDrop : drop;
	}

	public SkillDrop drop() {
		return drop;
	}

	public DropTitle title() {
		return title;
	}

	public HelmetResult helmetResult() {
		return helmetResult;
	}
}
