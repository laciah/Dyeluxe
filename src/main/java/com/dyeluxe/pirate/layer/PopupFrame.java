package com.dyeluxe.pirate.layer;

import com.dyeluxe.pirate.texture.PictureSet;
import com.dyeluxe.pirate.timeline.PopupClock;
import com.dyeluxe.pirate.timeline.StageMotion;
import com.dyeluxe.pirate.timeline.TimeSpan;
import com.dyeluxe.totem.PopMode;

import static com.dyeluxe.render.ColourMix.mix;
import static com.dyeluxe.render.Easing.easeOut;
import static com.dyeluxe.render.Easing.progress;

final class PopupFrame {
	static final int WHITE = 0xFFFFFF;
	private static final int[] ONE_CARD = {0};
	private static final int[] TWO_CARDS = {-1, 1};
	static final double CARD_APART = 140;
	private static final TimeSpan CARDS_SPLIT = new TimeSpan(1.40, 1.53);
	private static final double SMALL_PICTURES_BELOW = (1 + StageMotion.SETTLED_SIZE) / 2;
	private static final double LIGHTER_BY = .45;

	final int colour;
	final int lightColour;
	PictureSet pictures;
	PopMode result;
	double seconds;
	double cardTime;
	double textTime;
	double wingTime;
	double ghostTime;
	double settled;
	double size;
	double centreY;
	double fade;
	double split;
	int[] cardSides;
	boolean twoCards;
	boolean small;

	PopupFrame(int dyeColour) {
		colour = dyeColour & WHITE;
		lightColour = mix(colour, WHITE, LIGHTER_BY);
	}

	void moveTo(double seconds, PictureSet pictures, PopMode result) {
		this.pictures = pictures;
		this.result = result;
		this.seconds = seconds;
		cardTime = PopupClock.cardTime(seconds);
		textTime = PopupClock.textTime(seconds);
		wingTime = PopupClock.wingTime(seconds);
		ghostTime = PopupClock.ghostTime(seconds);
		settled = StageMotion.settled(cardTime);
		size = StageMotion.size(settled);
		centreY = StageMotion.centreY(settled);
		fade = StageMotion.fade(cardTime);
		small = size < SMALL_PICTURES_BELOW;
		twoCards = result == PopMode.DOUBLED || result == PopMode.DELETED;
		split = twoCards ? CARD_APART * easeOut(CARDS_SPLIT.progress(cardTime)) : 0;
		cardSides = split > 0 ? TWO_CARDS : ONE_CARD;
	}
}
