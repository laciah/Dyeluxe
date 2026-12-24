package com.dyeluxe.gui.layout;

public final class WindowLayout {
	public static final int HEADER_HEIGHT = 30;
	public static final int SIDEBAR_WIDTH = 105;

	private static final int ACCENT_LINE = 2;
	private static final int MENU_WIDTH = 420;
	private static final int MENU_HEIGHT = 260;
	private static final int SMALLEST_WIDTH = 200;
	private static final int SMALLEST_HEIGHT = 120;
	private static final int SMALLEST_PIXEL = 2;
	private static final int PIXEL_IN_TINY_WINDOWS = 1;
	private static final int HEIGHT_FOR_ALL_TABS = 198;
	private static final int BORDER = 1;
	private static final int SCREEN_MARGIN = 10;
	private static final double LEAST_EXTRA_ROOM = 4 / 3.0;
	private static final double MOST_OF_SCREEN_WIDTH = 0.7;
	private static final double MOST_OF_SCREEN_HEIGHT = 0.8;

	private static final int PAGE_LEFT_GAP = 16;
	private static final int PAGE_RIGHT_GAP = 14;
	private static final int PAGE_TOP_GAP = 12;
	private static final int PAGE_BOTTOM_GAP = 12;
	private static final int SCROLLBAR_ROOM = 6;

	private static int timesFitted;

	private double guiScale = 1;
	private int screenWidth;
	private int screenHeight;
	private int onePixel = SMALLEST_PIXEL;
	private int outerLeft;
	private int outerTop;
	private int width;
	private int height;
	private int version;

	public void fit(int guiWidth, int guiHeight, double newGuiScale) {
		guiScale = Math.max(1, newGuiScale);
		screenWidth = (int) Math.round(guiWidth * guiScale);
		screenHeight = (int) Math.round(guiHeight * guiScale);

		boolean tinyWindow = screenHeight - SCREEN_MARGIN < HEIGHT_FOR_ALL_TABS * SMALLEST_PIXEL;
		int smallestPixel = tinyWindow ? PIXEL_IN_TINY_WINDOWS : SMALLEST_PIXEL;
		int wantedPixel = Math.max(smallestPixel, (int) Math.round(guiScale) - 1);
		double fitsAcross = screenWidth * MOST_OF_SCREEN_WIDTH / (MENU_WIDTH * LEAST_EXTRA_ROOM);
		double fitsDown = screenHeight * MOST_OF_SCREEN_HEIGHT / (MENU_HEIGHT * LEAST_EXTRA_ROOM);
		int biggestPixel = (int) Math.min(fitsAcross, fitsDown);
		onePixel = Math.max(smallestPixel, Math.min(wantedPixel, biggestPixel));

		double extraRoom = Math.max(guiScale / wantedPixel, LEAST_EXTRA_ROOM);
		width = size(MENU_WIDTH * extraRoom, screenWidth, SMALLEST_WIDTH);
		height = size(MENU_HEIGHT * extraRoom, screenHeight, SMALLEST_HEIGHT);
		outerLeft = Math.max(0, (screenWidth - width) / 2);
		outerTop = Math.max(0, (screenHeight - height) / 2);
		version = ++timesFitted;
	}

	private int size(double wanted, int screenSize, int smallest) {
		int most = (screenSize - SCREEN_MARGIN) / onePixel;
		int menuPixels = Math.min((int) Math.round(wanted), most);
		return Math.max(smallest, menuPixels) * onePixel + 2 * BORDER;
	}

	public int version() {
		return version;
	}

	public double guiScale() {
		return guiScale;
	}

	public int screenWidth() {
		return screenWidth;
	}

	public int screenHeight() {
		return screenHeight;
	}

	public int onePixel() {
		return onePixel;
	}

	public int pixels(double menuPixels) {
		return (int) Math.round(menuPixels * onePixel);
	}

	public int width() {
		return width;
	}

	public int left() {
		return outerLeft + BORDER;
	}

	public int top() {
		return outerTop + BORDER;
	}

	public int right() {
		return outerLeft + width - BORDER;
	}

	public int bottom() {
		return outerTop + height - BORDER;
	}

	public int sidebarTop() {
		return top() + pixels(HEADER_HEIGHT + ACCENT_LINE);
	}

	public int sidebarRight() {
		return left() + pixels(SIDEBAR_WIDTH);
	}

	public int sidebarRoom() {
		return (height - 2 * BORDER) / onePixel - HEADER_HEIGHT - ACCENT_LINE;
	}

	public int pageLeft() {
		return sidebarRight() + pixels(PAGE_LEFT_GAP);
	}

	public int pageRight() {
		return right() - pixels(PAGE_RIGHT_GAP);
	}

	public int contentRight() {
		return pageRight() - pixels(SCROLLBAR_ROOM);
	}

	public int pageTop() {
		return sidebarTop() + pixels(PAGE_TOP_GAP);
	}

	public int pageBottom() {
		return bottom() - pixels(PAGE_BOTTOM_GAP);
	}
}
