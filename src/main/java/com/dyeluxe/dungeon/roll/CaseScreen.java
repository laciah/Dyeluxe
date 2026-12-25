package com.dyeluxe.dungeon.roll;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.dungeon.chest.CaseOpening;
import com.dyeluxe.dungeon.chest.ChestContents;
import com.dyeluxe.dungeon.chest.ChestContents.Winner;
import com.dyeluxe.dungeon.loot.ChestKind;
import com.dyeluxe.dungeon.loot.Floor;
import com.dyeluxe.dungeon.loot.LootPool;
import com.dyeluxe.dungeon.sound.RollSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

public final class CaseScreen extends Screen {
	private static final double GIVE_UP_AFTER = 1.5;
	private static final double LAST_ITEM_LATE_BY = .25;
	private static final double SECONDS_PER_NANO = 1e-9;

	private final ContainerScreen chest;
	private final ChestContents contents;
	private final ChestKind kind;
	private final long shownAt = System.nanoTime();
	private final RollClock clock = new RollClock();
	private final CompletableFuture<float[]> tickSound = RollSound.mixTick();
	private long buttonSeenAt;
	private Set<String> rolledLoot;
	private CaseRoll roll;
	private RollSound sound;
	private boolean soundStarted;

	public CaseScreen(ContainerScreen chest, ChestKind kind) {
		super(Component.literal(kind.label() + " Case Opening"));
		this.chest = chest;
		this.kind = kind;
		contents = new ChestContents(chest.getMenu());
	}

	private static double secondsSince(long moment) {
		return (System.nanoTime() - moment) * SECONDS_PER_NANO;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		if (roll == null) return;
		double time = clock.nextFrame(System.nanoTime());
		if (clock.running() && !soundStarted) startSound();
		if (time < RollTimeline.END && RollPipelines.work()) RollPainter.draw(graphics, roll, time);
	}

	@Override
	public void tick() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.player.containerMenu != chest.getMenu()) {
			client.gui.setScreen(null);
			return;
		}
		try {
			readItems();
			if (roll == null) showChestIfNothingToRoll();
			else if (clock.time() >= RollTimeline.END) showChest();
		} catch (RuntimeException error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Could not play the case opening", error);
			showChest();
		}
	}

	public void onItemsChanged() {
		try {
			readItems();
		} catch (RuntimeException error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Could not read the reward chest", error);
		}
	}

	private void readItems() {
		if (!contents.hasOpenButton() || !tickSound.isDone() || !RollPipelines.work()) return;
		if (clock.time() > RollTimeline.WINNER_DECIDED_BY) return;
		Set<String> loot = contents.lootNames();
		if (roll != null && loot.equals(rolledLoot)) return;
		Floor floor = contents.floor(kind);
		LootPool pool = floor == null ? null : floor.pool(kind);
		Winner winner = pool == null ? null : contents.winner(pool);
		if (winner == null) return;
		rolledLoot = loot;
		if (roll == null) startRoll(pool, winner);
		else roll.landOn(winner);
	}

	private void startRoll(LootPool pool, Winner winner) {
		roll = CaseRoll.of(pool, winner, ThreadLocalRandom.current());
		sound = new RollSound(tickSound, ClackRhythm.TIMES, clock::time);
	}

	private void showChestIfNothingToRoll() {
		boolean soundLoading = !tickSound.isDone();
		boolean nothingToRoll = !soundLoading && buttonsAreLate();
		if (nothingToRoll || !RollPipelines.work() || secondsSince(shownAt) > GIVE_UP_AFTER) showChest();
	}

	private void startSound() {
		soundStarted = true;
		sound.play();
	}

	private boolean buttonsAreLate() {
		if (buttonSeenAt == 0 && (contents.hasOpenButton() || contents.hasCloseButton())) buttonSeenAt = System.nanoTime();
		return buttonSeenAt != 0 && secondsSince(buttonSeenAt) > LAST_ITEM_LATE_BY;
	}

	private void showChest() {
		CaseOpening.show(chest);
	}

	@Override
	public void added() {
		onItemsChanged();
	}

	@Override
	public void removed() {
		boolean skipped = soundStarted && clock.time() < RollTimeline.END;
		if (skipped) sound.stop();
	}

	@Override
	public void onClose() {
		showChest();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}
}
