package com.dyeluxe.other;

import com.dyeluxe.item.DropItem;
import com.dyeluxe.rare.DropPopup;
import com.dyeluxe.rare.DropSwitches;
import com.dyeluxe.rare.PickableDrop;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static com.dyeluxe.other.OtherDropKind.DIANA;
import static com.dyeluxe.other.OtherDropKind.FISHING;
import static com.dyeluxe.rare.DropPopup.CHOSEN;
import static com.dyeluxe.rare.DropPopup.SPRITE_GIZMO;
import static net.minecraft.ChatFormatting.BLUE;
import static net.minecraft.ChatFormatting.DARK_PURPLE;
import static net.minecraft.ChatFormatting.GOLD;
import static net.minecraft.ChatFormatting.LIGHT_PURPLE;
import static net.minecraft.ChatFormatting.WHITE;

public enum OtherDrop implements PickableDrop {
	SCUTTLER_SHELL(FISHING, CHOSEN, "Scuttler Shell", LIGHT_PURPLE, DropItem.head("74c4857e7a1996825ce8ad3658b7188800d1bbc212fa2257c75530759dc687eb")),
	TITANOBOA_SHED(FISHING, CHOSEN, "Titanoboa Shed", GOLD,
			DropItem.fromHypixelsPack("fishing/misc/titanboa_shed").withoutPack(() -> Items.TURTLE_SCUTE)),
	TIKI_MASK(FISHING, CHOSEN, "Tiki Mask", GOLD, DropItem.head("c5fd6b9a59ec5b97db8bdc158fbd5f91ef7b317b859fcebe6d09e7bd80eaca9d")),
	PRINCE_CROWN_JEWEL(FISHING, CHOSEN, "Prince's Crown Jewel", GOLD, DropItem.plain(() -> Items.GOLD_NUGGET).shiny()),
	BURNT_TEXTS(FISHING, CHOSEN, "Burnt Texts", GOLD, DropItem.head("78bd1889bf8a635ec71fc05b1ed548763778e3d371926d39a62c29d350c48b49")),
	RADIOACTIVE_VIAL(FISHING, SPRITE_GIZMO, "Radioactive Vial", LIGHT_PURPLE, DropItem.head("9b574c03b1c8f52535f96a20a4176020bb280e0af52fc1285d3ecbd3517280c4")),
	SEVERED_PINCER(FISHING, SPRITE_GIZMO, "Severed Pincer", GOLD, DropItem.head("7e1e0701f1f9e974765e4f2a7c33a9458c598334401538dc9f21f5ed7e35f79a")),
	VIBRANT_CORAL(FISHING, SPRITE_GIZMO, "Vibrant Coral", GOLD, DropItem.plain(() -> Items.TUBE_CORAL)),
	WATER_HYACINTH(FISHING, SPRITE_GIZMO, "Water Hyacinth", GOLD,
			DropItem.fromHypixelsPack("island_relevant/foraging_3/enchantmentupgrades/water_hyacinth").withoutPack(() -> Items.LILAC)),
	DISTANT_ECHO(FISHING, SPRITE_GIZMO, "Distant Echo", GOLD,
			DropItem.fromHypixelsPack("island_relevant/foraging_3/enchantmentupgrades/distant_echo").withoutPack(() -> Items.ECHO_SHARD)),
	REINFORCED_NETTING(FISHING, SPRITE_GIZMO, "Reinforced Netting", GOLD,
			DropItem.fromHypixelsPack("island_relevant/foraging_3/reinforced_netting").withoutPack(() -> Items.COBWEB).shiny()),
	DEEP_SEA_ORB(FISHING, SPRITE_GIZMO, "Deep Sea Orb", DARK_PURPLE,
			DropItem.fromHypixelsPack("reforge_stones/deep_sea_orb").withoutPack(() -> Items.HEART_OF_THE_SEA)),
	PYROCLASM_VI(FISHING, SPRITE_GIZMO, "Pyroclasm VI", BLUE, DropItem.book(), ChatWording.book("Pyroclasm", "VI", 6)),
	FLASH_I(FISHING, SPRITE_GIZMO, "Flash I", LIGHT_PURPLE, DropItem.book(), ChatWording.book("Flash", "I", 1)),
	MEGALODON_PET(FISHING, SPRITE_GIZMO, "Megalodon Pet", WHITE,
			DropItem.head("a94ae433b301c7fb7c68cba625b0bd36b0b14190f20e34a7c8ee0d9de06d53b9"), ChatWording.pet("Megalodon")),
	BABY_YETI_PET(FISHING, SPRITE_GIZMO, "Baby Yeti Pet", WHITE,
			DropItem.head("ef9f6a57d8f686fedd5185d178550913f48f91b57c9162d70d368b1fd9fe2b52"), ChatWording.pet("Baby Yeti")),
	FLYING_FISH_PET(FISHING, SPRITE_GIZMO, "Flying Fish Pet", WHITE,
			DropItem.head("b8b1bc70136d620a822d08dfc2b04abe927e1c432b256139624b00c7bf4d3c1e"), ChatWording.pet("Flying Fish")),

	SHIMMERING_WOOL(DIANA, CHOSEN, "Shimmering Wool", GOLD, DropItem.plain(() -> Items.WOOL.yellow()).shiny()),
	BRAIDED_GRIFFIN_FEATHER(DIANA, CHOSEN, "Braided Griffin Feather", DARK_PURPLE,
			DropItem.plain(() -> Items.STRING).shiny(), ChatWording.dugOut("Braided Griffin Feather")),
	MANTI_CORE(DIANA, SPRITE_GIZMO, "Manti-core", GOLD, DropItem.head("d4f1eb29bf8314703394c624c5832e0dfbce8fa6c25870205d67d96ed743bf90")),
	FATEFUL_STINGER(DIANA, SPRITE_GIZMO, "Fateful Stinger", GOLD, DropItem.head("4e2c26ad88fdd10381284650770d9b59d3688a52868b3bcc7762f88a34303de8").shiny()),
	DAEDALUS_STICK(DIANA, SPRITE_GIZMO, "Daedalus Stick", GOLD, DropItem.plain(() -> Items.STICK).shiny()),
	MINOS_RELIC(DIANA, SPRITE_GIZMO, "Minos Relic", DARK_PURPLE, DropItem.head("40b4648cbd817c7b5fc654c9c054e360d81bbfe1a00f214657a174e3e0d07d21")),
	BRAIN_FOOD(DIANA, SPRITE_GIZMO, "Brain Food", DARK_PURPLE, DropItem.head("867e27a256cdb7b741dbfe8419f5f3d89bdfbd52a1b3f0fdb9c95edeeafc1f3f")),
	LOOTING_VII(DIANA, SPRITE_GIZMO, "Looting VII", DARK_PURPLE, DropItem.book(), ChatWording.book("Looting", "VII", 7)),
	CHIMERA_I(DIANA, SPRITE_GIZMO, "Chimera I", LIGHT_PURPLE, DropItem.book(), ChatWording.book("Chimera", "I", 1));

	private static final String PET = " Pet";

	private final OtherDropKind kind;
	private final DropPopup popup;
	private final String label;
	private final ChatFormatting colour;
	private final DropItem item;
	private final ChatWording wording;

	OtherDrop(OtherDropKind kind, DropPopup popup, String label, ChatFormatting colour, DropItem item) {
		this(kind, popup, label, colour, item, ChatWording.item(label));
	}

	OtherDrop(OtherDropKind kind, DropPopup popup, String label, ChatFormatting colour, DropItem item, ChatWording wording) {
		this.kind = kind;
		this.popup = popup;
		this.label = label;
		this.colour = colour;
		this.item = item;
		this.wording = wording;
	}

	OtherDropKind kind() {
		return kind;
	}

	ChatWording wording() {
		return wording;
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
	public boolean usesSpriteGizmo() {
		return popup == SPRITE_GIZMO;
	}

	@Override
	public DropSwitches switches() {
		return DropSwitches.OTHERS;
	}

	public boolean isBook() {
		return item.item().get() == Items.ENCHANTED_BOOK;
	}

	public boolean isPet() {
		return label.endsWith(PET);
	}

	@Override
	public ItemStack stack() {
		return isBook() || isPet() ? item.stack(name()) : item.stackWithId(name(), name());
	}

	void warmHead(SkinManager skins) {
		item.warmHead(name(), skins);
	}

	static OtherDrop named(String shown) {
		for (OtherDrop drop : values()) {
			if (drop.label.equals(shown) || drop.isPet() && drop.label.equals(shown + PET)) return drop;
		}
		return null;
	}
}
