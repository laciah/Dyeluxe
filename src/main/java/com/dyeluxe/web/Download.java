package com.dyeluxe.web;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class Download {
	private static final int BIGGEST_ANSWER = 1024 * 1024;
	private static final int HTTP_OK = 200;
	private static final Duration CONNECT_WAIT = Duration.ofSeconds(10);
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(CONNECT_WAIT)
			.followRedirects(HttpClient.Redirect.NEVER)
			.build();

	private Download() {}

	public static <Body> Body of(HttpRequest request, HttpResponse.BodyHandler<Body> reader, Duration longestWait)
			throws IOException, InterruptedException {
		HttpResponse.BodyHandler<Body> limited = HttpResponse.BodyHandlers.limiting(reader, BIGGEST_ANSWER);
		HttpResponse<Body> response = waitFor(HTTP.sendAsync(request, limited), longestWait);
		if (response.statusCode() != HTTP_OK) throw new IOException("server answered HTTP " + response.statusCode());
		return response.body();
	}

	private static <Answer> Answer waitFor(CompletableFuture<Answer> answer, Duration longestWait)
			throws IOException, InterruptedException {
		try {
			return answer.get(longestWait.toMillis(), TimeUnit.MILLISECONDS);
		} catch (TimeoutException error) {
			throw new IOException("server took too long", error);
		} catch (ExecutionException error) {
			throw new IOException("server could not be reached", error.getCause());
		} finally {
			answer.cancel(true);
		}
	}
}
