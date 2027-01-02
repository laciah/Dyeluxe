package com.dyeluxe.dungeon.drop;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.rare.ChestFind;
import com.dyeluxe.rare.ChestRewards;
import com.dyeluxe.rare.DropText;
import com.dyeluxe.rare.HelmetLine;
import com.dyeluxe.rare.HelmetResult;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

final class DungeonChat {
	private static final String CHESTS = "WOOD|GOLD|DIAMOND|EMERALD|OBSIDIAN|BEDROCK";

	private final ChestRewards<DungeonDrop> chestRewards = new ChestRewards<>(CHESTS, DungeonDrop::fromChestNamed);
	private final MobDrops mobDrops = new MobDrops();

	List<ChestFind<DungeonDrop>> read(Component message, String myName, long now) {
		String plain = ChatText.plain(message);
		if (ChatText.tooLong(plain)) return List.of();
		List<ChestFind<DungeonDrop>> finds = new ArrayList<>();
		for (String line : plain.split("\n")) {
			ChestFind<DungeonDrop> find = chestRewards.read(message, line, now);
			if (find == null) find = mobDrops.read(message, line, myName, now);
			if (find != null) finds.add(find);
		}
		return finds;
	}

	static HelmetResult helmetResult(Component message) {
		HelmetLine line = HelmetLine.read(DropText.clean(message));
		DungeonDrop drop = line == null ? null : DungeonDrop.named(line.item());
		return drop == null ? null : new HelmetResult(drop, line.doubled());
	}
}
