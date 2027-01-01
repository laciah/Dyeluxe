package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.widget.SwitchPainter;
import com.dyeluxe.render.ColourMix;

final class DropRowPainter {
	private static final double SWITCHED_OFF = 0.45;
	private static final int CORNER = 3;

	private final Painter draw;
	private final FrameClock clock;
	private final RowLook look;
	private final SwitchPainter switches;

	DropRowPainter(Painter draw, FrameClock clock, Accent accent, RowLook look) {
		this.draw = draw;
		this.clock = clock;
		this.look = look;
		switches = new SwitchPainter(draw, accent, look.switchSize());
	}

	void draw(DropRow row, HitBox area, boolean hovered, boolean isCurrentPage) {
		double glow = row.glow.follow(hovered, isCurrentPage, clock.seconds());
		if (glow > 0) {
			int colour = ColourMix.mix(Palette.PILL, Palette.PILL_HOVER, glow);
			draw.round(area.left(), area.top(), area.right(), area.bottom(), draw.pixels(CORNER), colour);
		}
		double on = row.motion.follow(row.drop.animated(), isCurrentPage, clock.seconds());
		int switchLeft = area.right() - draw.pixels(look.sidePadding()) - switches.width();
		switches.draw(switchLeft, area.top() + centred(look.switchSize().height()), on, 1);

		double before = draw.fade();
		draw.setFade(before * (SWITCHED_OFF + (1 - SWITCHED_OFF) * on));
		int iconLeft = area.left() + draw.pixels(look.sidePadding());
		row.icon.draw(draw, iconLeft, area.top() + centred(look.icon()), draw.pixels(look.icon()), Palette.WHITE);
		int textLeft = iconLeft + draw.pixels(look.icon() + look.gap());
		Label name = row.name.fitted(draw, switchLeft - draw.pixels(look.gap()) - textLeft);
		draw.text(name, textLeft, area.top() + centred(Painter.TEXT_HEIGHT), Palette.WHITE, true);
		draw.setFade(before);
	}

	private int centred(int height) {
		return draw.pixels((look.height() - height) / 2.0);
	}
}
