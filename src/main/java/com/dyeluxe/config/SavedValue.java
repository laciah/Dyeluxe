package com.dyeluxe.config;

import java.util.Properties;
import java.util.function.Function;

final class SavedValue<Value> {
	private final String key;
	private final Value standard;
	private final Function<String, Value> reader;
	private final Function<Value, String> writer;
	private Value value;

	SavedValue(String key, Value standard, Function<String, Value> reader, Function<Value, String> writer) {
		this.key = key;
		this.standard = standard;
		this.reader = reader;
		this.writer = writer;
		value = standard;
	}

	Value get() {
		return value;
	}

	void set(Value now) {
		value = now;
	}

	void readFrom(Properties saved) {
		String text = saved.getProperty(key);
		value = text == null ? standard : reader.apply(text);
	}

	void writeTo(Properties saved) {
		saved.setProperty(key, writer.apply(value));
	}
}
