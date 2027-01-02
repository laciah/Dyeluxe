package com.dyeluxe.kuudra;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.rare.ChestFind;
import com.dyeluxe.rare.ChestRewards;
import com.dyeluxe.rare.DropText;
import com.dyeluxe.rare.HelmetLine;
import com.dyeluxe.rare.HelmetResult;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

final class KuudraChat {
	private final ChestRewards<KuudraDrop> chestRewards = new ChestRewards<>("PAID|FREE", KuudraDrop::named);

	List<ChestFind<KuudraDrop>> read(Component message, long now) {
		String plain = ChatText.plain(message);
		if (ChatText.tooLong(plain)) return List.of();
		return Stream.of(plain.split("\n")).map(line -> chestRewards.read(message, line, now)).filter(Objects::nonNull).toList();
	}

	static HelmetResult helmetResult(Component message) {
		HelmetLine line = HelmetLine.read(DropText.clean(message));
		KuudraDrop drop = line == null ? null : KuudraDrop.named(line.item());
		return drop == null ? null : new HelmetResult(drop, line.doubled());
	}
}
