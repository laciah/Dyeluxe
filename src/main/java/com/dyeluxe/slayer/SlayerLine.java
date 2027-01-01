package com.dyeluxe.slayer;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.chat.TextPiece;
import com.dyeluxe.rare.DropText;
import com.dyeluxe.rare.DropTitle;
import com.dyeluxe.rare.HelmetLine;
import com.dyeluxe.rare.HelmetResult;
import com.dyeluxe.rare.RareDropLine;
import net.minecraft.network.chat.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SlayerLine {
	private static final Pattern RUNE = Pattern.compile("(.+ Rune) [IVX]+");

	private final Component message;
	private final RareDropLine dropLine;
	private final HelmetLine helmetLine;

	public SlayerLine(Component message) {
		this.message = message;
		String text = DropText.clean(message);
		dropLine = RareDropLine.read(text);
		helmetLine = HelmetLine.read(text);
	}

	public SlayerDrop drop() {
		return dropLine != null && dropLine.inBrackets() ? named(dropLine.item()) : null;
	}

	public DropTitle title() {
		return dropLine == null ? null : dropLine.titleIn(message);
	}

	public SlayerDrop helmetDrop() {
		return helmetLine == null ? null : named(helmetLine.item());
	}

	public HelmetResult helmetResult() {
		SlayerDrop drop = helmetDrop();
		return drop == null ? null : new HelmetResult(drop, helmetLine.doubled());
	}

	private SlayerDrop named(String item) {
		if (item.startsWith(SlayerDrop.ENCHANTED_BOOK_BUNDLE_THE_ONE.label())) {
			return item.contains("The One") || goldBundle() ? SlayerDrop.ENCHANTED_BOOK_BUNDLE_THE_ONE : null;
		}
		if (item.equals("Exceedingly Rare Ender Artifact Upgrader")) return SlayerDrop.EXCEEDINGLY_RARE_ENDER_ARTIFACT_UPGRADER;
		Matcher rune = RUNE.matcher(item);
		return SlayerDrop.named(rune.matches() ? rune.group(1) : item);
	}

	private boolean goldBundle() {
		for (TextPiece piece : ChatText.styledPieces(message)) {
			if (piece.text().contains("Bundle")) return "gold".equals(piece.colour()) || "#FFAA00".equalsIgnoreCase(piece.colour());
		}
		return false;
	}
}
