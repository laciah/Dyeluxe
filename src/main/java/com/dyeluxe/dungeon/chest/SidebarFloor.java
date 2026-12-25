package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SidebarFloor {
	private static final Pattern FLOOR = Pattern.compile("The Catacombs \\((\\w+)\\)");

	private SidebarFloor() {}

	static String shortName() {
		ClientLevel level = Minecraft.getInstance().level;
		return level == null ? null : shortName(level.getScoreboard());
	}

	static String shortName(Scoreboard scoreboard) {
		Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (sidebar == null) return null;
		for (PlayerScoreEntry entry : scoreboard.listPlayerScores(sidebar)) {
			String floor = floorIn(lineOf(scoreboard, entry));
			if (floor != null) return floor;
		}
		return null;
	}

	private static String lineOf(Scoreboard scoreboard, PlayerScoreEntry entry) {
		PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
		if (team == null) return ChatText.plain(entry.ownerName());
		return ChatText.plain(team.getPlayerPrefix()) + ChatText.plain(team.getPlayerSuffix());
	}

	static String floorIn(String line) {
		Matcher floor = FLOOR.matcher(line);
		return floor.find() ? floor.group(1) : null;
	}
}
