package com.dyeluxe.pirate.art;

import com.dyeluxe.pirate.timeline.StageMotion;

import java.util.Locale;
import java.util.function.DoubleFunction;

import static com.dyeluxe.pirate.art.Shrinker.toAnySize;
import static com.dyeluxe.pirate.art.Shrinker.toScreen;

public enum StillPicture {
	SHADOW(screen -> ShadowPainter.paint()),
	WING(screen -> toAnySize(WingPainter.paint(large(screen)))),
	BLOCK(screen -> toAnySize(WingTrailPainter.paintBlock(large(screen)))),
	SIDE_STREAK(screen -> toAnySize(WingTrailPainter.paintStreak(large(screen)))),
	MID_STREAK(screen -> toScreen(FlashPainter.paint(screen))),
	RAY(RayPainter::paint),
	TITLE_GLOW(screen -> GlowPainter.paintGlow()),
	CONFETTI(screen -> ConfettiPainter.paint()),
	BAND(screen -> GlowPainter.paintBand()),
	CARD_SMALL(screen -> toScreen(CardPainter.resting(small(screen)))),
	WING_SMALL(screen -> toScreen(WingPainter.paint(small(screen)))),
	BLOCK_SMALL(screen -> toScreen(WingTrailPainter.paintBlock(small(screen)))),
	SIDE_STREAK_SMALL(screen -> toScreen(WingTrailPainter.paintStreak(small(screen))));

	private final DoubleFunction<Painting> painter;

	StillPicture(DoubleFunction<Painting> painter) {
		this.painter = painter;
	}

	Painting paint(double screen) {
		return painter.apply(screen);
	}

	String fileName() {
		return name().toLowerCase(Locale.ROOT);
	}

	private static double large(double screen) {
		return screen * Shrinker.OVERSIZE;
	}

	private static double small(double screen) {
		return screen * StageMotion.SETTLED_SIZE * Shrinker.OVERSIZE;
	}
}
