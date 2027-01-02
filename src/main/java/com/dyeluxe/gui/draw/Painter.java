package com.dyeluxe.gui.draw;

import com.dyeluxe.gui.draw.RoundedShapes.Corners;
import com.dyeluxe.gui.layout.WindowLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayDeque;

public final class Painter {
	public static final int TEXT_HEIGHT = 8;
	private static final int THICKEST_LINE = 2;
	private static final int SLIDE_DISTANCE = 4;
	private static final int MOST_SLIDES_INSIDE_EACH_OTHER = 8;
	private static final int RGB_ONLY = 0xFFFFFF;

	private static final double INVISIBLE = 0.004;

	private record Clip(ScreenRectangle onScreen, ScreenRectangle scissor) {
		private Clip inside(Clip outer) {
			return new Clip(overlap(onScreen, outer.onScreen), overlap(scissor, outer.scissor));
		}

		private static ScreenRectangle overlap(ScreenRectangle first, ScreenRectangle second) {
			ScreenRectangle both = first.intersection(second);
			return both == null ? ScreenRectangle.empty() : both;
		}
	}

	private final Font font;
	private final WindowLayout window;
	private final double[] fadesBefore = new double[MOST_SLIDES_INSIDE_EACH_OTHER];

	private GuiGraphicsExtractor graphics;
	private double fade = 1;
	private int slides;
	private final ArrayDeque<Clip> clips = new ArrayDeque<>();

	public Painter(Font font, WindowLayout window) {
		this.font = font;
		this.window = window;
	}

	public void begin(GuiGraphicsExtractor newGraphics) {
		graphics = newGraphics;
		fade = 1;
		slides = 0;
		clips.clear();
	}

	public GuiGraphicsExtractor graphics() {
		return graphics;
	}

	public Font font() {
		return font;
	}

	public WindowLayout window() {
		return window;
	}

	public int onePixel() {
		return window.onePixel();
	}

	public int line() {
		return Math.min(onePixel(), THICKEST_LINE);
	}

	public int pixels(double units) {
		return window.pixels(units);
	}

	public double fade() {
		return fade;
	}

	public void setFade(double now) {
		fade = now;
	}

	public static boolean visible(double shown) {
		return shown > INVISIBLE;
	}

	public boolean beginSlideIn(double shown) {
		if (!visible(shown)) return false;
		fadesBefore[slides++] = fade;
		graphics.pose().pushMatrix();
		if (shown < 1) {
			fade *= shown;
			graphics.pose().translate(0, Math.round(pixels(SLIDE_DISTANCE) * (1 - shown)));
		}
		return true;
	}

	public void endSlideIn() {
		graphics.pose().popMatrix();
		fade = fadesBefore[--slides];
	}

	public int faded(int colour) {
		if (fade >= 1) return colour;
		int opacity = (int) Math.round(ARGB.alpha(colour) * Math.max(0, fade));
		return ARGB.color(opacity, colour & RGB_ONLY);
	}

	public void clip(int left, int top, int right, int bottom) {
		int step = Math.max(1, (int) Math.round(window.guiScale()));
		int guiLeft = Math.floorDiv(left, step);
		int guiTop = Math.floorDiv(top, step);
		int guiRight = Math.ceilDiv(right, step);
		int guiBottom = Math.ceilDiv(bottom, step);
		ScreenRectangle onScreen = new ScreenRectangle(guiLeft, guiTop, guiRight - guiLeft, guiBottom - guiTop);
		ScreenRectangle scissor = new ScreenRectangle(guiLeft * step, guiTop * step, onScreen.width() * step, onScreen.height() * step)
				.transformAxisAligned(graphics.pose());
		Clip clip = new Clip(onScreen, scissor);
		clips.push(clips.isEmpty() ? clip : clip.inside(clips.peek()));
		graphics.enableScissor(guiLeft * step, guiTop * step, guiRight * step, guiBottom * step);
	}

	public void clipInside(int left, int top, int right, int bottom) {
		int step = Math.max(1, (int) Math.round(window.guiScale()));
		clip(left, top + step - 1, right, bottom - step + 1);
	}

	public ScreenRectangle clipped() {
		return clips.isEmpty() ? null : clips.peek().onScreen();
	}

	private ScreenRectangle scissor() {
		return clips.isEmpty() ? null : clips.peek().scissor();
	}

	public void unclip() {
		graphics.disableScissor();
		clips.pop();
	}

	public int width(Label label) {
		return label.width(this);
	}

	public int width(Component text) {
		return font.width(text) * onePixel();
	}

	public int width(String text) {
		return font.width(text) * onePixel();
	}

	public void text(Label label, int left, int top, int colour, boolean shadow) {
		text(label.text(), left, top, colour, shadow);
	}

	public void text(Component text, int left, int top, int colour, boolean shadow) {
		scaledText(text.getVisualOrderText(), left, top, onePixel(), colour, shadow);
	}

	public void text(FormattedCharSequence text, int left, int top, int colour, boolean shadow) {
		scaledText(text, left, top, onePixel(), colour, shadow);
	}

	public void scaledText(Component text, int left, int top, int scale, int colour, boolean shadow) {
		scaledText(text.getVisualOrderText(), left, top, scale, colour, shadow);
	}

	public void scaledText(FormattedCharSequence text, int left, int top, int scale, int colour, boolean shadow) {
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(left, top);
		pose.scale(scale, scale);
		graphics.text(font, text, 0, 0, faded(colour), shadow);
		pose.popMatrix();
	}

	public void fill(int left, int top, int right, int bottom, int colour) {
		graphics.fill(left, top, right, bottom, faded(colour));
	}

	public void gradient(int left, int top, int right, int bottom, int topColour, int bottomColour) {
		graphics.fillGradient(left, top, right, bottom, faded(topColour), faded(bottomColour));
	}

	public void round(int left, int top, int right, int bottom, double radius, int colour) {
		RoundedShapes.fill(graphics, scissor(), left, top, right, bottom, radius, Corners.ALL, faded(colour));
	}

	public void roundTop(int left, int top, int right, int bottom, double radius, int colour) {
		RoundedShapes.fill(graphics, scissor(), left, top, right, bottom, radius, Corners.TOP, faded(colour));
	}

	public void roundBottom(int left, int top, int right, int bottom, double radius, int colour) {
		RoundedShapes.fill(graphics, scissor(), left, top, right, bottom, radius, Corners.BOTTOM, faded(colour));
	}

	public void roundSlice(int left, int top, int right, int bottom, double radius, int sliceLeft, int sliceRight, int colour) {
		RoundedShapes.fillSlice(graphics, scissor(), left, top, right, bottom, radius, sliceLeft, sliceRight, faded(colour));
	}

	public void framed(int left, int top, int right, int bottom, double radius, int edge, int inside) {
		int line = line();
		round(left, top, right, bottom, radius, edge);
		round(left + line, top + line, right - line, bottom - line, Math.max(0, radius - line), inside);
	}
}
