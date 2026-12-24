package com.dyeluxe.pirate.art;

import java.awt.BasicStroke;

final class Pens {
	private static final float SHARPEST_CORNER = 10;

	private Pens() {}

	static BasicStroke border(double width) {
		return new BasicStroke((float) width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, SHARPEST_CORNER);
	}
}
