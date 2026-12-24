package com.dyeluxe.gui.compendium;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.TextWrap;
import net.minecraft.util.FormattedCharSequence;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class DyeNames {
	private static final int MOST_LINES = 2;

	private final Painter draw;
	private final Map<String, List<FormattedCharSequence>> wrapped = new HashMap<>();
	private int width;
	private int version;

	DyeNames(Painter draw) {
		this.draw = draw;
	}

	void setWidth(int newWidth) {
		int now = draw.window().version();
		if (newWidth == width && now == version) return;
		width = newWidth;
		version = now;
		wrapped.clear();
	}

	List<FormattedCharSequence> lines(DyeEntry dye) {
		List<FormattedCharSequence> lines = wrapped.get(dye.name());
		if (lines == null) wrapped.put(dye.name(), lines = wrap(dye));
		return lines;
	}

	private List<FormattedCharSequence> wrap(DyeEntry dye) {
		List<FormattedCharSequence> lines = TextWrap.wrap(draw.font(), dye.shortName(), width);
		return lines.size() > MOST_LINES ? lines.subList(0, MOST_LINES) : lines;
	}
}
