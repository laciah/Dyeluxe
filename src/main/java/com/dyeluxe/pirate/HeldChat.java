package com.dyeluxe.pirate;

import com.dyeluxe.chat.ChatText;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public final class HeldChat {
	private enum NextLine { NOTHING, ODDS, VINCENT, BLANK }

	private static final long LONGEST_HOLD = TimeUnit.SECONDS.toNanos(6);
	private static final long LINES_COME_WITHIN = TimeUnit.SECONDS.toNanos(1);
	private static final long BLANK_LINE_WAIT = TimeUnit.MILLISECONDS.toNanos(100);
	private static final Pattern ODDS = Pattern.compile(
			"An? [A-Za-z ]+ [\\d.,]+[kKmMbB]?/[\\d.,]+[kKmMbB]? \\([<>~]?[\\d.,]+%\\) chance!.*");
	private static final String VINCENT = "Talk to Vincent in the Artist";
	private static final String DELETED = "Tragically, this item was DELETED";
	private static final String DOUBLED = "Miraculously, this item was DOUBLED";

	private static final ArrayDeque<Component> DROP_LINES = new ArrayDeque<>();
	private static final ArrayDeque<Component> LINES_BEFORE_DROP = new ArrayDeque<>();

	private static NextLine nextLine = NextLine.NOTHING;
	private static boolean needsBlankAbove;
	private static long dropHeldAt;
	private static long lastLineHeldAt;
	private static long lineBeforeDropHeldAt;
	private static Component waitingBlankLine;
	private static long blankLineHeldAt;
	private static boolean lastShownWasBlank;

	private HeldChat() {}

	public static void init() {
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(HeldChat::forget));
		ClientTickEvents.END_CLIENT_TICK.register(HeldChat::tick);
	}

	private static void forget() {
		DROP_LINES.clear();
		LINES_BEFORE_DROP.clear();
		waitingBlankLine = null;
		nextLine = NextLine.NOTHING;
		lastShownWasBlank = false;
	}

	private static void tick(Minecraft client) {
		if (client.player == null) return;
		boolean noDropCameAfterBlank = waitingBlankLine != null && passedSince(blankLineHeldAt) > BLANK_LINE_WAIT;
		if (noDropCameAfterBlank) showWaitingBlankLine();
		release(false);
		if (noDropCameInTime()) showAll(LINES_BEFORE_DROP);
	}

	private static long passedSince(long time) {
		return System.nanoTime() - time;
	}

	private static boolean noDropCameInTime() {
		return !LINES_BEFORE_DROP.isEmpty() && passedSince(lineBeforeDropHeldAt) > LINES_COME_WITHIN;
	}

	public static void holdDrop(Component message) {
		waitingBlankLine = null;
		if (!noDropCameInTime()) DROP_LINES.addAll(LINES_BEFORE_DROP);
		LINES_BEFORE_DROP.clear();
		holdLine(message);
		dropHeldAt = lastLineHeldAt;
		String plain = ChatText.plain(message);
		boolean allInOneMessage = plain.contains(VINCENT);
		nextLine = allInOneMessage ? NextLine.NOTHING : NextLine.ODDS;
		needsBlankAbove = !plain.startsWith("\n");
	}

	private static void holdLine(Component message) {
		DROP_LINES.add(message);
		lastLineHeldAt = System.nanoTime();
	}

	public static void holdLineBeforeDrop(Component message) {
		if (dropIsStillArriving()) {
			holdLine(message);
			return;
		}
		if (noDropCameInTime()) showAll(LINES_BEFORE_DROP);
		LINES_BEFORE_DROP.add(message);
		lineBeforeDropHeldAt = System.nanoTime();
	}

	public static boolean holdLineAfterDrop(Component message, String line) {
		if (nextLine == NextLine.NOTHING || !dropIsStillArriving()) return false;
		NextLine lineAfterThis = lineAfter(line);
		if (lineAfterThis == null) return false;
		nextLine = lineAfterThis;
		holdLine(message);
		return true;
	}

	private static NextLine lineAfter(String line) {
		if (nextLine == NextLine.BLANK) return null;
		if (nextLine == NextLine.ODDS && ODDS.matcher(line).matches()) return NextLine.VINCENT;
		if (line.startsWith(DELETED) || line.startsWith(DOUBLED)) return NextLine.VINCENT;
		if (line.startsWith(VINCENT)) return NextLine.BLANK;
		return null;
	}

	private static boolean dropIsStillArriving() {
		return !DROP_LINES.isEmpty() && passedSince(lastLineHeldAt) <= LINES_COME_WITHIN;
	}

	public static void stopExpectingLines() {
		nextLine = NextLine.NOTHING;
	}

	public static boolean holdBlankAfterDrop(Component message) {
		if (nextLine == NextLine.NOTHING || !dropIsStillArriving()) return false;
		stopExpectingLines();
		holdLine(message);
		return true;
	}

	public static void holdBlankBeforeDrop(Component message) {
		showWaitingBlankLine();
		waitingBlankLine = message;
		blankLineHeldAt = System.nanoTime();
	}

	public static void showWaitingBlankLine() {
		if (waitingBlankLine == null) return;
		Component line = waitingBlankLine;
		waitingBlankLine = null;
		show(line);
	}

	public static void rememberLastShown(String plain) {
		lastShownWasBlank = plain.isBlank() || plain.endsWith("\n");
	}

	static void release(boolean popupDrawing) {
		if (DROP_LINES.isEmpty() || Minecraft.getInstance().player == null) return;
		boolean waitedTooLong = !popupDrawing && passedSince(dropHeldAt) >= LONGEST_HOLD;
		if (!waitedTooLong && !PiratePopup.revealedSince(dropHeldAt)) return;
		if (needsBlankAbove && !lastShownWasBlank) ChatText.send(Component.literal(""));
		showAll(DROP_LINES);
		stopExpectingLines();
	}

	private static void showAll(ArrayDeque<Component> lines) {
		while (!lines.isEmpty()) show(lines.poll());
	}

	private static void show(Component line) {
		ChatText.send(line);
		rememberLastShown(ChatText.plain(line));
	}

	public static void releaseNow() {
		showAll(DROP_LINES);
		stopExpectingLines();
	}
}
