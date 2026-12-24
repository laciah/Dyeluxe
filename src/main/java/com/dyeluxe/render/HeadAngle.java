package com.dyeluxe.render;

public record HeadAngle(float yaw, float pitch, float roll) {
	private static final float CORNER_TOWARDS_YOU = -45;
	private static final float SEEN_FROM_ABOVE = 30;
	private static final float UPRIGHT = 0;

	public static final HeadAngle INVENTORY = new HeadAngle(CORNER_TOWARDS_YOU, SEEN_FROM_ABOVE, UPRIGHT);

	public HeadAngle turned(double degrees) {
		return new HeadAngle((float) (yaw + degrees), pitch, roll);
	}
}
