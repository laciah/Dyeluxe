package com.dyeluxe.dungeon.drop;

import com.dyeluxe.dungeon.loot.Drop;
import com.dyeluxe.item.DropItem;
import com.dyeluxe.rare.DropPopup;
import com.dyeluxe.rare.RareDrop;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.Set;

import static net.minecraft.ChatFormatting.BLUE;
import static net.minecraft.ChatFormatting.DARK_PURPLE;
import static net.minecraft.ChatFormatting.GOLD;
import static net.minecraft.ChatFormatting.GREEN;
import static net.minecraft.ChatFormatting.LIGHT_PURPLE;

public enum DungeonDrop implements RareDrop {
	NECRON_HANDLE("Necron's Handle", GOLD, Drop.NECRON_HANDLE.item()),
	SHINY_NECRON_HANDLE("Shiny Necron's Handle", GOLD, Drop.SHINY_NECRON_HANDLE.item()),
	SHINY_WITHER_CHESTPLATE("Shiny Wither Chestplate", GOLD, Drop.SHINY_WITHER_CHESTPLATE.item()),
	DARK_CLAYMORE("Dark Claymore", GOLD, Drop.DARK_CLAYMORE.item()),
	IMPLOSION_SCROLL("Implosion", DARK_PURPLE, Drop.IMPLOSION_SCROLL.item()),
	SHADOW_WARP_SCROLL("Shadow Warp", DARK_PURPLE, Drop.SHADOW_WARP_SCROLL.item()),
	WITHER_SHIELD_SCROLL("Wither Shield", DARK_PURPLE, Drop.WITHER_SHIELD_SCROLL.item()),
	FIFTH_MASTER_STAR("Fifth Master Star", DARK_PURPLE, Drop.FIFTH_MASTER_STAR.item()),

	PRECURSOR_EYE("Precursor Eye", GOLD, Drop.PRECURSOR_EYE.item()),
	GIANTS_SWORD("Giant's Sword", GOLD, Drop.GIANTS_SWORD.item()),
	GIANT_KILLER_VII("Giant Killer VII", DARK_PURPLE, DropItem.book()),
	FOURTH_MASTER_STAR("Fourth Master Star", DARK_PURPLE, Drop.FOURTH_MASTER_STAR.item()),

	SHADOW_FURY("Shadow Fury", GOLD, Drop.SHADOW_FURY.item()),
	THIRD_MASTER_STAR("Third Master Star", DARK_PURPLE, Drop.THIRD_MASTER_STAR.item()),

	SPIRIT_MASK("Spirit Mask", DARK_PURPLE, Drop.SPIRIT_MASK.item()),
	SECOND_MASTER_STAR("Second Master Star", DARK_PURPLE, Drop.SECOND_MASTER_STAR.item()),
	FIRST_MASTER_STAR("First Master Star", DARK_PURPLE, Drop.FIRST_MASTER_STAR.item()),

	ICE_SPRAY_WAND("Ice Spray Wand", GOLD,
			DropItem.fromHypixelsPack("island_relevant/winter/weapons/ice_spray_wand").withoutPack(() -> Items.STICK).shiny()),

	SHINY_WITHER_HELMET(DropPopup.SPRITE_GIZMO, "Shiny Wither Helmet", GOLD, Drop.SHINY_WITHER_HELMET.item()),
	SHINY_WITHER_LEGGINGS(DropPopup.SPRITE_GIZMO, "Shiny Wither Leggings", GOLD, Drop.SHINY_WITHER_LEGGINGS.item()),
	SHINY_WITHER_BOOTS(DropPopup.SPRITE_GIZMO, "Shiny Wither Boots", GOLD, Drop.SHINY_WITHER_BOOTS.item()),
	WITHER_CHESTPLATE(DropPopup.SPRITE_GIZMO, "Wither Chestplate", GOLD, Drop.WITHER_CHESTPLATE.item()),
	AUTO_RECOMBOBULATOR(DropPopup.SPRITE_GIZMO, "Auto Recombobulator", GOLD, Drop.AUTO_RECOMBOBULATOR.item()),
	MASTER_SKULL_TIER_5(DropPopup.SPRITE_GIZMO, "Master Skull - Tier 5", BLUE, Drop.MASTER_SKULL_TIER_5.item()),
	MASTER_SKULL_TIER_4(DropPopup.SPRITE_GIZMO, "Master Skull - Tier 4", GREEN, Drop.MASTER_SKULL_TIER_4.item()),
	THUNDERLORD_VII(DropPopup.SPRITE_GIZMO, "Thunderlord VII", DARK_PURPLE, DropItem.book()),
	ONE_FOR_ALL_I(DropPopup.SPRITE_GIZMO, "One For All I", LIGHT_PURPLE, DropItem.book()),

	FEL_SKULL(DropPopup.SPRITE_GIZMO, "Fel Skull", GOLD, Drop.FEL_SKULL.item()),
	NECROMANCER_LORD_CHESTPLATE(DropPopup.SPRITE_GIZMO, "Necromancer Lord Chestplate", GOLD, Drop.NECROMANCER_LORD_CHESTPLATE.item()),
	NECROMANCER_SWORD(DropPopup.SPRITE_GIZMO, "Necromancer Sword", GOLD, Drop.NECROMANCER_SWORD.item()),
	SUMMONING_RING(DropPopup.SPRITE_GIZMO, "Summoning Ring", BLUE, Drop.SUMMONING_RING.item()),
	SOULWEAVER_GLOVES(DropPopup.SPRITE_GIZMO, "Soulweaver Gloves", DARK_PURPLE, Drop.SOULWEAVER_GLOVES.item()),

	LAST_BREATH(DropPopup.SPRITE_GIZMO, "Last Breath", GOLD, Drop.LAST_BREATH.item()),
	LIVID_DAGGER(DropPopup.SPRITE_GIZMO, "Livid Dagger", GOLD, Drop.LIVID_DAGGER.item()),
	SHADOW_ASSASSIN_CHESTPLATE(DropPopup.SPRITE_GIZMO, "Shadow Assassin Chestplate", DARK_PURPLE, Drop.SHADOW_ASSASSIN_CHESTPLATE.item()),
	AOTE_STONE(DropPopup.SPRITE_GIZMO, "Warped Stone", DARK_PURPLE, Drop.AOTE_STONE.item()),

	ITEM_SPIRIT_BOW(DropPopup.SPRITE_GIZMO, "Spirit Shortbow", GOLD, Drop.ITEM_SPIRIT_BOW.item()),
	SPIRIT_SWORD(DropPopup.SPRITE_GIZMO, "Spirit Sword", DARK_PURPLE, Drop.SPIRIT_SWORD.item()),
	THORNS_BOOTS(DropPopup.SPRITE_GIZMO, "Spirit Boots", DARK_PURPLE, Drop.THORNS_BOOTS.item()),
	SPIRIT_PET(DropPopup.SPRITE_GIZMO, "Spirit Pet", GOLD, Drop.SPIRIT_PET.item()),

	ADAPTIVE_CHESTPLATE(DropPopup.SPRITE_GIZMO, "Adaptive Chestplate", DARK_PURPLE, Drop.ADAPTIVE_CHESTPLATE.item()),
	STONE_BLADE(DropPopup.SPRITE_GIZMO, "Adaptive Blade", DARK_PURPLE, Drop.STONE_BLADE.item()),
	BONZO_STAFF(DropPopup.SPRITE_GIZMO, "Bonzo's Staff", BLUE, Drop.BONZO_STAFF.item()),

	DIAMOND_ATOM(DropPopup.SPRITE_GIZMO, "Diamond Atom", DARK_PURPLE, DropItem.fromHypixelsPack("reforge_stones/diamond_atom")),
	MIDAS_JEWEL(DropPopup.SPRITE_GIZMO, "Midas Jewel", GOLD, DropItem.fromHypixelsPack("reforge_stones/midas_jewel")),
	PREMIUM_FLESH(DropPopup.SPRITE_GIZMO, "Premium Flesh", GREEN, DropItem.fromHypixelsPack("reforge_stones/premium_flesh"));

	private static final Set<String> FROM_MOBS = Set.of("ICE_SPRAY_WAND", "DIAMOND_ATOM", "MIDAS_JEWEL", "PREMIUM_FLESH");
	private static final Map<String, String> OTHER_NAMES = Map.of("Auto Recombobulator 3000", "Auto Recombobulator");
	private static final String SHINY = "SHINY_";

	private final DropPopup popup;
	private final String label;
	private final ChatFormatting colour;
	private final DropItem item;

	DungeonDrop(String label, ChatFormatting colour, DropItem item) {
		this(DropPopup.CHOSEN, label, colour, item);
	}

	DungeonDrop(DropPopup popup, String label, ChatFormatting colour, DropItem item) {
		this.popup = popup;
		this.label = label;
		this.colour = colour;
		this.item = item;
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
		return isBook() ? item.stack(name()) : item.stackWithId(name(), skyBlockId());
	}

	@Override
	public boolean usesSpriteGizmo() {
		return popup == DropPopup.SPRITE_GIZMO;
	}

	boolean isBook() {
		return item.item().get() == Items.ENCHANTED_BOOK;
	}

	private String skyBlockId() {
		return name().startsWith(SHINY) ? name().substring(SHINY.length()) : name();
	}

	boolean fromMobs() {
		return FROM_MOBS.contains(name());
	}

	void warmHead(SkinManager skins) {
		item.warmHead(name(), skins);
	}

	static DungeonDrop mobDropAtEndOf(String itemWithReforge) {
		for (DungeonDrop drop : values()) {
			if (drop.fromMobs() && (" " + itemWithReforge).endsWith(" " + drop.label)) return drop;
		}
		return null;
	}

	static DungeonDrop fromChestNamed(String shown) {
		DungeonDrop drop = named(shown);
		return drop == null || drop.fromMobs() ? null : drop;
	}

	static DungeonDrop named(String shown) {
		String label = OTHER_NAMES.getOrDefault(shown, shown);
		for (DungeonDrop drop : values()) {
			if (drop.label.equals(label)) return drop;
		}
		return null;
	}
}
