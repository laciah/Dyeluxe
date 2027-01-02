package com.dyeluxe.badge;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.badge.upload.UploadedBadges;
import com.dyeluxe.web.DyeluxeServer;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public final class BadgeOwners {
	private static final Duration BETWEEN_DOWNLOADS = Duration.ofMinutes(5);
	private static final String PICTURE_LIST = "pictures";
	private static final int TRIES_BEFORE_GIVING_UP = 3;
	private static final Semaphore WAKE_UP = new Semaphore(0);

	private static volatile Map<UUID, Badge> owners = Map.of();
	private static Map<String, Badge> uploaded = Map.of();
	private static int connection;
	private static int failuresInARow;

	private BadgeOwners() {}

	public static void init() {
		keepUpdated(DyeluxeServer.BADGES, DyeluxeServer.RECONNECT_WAIT);
	}

	public static void connectionChanged() {
		forget();
		WAKE_UP.release();
	}

	public static synchronized boolean unreachable() {
		return failuresInARow >= TRIES_BEFORE_GIVING_UP;
	}

	static Map<UUID, Badge> all() {
		return owners;
	}

	static Badge badgeOf(UUID player) {
		return owners.get(player);
	}

	static Thread keepUpdated(URI address, Duration reconnectWait) {
		return Thread.ofPlatform().daemon().name("Dyeluxe badges").start(() -> {
			try {
				while (true) {
					boolean reached = update(address, DyeluxeServer.LONGEST_WAIT);
					Duration rest = reached ? BETWEEN_DOWNLOADS : reconnectWait;
					WAKE_UP.tryAcquire(rest.toMillis(), TimeUnit.MILLISECONDS);
					WAKE_UP.drainPermits();
				}
			} catch (InterruptedException stopped) {
				Thread.currentThread().interrupt();
			}
		});
	}

	static boolean update(URI address, Duration longestWait) throws InterruptedException {
		if (!DyeluxeServer.connected()) return true;
		int startedOn = currentConnection();
		try {
			String list = DyeluxeServer.get(address, longestWait);
			keep(BadgeListReader.read(list, uploaded), startedOn);
			reached();
			updateUploaded(address.resolve(PICTURE_LIST), BadgeListReader.uploadedNames(list), longestWait);
			keep(BadgeListReader.read(list, uploaded), startedOn);
			return true;
		} catch (IOException | RuntimeException error) {
			if (!DyeluxeServer.connected()) return true;
			if (failedAgain(startedOn) == 1) Dyeluxe.LOGGER.warn("[Dyeluxe] Could not reach the badge list, trying again every minute: {}", error.getMessage());
			return false;
		}
	}

	private static void updateUploaded(URI pictureList, Set<String> names, Duration longestWait) throws InterruptedException {
		try {
			uploaded = names.isEmpty() ? Map.of() : UploadedBadges.download(pictureList, names, longestWait);
		} catch (IOException error) {
			if (DyeluxeServer.connected()) Dyeluxe.LOGGER.warn("[Dyeluxe] Could not get the badge pictures: {}", error.getMessage());
		}
	}

	private static synchronized int currentConnection() {
		return connection;
	}

	private static synchronized void keep(Map<UUID, Badge> downloaded, int startedOn) {
		if (startedOn == connection) owners = downloaded;
	}

	private static synchronized void reached() {
		failuresInARow = 0;
	}

	private static synchronized int failedAgain(int startedOn) {
		if (startedOn == connection) failuresInARow++;
		return failuresInARow;
	}

	private static synchronized void forget() {
		connection++;
		failuresInARow = 0;
		owners = Map.of();
	}
}
