package com.dyeluxe.hypixel;

import com.dyeluxe.chat.TextPiece;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.time.Instant;
import java.util.List;

record LearnedRank(String player, List<TextPiece> pieces, Instant seenAt, String source) {
	static final String UNKNOWN_SOURCE = "chat";

	LearnedRank seen(Instant at, String from) {
		return new LearnedRank(player, pieces, at, from);
	}

	boolean isSame(String name, List<TextPiece> found) {
		return found.equals(pieces) && name.equals(player);
	}

	MutableComponent component() {
		MutableComponent shown = Component.empty();
		for (TextPiece piece : pieces) shown.append(Component.literal(piece.text()).setStyle(styleOf(piece)));
		return shown;
	}

	private static Style styleOf(TextPiece piece) {
		Style style = Style.EMPTY.withBold(piece.bold());
		if (piece.colour() == null) return style;
		TextColor colour = TextColor.parseColor(piece.colour()).result().orElse(null);
		return colour == null ? style : style.withColor(colour);
	}
}
