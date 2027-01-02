package com.dyeluxe.online;

import com.dyeluxe.badge.BadgeOwners;
import com.dyeluxe.config.Settings;
import com.dyeluxe.web.DyeluxeServer;

public final class ServerConnection {
	private ServerConnection() {}

	public static void init() {
		DyeluxeServer.setConnected(Settings.dyeluxeServer());
		BadgeOwners.init();
		ServerNotices.init();
	}

	public static void set(boolean on) {
		Settings.setDyeluxeServer(on);
		DyeluxeServer.setConnected(on);
		BadgeOwners.connectionChanged();
		ServerNotices.forget();
	}
}
