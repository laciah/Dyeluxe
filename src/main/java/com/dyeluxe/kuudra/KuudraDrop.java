package com.dyeluxe.kuudra;

import com.dyeluxe.dungeon.loot.Drop;
import com.dyeluxe.rare.RareDrop;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.world.item.ItemStack;

import java.util.Set;
import java.util.stream.Stream;

public enum KuudraDrop implements RareDrop {
	HELLSTORM_WAND("Hellstorm Wand", ChatFormatting.DARK_PURPLE, Drop.HELLSTORM_STAFF),
	TORMENTOR("Tormentor", ChatFormatting.GOLD, Drop.TORMENTOR),
	FATAL_TEMPO("Fatal Tempo I", ChatFormatting.LIGHT_PURPLE, Drop.ULTIMATE_FATAL_TEMPO),
	INFERNO("Inferno I", ChatFormatting.LIGHT_PURPLE, Drop.ULTIMATE_INFERNO),
	BURNING_KUUDRA_CORE("Burning Kuudra Core", ChatFormatting.BLUE, Drop.BURNING_KUUDRA_CORE),
	ANANKE_FEATHER("Ananke Feather", ChatFormatting.BLUE, Drop.ANANKE_FEATHER),
	KUUDRA_TENTACLE("Kuudra Tentacle", ChatFormatting.BLUE, Drop.KUUDRA_TENTACLE);

	private static final Set<String> SPRITE_GIZMO = Set.of("ANANKE_FEATHER", "KUUDRA_TENTACLE");

	private final String label;
	private final ChatFormatting colour;
	private final Drop loot;

	KuudraDrop(String label, ChatFormatting colour, Drop loot) {
		this.label = label;
		this.colour = colour;
		this.loot = loot;
	}

	@Override
	public String label() {
		return label;
	}

	@Override
	public ChatFormatting colour() {
		return colour;
	}

	@Override
	public ItemStack stack() {
		return isBook() ? loot.item().stack(name()) : loot.item().stackWithId(name(), loot.name());
	}

	@Override
	public boolean usesSpriteGizmo() {
		return SPRITE_GIZMO.contains(name());
	}

	public boolean isBook() {
		return loot.isBook();
	}

	void warmHead(SkinManager skins) {
		loot.item().warmHead(name(), skins);
	}

	static KuudraDrop named(String label) {
		return Stream.of(values()).filter(drop -> drop.label.equals(label)).findFirst().orElse(null);
	}
}
