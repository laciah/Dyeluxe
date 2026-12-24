package com.dyeluxe.gui.layout;

public final class HitBox {
	private int left;
	private int top;
	private int right;
	private int bottom;

	public void set(int newLeft, int newTop, int newRight, int newBottom) {
		left = newLeft;
		top = newTop;
		right = newRight;
		bottom = newBottom;
	}

	public void clear() {
		set(0, 0, 0, 0);
	}

	public int left() {
		return left;
	}

	public int top() {
		return top;
	}

	public int right() {
		return right;
	}

	public int bottom() {
		return bottom;
	}
}
