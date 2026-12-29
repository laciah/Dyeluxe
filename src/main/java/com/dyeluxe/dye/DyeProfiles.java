package com.dyeluxe.dye;

import com.dyeluxe.hypixel.ProfileId;

import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DyeProfiles {
	private static final String LAST_PROFILE = "lastProfile";
	private static final String MENU_READ = "menuRead";
	private static final String DROPPED = "dropped.";
	private static final Pattern KEY = Pattern.compile("(?:(?<profile>[0-9a-f-]+)\\.)?(?<value>menuRead|dropped\\.(?<dye>.*))");
	private static final String NO_PROFILE_YET = "";

	private final Map<String, ProfileDyes> profiles = new TreeMap<>();
	private String last = NO_PROFILE_YET;

	ProfileDyes current() {
		return of(last);
	}

	private ProfileDyes of(String profile) {
		return profiles.computeIfAbsent(profile, id -> new ProfileDyes());
	}

	boolean switchTo(String profile) {
		if (profile.equals(last)) return false;
		ProfileDyes fromBeforeProfiles = profiles.remove(NO_PROFILE_YET);
		if (fromBeforeProfiles != null) profiles.putIfAbsent(profile, fromBeforeProfiles);
		last = profile;
		return true;
	}

	static DyeProfiles read(Properties saved) {
		DyeProfiles read = new DyeProfiles();
		String last = saved.getProperty(LAST_PROFILE, NO_PROFILE_YET);
		if (ProfileId.isValid(last)) read.last = last;
		for (String name : saved.stringPropertyNames()) {
			Matcher key = KEY.matcher(name);
			if (key.matches()) read.load(key, saved.getProperty(name));
		}
		return read;
	}

	private void load(Matcher key, String value) {
		String profile = key.group("profile");
		if (profile == null) profile = NO_PROFILE_YET;
		else if (!ProfileId.isValid(profile)) return;
		String dye = key.group("dye");
		if (dye == null) of(profile).loadMenuRead(Boolean.parseBoolean(value));
		else loadCount(of(profile), dye, value);
	}

	private static void loadCount(ProfileDyes dyes, String dye, String value) {
		if (Dyes.displayOnly(dye)) return;
		try {
			int count = Integer.parseInt(value);
			if (count >= 0) dyes.loadCount(dye, count);
		} catch (NumberFormatException ignored) {
		}
	}

	Properties write() {
		Properties saved = new Properties();
		if (!last.equals(NO_PROFILE_YET)) saved.setProperty(LAST_PROFILE, last);
		profiles.forEach((profile, dyes) -> {
			String start = profile.equals(NO_PROFILE_YET) ? "" : profile + ".";
			saved.setProperty(start + MENU_READ, String.valueOf(dyes.menuRead()));
			dyes.counts().forEach((dye, count) -> saved.setProperty(start + DROPPED + dye, String.valueOf(count)));
		});
		return saved;
	}
}
