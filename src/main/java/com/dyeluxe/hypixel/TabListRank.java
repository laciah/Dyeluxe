package com.dyeluxe.hypixel;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.chat.ChatText;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.PlayerTeam;

import java.lang.ref.WeakReference;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

public final class TabListRank {
	private static final int TRIES = 60;
	private static final int MILLIS_BETWEEN_TRIES = 500;
	private static final Executor BEFORE_NEXT_TRY = CompletableFuture.delayedExecutor(MILLIS_BETWEEN_TRIES, TimeUnit.MILLISECONDS);

	private static WeakReference<Object> session = new WeakReference<>(null);

	private TabListRank() {}

	static void init() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			Connection connection = handler.getConnection();
			if (firstJoin(connection)) client.execute(() -> read(connection, 1));
		});
	}

	static boolean firstJoin(Object connection) {
		if (session.get() == connection) return false;
		session = new WeakReference<>(connection);
		PlayerRank.giveBackBorrowed();
		return Hypixel.here() && !PlayerRank.isChecked();
	}

	private static void read(Connection connection, int attempt) {
		if (session.get() != connection || !connection.isConnected()) return;
		if (learned()) return;
		Minecraft client = Minecraft.getInstance();
		if (attempt < TRIES) {
			BEFORE_NEXT_TRY.execute(() -> client.execute(() -> read(connection, attempt + 1)));
			return;
		}
		Dyeluxe.LOGGER.info("[Dyeluxe] No rank found after joining");
		if (PlayerRank.isLearned() || client.player == null) return;
		ChatText.send(ChatText.prefix().append(Component.literal("Rank not found!")));
	}

	private static boolean learned() {
		try {
			Component entry = entry();
			return entry != null && PlayerRank.learn(entry, "tab list");
		} catch (Exception error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Could not read rank from tab list", error);
			return false;
		}
	}

	public static Component entry() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.getConnection() == null) return null;
		PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID());
		if (info == null) return null;
		Component shown = info.getTabListDisplayName();
		if (shown != null) return shown;
		PlayerTeam team = info.getTeam();
		return team == null ? null : PlayerTeam.formatNameForTeam(team, Component.literal(client.getUser().getName()));
	}
}
