package com.dyeluxe.pirate.art;

import java.awt.geom.Path2D;

final class Outline {
	private Outline() {}

	static Path2D of(Point... points) {
		Path2D path = new Path2D.Double();
		path.moveTo(points[0].across(), points[0].down());
		for (int index = 1; index < points.length; index++) path.lineTo(points[index].across(), points[index].down());
		path.closePath();
		return path;
	}

	static Path2D bulging(Point[] corners, double bulge) {
		Point centre = centre(corners);
		Path2D path = new Path2D.Double();
		path.moveTo(corners[0].across(), corners[0].down());
		for (int index = 0; index < corners.length; index++) {
			Point from = corners[index];
			Point to = corners[(index + 1) % corners.length];
			double middleX = (from.across() + to.across()) / 2;
			double middleY = (from.down() + to.down()) / 2;
			double bulgeX = middleX + (middleX - centre.across()) * bulge;
			double bulgeY = middleY + (middleY - centre.down()) * bulge;
			path.quadTo(bulgeX, bulgeY, to.across(), to.down());
		}
		path.closePath();
		return path;
	}

	static Point[] scaled(Point[] points, double factor) {
		Point[] scaled = new Point[points.length];
		for (int index = 0; index < points.length; index++) scaled[index] = points[index].times(factor);
		return scaled;
	}

	static Point[] shrunkToCentre(Point[] points, double factor) {
		Point centre = centre(points);
		Point[] shrunk = new Point[points.length];
		for (int index = 0; index < points.length; index++) shrunk[index] = centre.movedTowards(points[index], factor);
		return shrunk;
	}

	static Point centre(Point[] points) {
		double totalX = 0;
		double totalY = 0;
		for (Point point : points) {
			totalX += point.across();
			totalY += point.down();
		}
		return new Point(totalX / points.length, totalY / points.length);
	}
}
