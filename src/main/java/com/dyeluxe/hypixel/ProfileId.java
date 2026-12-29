package com.dyeluxe.hypixel;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ProfileId {
	private static final String ID = "[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}";
	private static final Pattern WHOLE_ID = Pattern.compile(ID);
	private static final Pattern CHAT_LINE = Pattern.compile("Profile ID: (?<id>" + ID + ")");

	private ProfileId() {}

	public static boolean isValid(String text) {
		return WHOLE_ID.matcher(text).matches();
	}

	public static String fromChat(String plain) {
		Matcher line = CHAT_LINE.matcher(plain.strip());
		return line.matches() ? line.group("id") : null;
	}
}
