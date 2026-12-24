package com.dyeluxe.pirate.art;

import com.dyeluxe.pirate.timeline.CardMotion;
import com.dyeluxe.pirate.timeline.RingMotion;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record PaintJob(String name, Supplier<Painting> painter) {
	public static List<PaintJob> all(double screen) {
		List<PaintJob> jobs = new ArrayList<>();
		for (int index = 0; index < CardMotion.PICTURES; index++) {
			int picture = index;
			jobs.add(new PaintJob("card_" + picture, () -> CardPainter.flying(picture, screen)));
		}
		for (int index = 0; index < RingMotion.PICTURES; index++) {
			int frame = RingMotion.frameOf(index);
			jobs.add(new PaintJob("ring_" + frame, () -> RingPainter.paint(frame, screen)));
		}
		for (StillPicture still : StillPicture.values()) {
			jobs.add(new PaintJob(still.fileName(), () -> still.paint(screen)));
		}
		return jobs;
	}
}
