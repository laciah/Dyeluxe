package com.dyeluxe.pirate.timeline;

import com.dyeluxe.render.Easing;

public record TimeSpan(double start, double end) {
	public double progress(double time) {
		return Easing.progress(time, start, end);
	}

	public boolean contains(double time) {
		return time > start && time < end;
	}
}
