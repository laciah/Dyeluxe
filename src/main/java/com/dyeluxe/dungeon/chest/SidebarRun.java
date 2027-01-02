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

final class SidebarRun {
	private static final Pattern RUN = Pattern.compile("(?:The Catacombs|Kuudra's Hollow) \\((\\w+)\\)");

	private SidebarRun() {}

	static String shortName() {
		ClientLevel level = Minecraft.getInstance().level;
		return level == null ? null : shortName(level.getScoreboard());
	}

	static String shortName(Scoreboard scoreboard) {
		Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (sidebar == null) return null;
		for (PlayerScoreEntry entry : scoreboard.listPlayerScores(sidebar)) {
			String run = runIn(lineOf(scoreboard, entry));
			if (run != null) return run;
		}
		return null;
	}

	private static String lineOf(Scoreboard scoreboard, PlayerScoreEntry entry) {
		PlayerTeam team = scoreboard.getPlayersTeam(entry.owner());
		if (team == null) return ChatText.plain(entry.ownerName());
		return ChatText.plain(team.getPlayerPrefix()) + ChatText.plain(team.getPlayerSuffix());
	}

	static String runIn(String line) {
		Matcher run = RUN.matcher(line);
		return run.find() ? run.group(1) : null;
	}
}
