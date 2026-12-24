package com.dyeluxe.gui.layout;

public final class Pointer {
	private double mouseX = -1;
	private double mouseY = -1;

	public double mouseX() {
		return mouseX;
	}

	public double mouseY() {
		return mouseY;
	}

	public void moveTo(double newX, double newY) {
		mouseX = newX;
		mouseY = newY;
	}

	public boolean in(int left, int top, int right, int bottom) {
		return mouseX >= left && mouseX < right && mouseY >= top && mouseY < bottom;
	}

	public boolean in(HitBox box) {
		return in(box.left(), box.top(), box.right(), box.bottom());
	}

	public boolean between(int top, int bottom) {
		return mouseY >= top && mouseY < bottom;
	}
}
