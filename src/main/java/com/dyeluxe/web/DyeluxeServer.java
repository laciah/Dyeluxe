package com.dyeluxe.web;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class DyeluxeServer {
	public static final URI BADGES = URI.create("https://builds.laceholic.com/v2/badges");
	public static final Duration LONGEST_WAIT = Duration.ofSeconds(20);
	public static final Duration RECONNECT_WAIT = Duration.ofMinutes(1);

	private static final String SENDER = "Dyeluxe";
	private static volatile boolean connected;

	private DyeluxeServer() {}

	public static boolean connected() {
		return connected;
	}

	public static void setConnected(boolean on) {
		connected = on;
	}

	public static String get(URI address, Duration longestWait) throws IOException, InterruptedException {
		return ask(address, HttpResponse.BodyHandlers.ofString(), longestWait);
	}

	public static byte[] getBytes(URI address, Duration longestWait) throws IOException, InterruptedException {
		return ask(address, HttpResponse.BodyHandlers.ofByteArray(), longestWait);
	}

	private static <Body> Body ask(URI address, HttpResponse.BodyHandler<Body> reader, Duration longestWait)
			throws IOException, InterruptedException {
		if (!connected) throw new IOException("the Dyeluxe server is turned off");
		HttpRequest request = HttpRequest.newBuilder(address).header("User-Agent", SENDER).GET().build();
		return Download.of(request, reader, longestWait);
	}
}
