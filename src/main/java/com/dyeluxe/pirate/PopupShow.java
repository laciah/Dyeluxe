package com.dyeluxe.pirate;

import com.dyeluxe.aura.Auras;
import com.dyeluxe.pirate.layer.PopupScene;
import com.dyeluxe.pirate.texture.PictureSet;
import com.dyeluxe.pirate.timeline.PopupClock;
import com.dyeluxe.screenshot.AutoScreenshot;
import com.dyeluxe.totem.PopMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.concurrent.TimeUnit;

final class PopupShow {
	private static final long LONGEST_WAIT = TimeUnit.SECONDS.toNanos(5);
	private static final double NANOS_PER_SECOND = 1e9;

	private enum Stage { WAITING, PLAYING, OVER }

	private final String dyeName;
	private final PopupScene scene;
	private final long askedAt = System.nanoTime();
	private volatile Stage stage = Stage.WAITING;
	private volatile long startedAt;
	private PopMode result;
	private boolean headReady;
	private boolean auraPending;
	private boolean screenshotPending = true;

	PopupShow(String dyeName, int dyeColour, boolean aura, PopMode result, boolean lootshared) {
		this.dyeName = dyeName;
		this.result = result;
		auraPending = aura;
		scene = new PopupScene(dyeName, dyeColour, lootshared);
	}

	boolean isFor(String dyeName) {
		return dyeName.equals(this.dyeName);
	}

	void headIsReady() {
		headReady = true;
	}

	void startIfReady(PictureSet pictures) {
		if (stage != Stage.WAITING || !headReady || pictures == null) return;
		startedAt = System.nanoTime();
		stage = Stage.PLAYING;
	}

	void stop() {
		stage = Stage.OVER;
	}

	boolean isBusy() {
		return stage == Stage.WAITING && System.nanoTime() - askedAt < LONGEST_WAIT || isPlaying() && seconds() < PopupClock.LENGTH;
	}

	boolean isPlaying() {
		return stage == Stage.PLAYING;
	}

	double seconds() {
		return (System.nanoTime() - startedAt) / NANOS_PER_SECOND;
	}

	boolean revealedSince(long time) {
		return isPlaying() && startedAt >= time && seconds() >= PopupClock.REVEAL;
	}

	boolean changeResultLate(PopMode lateResult) {
		if (result != PopMode.NONE) return false;
		if (stage != Stage.WAITING && !(isPlaying() && PopupClock.canStillChangeResult(seconds()))) return false;
		result = lateResult;
		return true;
	}

	void tick(Minecraft client) {
		if (!isPlaying()) return;
		if (screenshotPending && seconds() >= PopupClock.screenshotAt(result == PopMode.DELETED)) {
			screenshotPending = false;
			AutoScreenshot.take(dyeName);
		}
		if (auraPending && client.player != null && seconds() >= PopupClock.AURA) {
			auraPending = false;
			Auras.start(dyeName);
		}
	}

	void draw(GuiGraphicsExtractor graphics, PictureSet pictures) {
		if (!isPlaying()) return;
		double seconds = seconds();
		if (pictures == null || PopupClock.isOver(seconds, result == PopMode.DELETED)) {
			stop();
			return;
		}
		HeldChat.release(true);
		scene.draw(graphics, pictures, seconds, result);
	}
}
