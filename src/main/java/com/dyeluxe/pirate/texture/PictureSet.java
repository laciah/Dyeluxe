package com.dyeluxe.pirate.texture;

import com.dyeluxe.pirate.art.StillPicture;
import com.dyeluxe.pirate.timeline.CardMotion;
import com.dyeluxe.pirate.timeline.RingMotion;

import java.util.List;

public final class PictureSet {
	private final Picture[] cards = new Picture[CardMotion.PICTURES];
	private final Picture[] rings = new Picture[RingMotion.PICTURES];
	private final Picture[] stills = new Picture[StillPicture.values().length];

	PictureSet(List<Picture> pictures) {
		int next = 0;
		for (Picture[] group : new Picture[][] {cards, rings, stills}) {
			for (int index = 0; index < group.length; index++) group[index] = pictures.get(next++);
		}
	}

	public Picture card(int picture) {
		return cards[picture];
	}

	public Picture ring(int picture) {
		return rings[picture];
	}

	public Picture still(StillPicture still) {
		return stills[still.ordinal()];
	}
}
