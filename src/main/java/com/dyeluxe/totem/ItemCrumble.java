package com.dyeluxe.totem;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.effect.ItemBreak;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

final class ItemCrumble {
	private static final double NANOS_PER_TICK = TimeUnit.MILLISECONDS.toNanos(50);
	private static final float SOUND_VOLUME = 0.8f;
	private static final float LOWEST_PITCH = 0.8f;
	private static final float RANDOM_PITCH = 0.4f;

	private volatile long startedAt;
	private List<ItemBreak.BrokenPiece> crumbs = List.of();

	void reset() {
		startedAt = 0;
	}

	void start(ItemRow row, float offsetX, float offsetY) {
		if (startedAt != 0) return;
		startedAt = System.nanoTime();
		Random random = new Random();
		crumbs = breakDeleted(row, offsetX, offsetY, random);
		float pitch = LOWEST_PITCH + random.nextFloat() * RANDOM_PITCH;
		SoundInstance sound = SimpleSoundInstance.forUI(SoundEvents.ITEM_BREAK.value(), pitch, SOUND_VOLUME);
		Minecraft.getInstance().getSoundManager().play(sound);
	}

	private static List<ItemBreak.BrokenPiece> breakDeleted(ItemRow row, float offsetX, float offsetY, Random random) {
		Minecraft client = Minecraft.getInstance();
		TotemView view = new TotemView();
		view.moveTo(TotemCurve.PEAK);
		float shrink = row.shrink(view.aspect());
		List<ItemBreak.BrokenPiece> made = new ArrayList<>();
		for (ItemRow.Spot spot : row.spots()) {
			if (!spot.deleted()) continue;
			try {
				ItemStackRenderState look = ItemLook.of(client, spot.stack());
				float size = shrink * ItemLook.size(look, spot.stack());
				float startX = spot.middle() * shrink / view.depth() + view.swayX(size * offsetX);
				float startY = view.swayY(-size * offsetY);
				ItemBreak.burst(made, spot.stack(), look, startX, startY, size * view.scale(), random);
			} catch (Exception error) {
				Dyeluxe.LOGGER.warn("[Dyeluxe] Could not break {}", spot.stack(), error);
			}
		}
		return made;
	}

	void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		long started = startedAt;
		if (started == 0) return;
		double ticks = (System.nanoTime() - started) / NANOS_PER_TICK;
		if (ticks > ItemBreak.LIFE) return;
		graphics.pose().pushMatrix();
		graphics.pose().translate(graphics.guiWidth() / 2f, graphics.guiHeight() / 2f);
		graphics.pose().scale(graphics.guiHeight());
		ItemBreak.draw(graphics, crumbs, ticks);
		graphics.pose().popMatrix();
	}
}
