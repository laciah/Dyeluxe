package com.dyeluxe.pirate;

import com.dyeluxe.chat.ChatText;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;

public final class HeldDropLines {
	private static final long LONGEST_HOLD = TimeUnit.SECONDS.toNanos(12);
	private static final long LONGEST_HOLD_WITHOUT_DROP = TimeUnit.SECONDS.toNanos(1);
	private static final ArrayDeque<HeldLine> LINES = new ArrayDeque<>();

	private record HeldLine(Component message, boolean isDrop, long droppedAt) {}

	private HeldDropLines() {}

	public static void init() {
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(LINES::clear));
		ClientTickEvents.END_CLIENT_TICK.register(HeldDropLines::tick);
	}

	public static void hold(Component message, boolean isDrop, long arrivedAt) {
		boolean resultOfLastDrop = !isDrop && !LINES.isEmpty();
		long droppedAt = resultOfLastDrop ? LINES.getLast().droppedAt() : arrivedAt;
		LINES.add(new HeldLine(message, isDrop, droppedAt));
	}

	private static void tick(Minecraft client) {
		if (client.player == null) return;
		while (!LINES.isEmpty() && canShow(LINES.getFirst())) ChatText.send(LINES.removeFirst().message());
	}

	private static boolean canShow(HeldLine line) {
		boolean dropIsWaiting = LINES.stream().anyMatch(HeldLine::isDrop);
		long longestHold = dropIsWaiting ? LONGEST_HOLD : LONGEST_HOLD_WITHOUT_DROP;
		boolean waitedTooLong = System.nanoTime() - line.droppedAt() > longestHold;
		return waitedTooLong || PiratePopup.revealedSince(line.droppedAt());
	}
}
