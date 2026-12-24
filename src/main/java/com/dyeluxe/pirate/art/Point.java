package com.dyeluxe.pirate.art;

record Point(double across, double down) {
	static Point at(double across, double down) {
		return new Point(across, down);
	}

	Point times(double factor) {
		return new Point(across * factor, down * factor);
	}

	Point movedTowards(Point other, double share) {
		return new Point(across + (other.across - across) * share, down + (other.down - down) * share);
	}
}
