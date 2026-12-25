package com.dyeluxe.config;

import java.util.Properties;
import java.util.function.Function;

final class SavedValue<Value> {
	private final String key;
	private final Value forNewPlayers;
	private final Value forCurrentPlayers;
	private final Function<String, Value> reader;
	private final Function<Value, String> writer;
	private Value value;

	SavedValue(String key, Value forNewPlayers, Value forCurrentPlayers,
			Function<String, Value> reader, Function<Value, String> writer) {
		this.key = key;
		this.forNewPlayers = forNewPlayers;
		this.forCurrentPlayers = forCurrentPlayers;
		this.reader = reader;
		this.writer = writer;
		value = forNewPlayers;
	}

	Value get() {
		return value;
	}

	void set(Value now) {
		value = now;
	}

	void start(boolean playedBefore) {
		value = playedBefore ? forCurrentPlayers : forNewPlayers;
	}

	void readFrom(Properties saved) {
		String text = saved.getProperty(key);
		value = text == null ? forCurrentPlayers : reader.apply(text);
	}

	void writeTo(Properties saved) {
		saved.setProperty(key, writer.apply(value));
	}
}
