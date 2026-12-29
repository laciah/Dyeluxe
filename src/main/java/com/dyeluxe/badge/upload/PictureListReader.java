package com.dyeluxe.badge.upload;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

final class PictureListReader {
	private static final Pattern NAME = Pattern.compile("[a-z0-9_]{1,24}");
	private static final int MOST_PICTURES = 50;

	private PictureListReader() {}

	static Map<String, UploadedPicture> read(String json) throws IOException {
		JsonObject list = object(json);
		if (list.size() > MOST_PICTURES) throw new IOException("picture list is too long");
		Map<String, UploadedPicture> pictures = new HashMap<>();
		for (Map.Entry<String, JsonElement> entry : list.entrySet()) {
			UploadedPicture picture = sharpestOf(entry.getValue());
			if (NAME.matcher(entry.getKey()).matches() && picture != null) pictures.put(entry.getKey(), picture);
		}
		return Map.copyOf(pictures);
	}

	private static JsonObject object(String json) throws IOException {
		try {
			JsonElement list = JsonParser.parseString(json);
			if (list.isJsonObject()) return list.getAsJsonObject();
		} catch (JsonParseException error) {
			throw new IOException("picture list is broken", error);
		}
		throw new IOException("picture list is not a list of pictures");
	}

	private static UploadedPicture sharpestOf(JsonElement value) {
		if (!value.isJsonObject()) return null;
		UploadedPicture big = pictureOf(value.getAsJsonObject().get("big"));
		return big != null ? big : pictureOf(value);
	}

	private static UploadedPicture pictureOf(JsonElement value) {
		if (!(value instanceof JsonObject details)) return null;
		if (!(details.get("file") instanceof JsonPrimitive file) || !file.isString()) return null;
		try {
			UploadedPicture picture = new UploadedPicture(file.getAsString(), number(details, "width"), number(details, "height"));
			return picture.isAllowed() ? picture : null;
		} catch (ArithmeticException | NumberFormatException notWhole) {
			return null;
		}
	}

	private static int number(JsonObject details, String name) {
		if (!(details.get(name) instanceof JsonPrimitive value) || !value.isNumber()) {
			throw new NumberFormatException(name + " is not a number");
		}
		return value.getAsBigDecimal().intValueExact();
	}
}
