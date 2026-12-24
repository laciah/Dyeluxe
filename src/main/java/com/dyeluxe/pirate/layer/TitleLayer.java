package com.dyeluxe.pirate.layer;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.pirate.timeline.PopupClock;
import com.dyeluxe.pirate.timeline.StageMotion;
import com.dyeluxe.pirate.timeline.TimeSpan;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2fStack;

import java.util.Locale;

import static com.dyeluxe.render.Easing.easeInOut;
import static com.dyeluxe.render.Easing.easeOut;
import static com.dyeluxe.render.Easing.progress;

final class TitleLayer {
	private static final int GOLD = 0xFFAA00;
	private static final double FAINTEST = .02;
	private static final double FOUND_START_SIZE = .85;
	private static final double FOUND_BIGGEST_SIZE = 1.25;
	private static final double NAME_START_SIZE = .9;
	private static final double NAME_BIGGEST_SIZE = 1.15;
	private static final int SOLID = 255;

	private static final double FOUND_SIZE = 6;
	private static final int FOUND_Y = 151;
	private static final int FOUND_TEXT_TOP = -21;
	private static final TimeSpan FOUND_GROWS = new TimeSpan(1.72, 1.86);
	private static final TimeSpan FOUND_SHRINKS_BACK = new TimeSpan(1.86, 1.95);
	private static final TimeSpan FOUND_FADES_IN = new TimeSpan(1.72, 1.8);

	private static final double NAME_SIZE = 7;
	private static final int NAME_Y = 215;
	private static final int NAME_TEXT_TOP = -25;
	private static final TimeSpan NAME_GROWS = new TimeSpan(PopupClock.REVEAL, PopupClock.REVEAL + .14);
	private static final TimeSpan NAME_SHRINKS_BACK = new TimeSpan(NAME_GROWS.end(), PopupClock.REVEAL + .27);
	private static final TimeSpan NAME_FADES_IN = new TimeSpan(PopupClock.REVEAL, PopupClock.REVEAL + .08);

	private static final double GHOST_SIZE = 18.5;
	private static final TimeSpan GHOST = new TimeSpan(1.88, 4.8);
	private static final double GHOST_IN_MIDDLE_AT = 3.0;
	private static final double GHOST_SPEED = 100;
	private static final double GHOST_TOP = 10 - 3.5 * GHOST_SIZE;

	private final Component name;
	private final Component timesTwo;
	private final Component found;
	private final int nameColour;
	private final int foundColour;

	TitleLayer(String dyeName, int dyeColour, boolean lootshared) {
		name = bold(DyeLooks.shortName(dyeName).toUpperCase(Locale.ROOT) + " DYE");
		timesTwo = bold(" x2");
		found = Component.literal(lootshared ? "YOU LOOTSHARED" : "YOU FOUND");
		nameColour = ChatText.textColor(dyeColour);
		foundColour = lootshared ? GOLD : PopupFrame.WHITE;
	}

	private static Component bold(String text) {
		return Component.literal(text).withStyle(ChatFormatting.BOLD);
	}

	double timesTwoHalfWidth() {
		return halfWidth(timesTwo);
	}

	private static double halfWidth(Component text) {
		return font().width(text) * NAME_SIZE / 2;
	}

	void drawGhost(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.ghostTime;
		if (!GHOST.contains(time)) return;
		double ghostX = GHOST_SPEED * (time - GHOST_IN_MIDDLE_AT);
		double opacity = frame.fade * StageMotion.ghostStrength(time);
		draw(graphics, name, ghostX, GHOST_TOP, GHOST_SIZE, frame.lightColour, false, opacity);
	}

	void drawFound(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.textTime;
		if (time <= FOUND_GROWS.start()) return;
		double opacity = frame.fade * FOUND_FADES_IN.progress(time);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(0, FOUND_Y);
		float size = (float) popSize(time, FOUND_GROWS, FOUND_SHRINKS_BACK, FOUND_START_SIZE, FOUND_BIGGEST_SIZE);
		pose.scale(size, size);
		draw(graphics, found, 0, FOUND_TEXT_TOP, FOUND_SIZE, foundColour, true, opacity);
		pose.popMatrix();
	}

	void drawName(GuiGraphicsExtractor graphics, PopupFrame frame) {
		double time = frame.seconds;
		if (time <= PopupClock.REVEAL) return;
		double opacity = frame.fade * NAME_FADES_IN.progress(time);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(0, NAME_Y);
		float size = (float) popSize(time, NAME_GROWS, NAME_SHRINKS_BACK, NAME_START_SIZE, NAME_BIGGEST_SIZE);
		pose.scale(size, size);
		if (frame.twoCards) {
			draw(graphics, name, -timesTwoHalfWidth(), NAME_TEXT_TOP, NAME_SIZE, nameColour, true, opacity);
			draw(graphics, timesTwo, halfWidth(name), NAME_TEXT_TOP, NAME_SIZE, GOLD, true, opacity);
		} else {
			draw(graphics, name, 0, NAME_TEXT_TOP, NAME_SIZE, nameColour, true, opacity);
		}
		pose.popMatrix();
	}

	private static double popSize(double time, TimeSpan growing, TimeSpan shrinkingBack,
			double startSize, double biggestSize) {
		if (time < growing.end()) return startSize + (biggestSize - startSize) * easeOut(growing.progress(time));
		return biggestSize + (1 - biggestSize) * easeInOut(shrinkingBack.progress(time));
	}

	private static void draw(GuiGraphicsExtractor graphics, Component text, double centreX, double top,
			double size, int rgb, boolean shadow, double opacity) {
		if (opacity < FAINTEST) return;
		Font font = font();
		int colour = ARGB.color((int) Math.round(Math.min(1, opacity) * SOLID), rgb);
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate((float) centreX, (float) top);
		pose.scale((float) size, (float) size);
		pose.translate(-(font.width(text) - 1) / 2f, 0);
		graphics.text(font, text, 0, 0, colour, shadow);
		pose.popMatrix();
	}

	private static Font font() {
		return Minecraft.getInstance().font;
	}
}
