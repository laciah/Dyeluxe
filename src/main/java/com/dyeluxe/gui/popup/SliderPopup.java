package com.dyeluxe.gui.popup;

import com.dyeluxe.gui.draw.Accent;
import com.dyeluxe.gui.draw.Label;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.gui.layout.HitBox;
import com.dyeluxe.gui.layout.Pointer;
import com.dyeluxe.gui.motion.FrameClock;
import com.dyeluxe.gui.widget.SliderPainter;
import com.dyeluxe.gui.widget.SliderValue;
import com.dyeluxe.render.Easing;
import net.minecraft.client.input.KeyEvent;

public final class SliderPopup implements Popup {
	private static final int WIDTH = 150;
	private static final int HEIGHT = 24;
	private static final int CORNER = 4;
	private static final int SIDE_PADDING = 8;
	private static final int SLIDER_WIDTH = 102;
	private static final int UNDER_POINTER = 8;
	private static final int SCREEN_GAP = 4;
	private static final double OPENING_SPEED = 18;
	private static final double CLOSING_SPEED = 30;
	private static final double TOO_FAINT = 0.02;

	private final Painter draw;
	private final Pointer pointer;
	private final FrameClock clock;
	private final OpenPopup openPopup;
	private final SliderPainter painter;
	private final SliderValue value;
	private final HitBox card = new HitBox();
	private final HitBox slider = new HitBox();
	private double openedAtX;
	private double openedAtY;
	private double shown;

	public SliderPopup(Painter draw, Pointer pointer, FrameClock clock, Accent accent, OpenPopup openPopup, SliderValue value) {
		this.draw = draw;
		this.pointer = pointer;
		this.clock = clock;
		this.openPopup = openPopup;
		this.value = value;
		painter = new SliderPainter(draw, accent);
	}

	public void open() {
		openedAtX = pointer.mouseX();
		openedAtY = pointer.mouseY();
		shown = 0;
		openPopup.open(this);
	}

	@Override
	public boolean contains(Pointer at) {
		return at.in(card);
	}

	@Override
	public void draw() {
		shown += (1 - shown) * Easing.follow(clock.seconds(), OPENING_SPEED);
		if (value.isHeld()) pull();
		drawFaded();
	}

	@Override
	public boolean drawClosing() {
		shown -= shown * Easing.follow(clock.seconds(), CLOSING_SPEED);
		if (shown < TOO_FAINT) return false;
		drawFaded();
		return true;
	}

	private void drawFaded() {
		draw.graphics().nextStratum();
		draw.setFade(shown);
		place();
		draw.framed(card.left(), card.top(), card.right(), card.bottom(), draw.pixels(CORNER), Palette.PANEL_LINE, Palette.PANEL);
		painter.draw(slider, value.percent());
		Label number = value.number();
		int numberLeft = card.right() - draw.pixels(SIDE_PADDING) - draw.width(number);
		int numberTop = card.top() + draw.pixels((HEIGHT - Painter.TEXT_HEIGHT) / 2);
		draw.text(number, numberLeft, numberTop, Palette.ROW_TEXT, true);
		draw.setFade(1);
	}

	private void place() {
		int width = draw.pixels(WIDTH);
		int height = draw.pixels(HEIGHT);
		int left = insideScreen(openedAtX - width / 2.0, width, draw.window().screenWidth());
		int top = insideScreen(openedAtY + draw.pixels(UNDER_POINTER), height, draw.window().screenHeight());
		card.set(left, top, left + width, top + height);
		int sliderLeft = left + draw.pixels(SIDE_PADDING);
		slider.set(sliderLeft, top, sliderLeft + draw.pixels(SLIDER_WIDTH), top + height);
	}

	private int insideScreen(double wanted, int size, int screenSize) {
		int gap = draw.pixels(SCREEN_GAP);
		return (int) Math.max(gap, Math.min(screenSize - gap - size, wanted));
	}

	@Override
	public void click(boolean select) {
		if (pointer.in(slider)) pull();
	}

	private void pull() {
		value.move(painter.percentAt(pointer.mouseX(), slider));
	}

	@Override
	public void letGo() {
		if (value.isHeld()) pull();
		value.letGo();
	}

	@Override
	public boolean scroll(double amount) {
		return true;
	}

	@Override
	public void keyPressed(KeyEvent event) {
		if (event.isEscape()) openPopup.close();
	}
}
