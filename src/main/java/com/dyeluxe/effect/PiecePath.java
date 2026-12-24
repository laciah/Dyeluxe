package com.dyeluxe.effect;

record PiecePath(float startX, float startY, float speedX, float speedY, float gravity) {
	private static final float SPEED_KEPT_PER_TICK = 0.98f;

	float xAt(double ticks) {
		return positionAt(startX, speedX, 0, ticks);
	}

	float yAt(double ticks) {
		return positionAt(startY, speedY, gravity, ticks);
	}

	private static float positionAt(float start, float startSpeed, float gravity, double ticks) {
		int wholeTicks = (int) ticks;
		float partOfTick = (float) (ticks - wholeTicks);
		float speed = startSpeed;
		float before = start;
		float after = start;
		for (int tick = 0; tick <= wholeTicks; tick++) {
			speed += gravity;
			before = after;
			after += speed;
			speed *= SPEED_KEPT_PER_TICK;
		}
		return before + (after - before) * partOfTick;
	}
}
