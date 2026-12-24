package com.dyeluxe.pirate.art;

import com.dyeluxe.render.Easing;
import net.minecraft.util.ARGB;

import static com.dyeluxe.render.Easing.sample;

record InkStops(Stop... stops) {
	private static final double SOLID = 255;

	record Stop(double place, double dye, double white, double alpha) {
		Stop(double place, int ink, double alpha) {
			this(place, ARGB.red(ink) / SOLID, ARGB.green(ink) / SOLID, Easing.clamp(alpha));
		}
	}

	static final class Sample {
		double dye;
		double white;
		double alpha;
	}

	void sample(double place, Sample result) {
		int next = 0;
		while (next < stops.length - 1 && place > stops[next].place) next++;
		Stop to = stops[next];
		Stop from = stops[Math.max(0, next - 1)];
		double gap = to.place - from.place;
		double progress = gap <= 0 ? 1 : Easing.clamp((place - from.place) / gap);
		result.dye = from.dye + (to.dye - from.dye) * progress;
		result.white = from.white + (to.white - from.white) * progress;
		result.alpha = from.alpha + (to.alpha - from.alpha) * progress;
	}
}
