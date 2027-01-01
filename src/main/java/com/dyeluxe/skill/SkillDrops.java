package com.dyeluxe.skill;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.config.SkillSettings;
import com.dyeluxe.pirate.HeldDropLines;
import com.dyeluxe.rare.DropPlayer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class SkillDrops {
	private static final List<Skill> SKILLS = List.of(Skill.values());
	private static final Map<Skill, DropPlayer> PLAYERS = new EnumMap<>(Skill.class);

	static {
		for (Skill skill : SKILLS) {
			SkillSettings settings = skill.settings();
			PLAYERS.put(skill, new DropPlayer(skill.id() + "_drop", settings::animation, settings::names, client -> false));
		}
	}

	private SkillDrops() {}

	public static void init() {
		PLAYERS.values().forEach(DropPlayer::init);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
			for (Skill skill : SKILLS) if (skill.settings().animated()) warmHeads(skill);
		}));
	}

	public static void warmHeads(Skill skill) {
		var skins = Minecraft.getInstance().getSkinManager();
		for (SkillDrop drop : skill.drops()) drop.warmHead(skins);
	}

	private static boolean allOff() {
		return SKILLS.stream().noneMatch(skill -> skill.settings().animated());
	}

	public static boolean showInChat(Component message) {
		if (allOff() || Minecraft.getInstance().player == null) return true;
		try {
			SkillDropLine line = new SkillDropLine(message, Minecraft.getInstance().getUser().getName());
			SkillDrop drop = line.about();
			if (drop == null || !drop.animated() || !drop.skill().settings().animated()) return true;
			long arrivedAt = System.nanoTime();
			if (line.helmetResult() == null || drop.skill().settings().helmet()) play(line);
			if (!hidesMessage(drop.skill())) return true;
			HeldDropLines.hold(message, line.drop() != null, arrivedAt);
			return false;
		} catch (Exception error) {
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play rare drop animation", error);
			return true;
		}
	}

	public static boolean hidesMessage(Skill skill) {
		return skill.settings().usesPirateToken() && skill.settings().hideMessage();
	}

	public static void play(SkillDropLine line) {
		DropPlayer player = PLAYERS.get(line.about().skill());
		if (line.helmetResult() != null) player.applyResult(line.helmetResult());
		if (line.drop() != null) player.play(line.drop(), line.title());
	}
}
