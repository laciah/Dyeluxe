package com.dyeluxe.render;

public record HeadAngle(float yaw, float pitch, float roll) {
	private static final float CORNER_TOWARDS_YOU = -45;
	private static final float SEEN_FROM_ABOVE = 30;
	private static final float UPRIGHT = 0;

	public static final HeadAngle INVENTORY = new HeadAngle(CORNER_TOWARDS_YOU, SEEN_FROM_ABOVE, UPRIGHT);
	public static final HeadAngle NOT_TURNED = new HeadAngle(0, 0, 0);

	public HeadAngle turned(HeadAngle by) {
		return new HeadAngle(yaw + by.yaw, pitch + by.pitch, roll + by.roll);
	}

	public HeadAngle turned(double degrees) {
		return new HeadAngle((float) (yaw + degrees), pitch, roll);
	}
}
