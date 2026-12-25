package com.dyeluxe.slayer;

import com.dyeluxe.item.DropItem;
import com.dyeluxe.config.Settings;
import com.dyeluxe.render.HeadItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

import static com.dyeluxe.slayer.SlayerBoss.INFERNO;
import static com.dyeluxe.slayer.SlayerBoss.REVENANT;
import static com.dyeluxe.slayer.SlayerBoss.RIFTSTALKER;
import static com.dyeluxe.slayer.SlayerBoss.SVEN;
import static com.dyeluxe.slayer.SlayerBoss.TARANTULA;
import static com.dyeluxe.slayer.SlayerBoss.VOIDGLOOM;
import static net.minecraft.ChatFormatting.AQUA;
import static net.minecraft.ChatFormatting.BLUE;
import static net.minecraft.ChatFormatting.DARK_GRAY;
import static net.minecraft.ChatFormatting.DARK_GREEN;
import static net.minecraft.ChatFormatting.DARK_PURPLE;
import static net.minecraft.ChatFormatting.GOLD;
import static net.minecraft.ChatFormatting.GRAY;
import static net.minecraft.ChatFormatting.GREEN;
import static net.minecraft.ChatFormatting.RED;
import static net.minecraft.ChatFormatting.WHITE;

public enum SlayerDrop {
	WARDEN_HEART(REVENANT, "Warden Heart", GOLD, DropItem.head("19a3b5fab01dfabf1f8a814440a8ce80de109b135a51aef225c9ee98fe447e0")),
	SEVERED_HAND(REVENANT, "Severed Hand", GOLD, DropItem.head("111ee65b56d50cd1ef81a7d33ae2421927592ccd92ad7c2ec4fb1aac29ba422f")),
	SHARD_OF_THE_SHREDDED(REVENANT, "Shredded Sinew", GOLD, DropItem.head("b10857e872711e7e6925c9ef1115353b47f58ef07eb5c2d565f1f86023e7a284")),
	SCYTHE_BLADE(REVENANT, "Scythe Blade", GOLD, DropItem.plain(() -> Items.DIAMOND).shiny()),
	PARAGON_SHARD(null, "Paragon Shard", GOLD, DropItem.head("75b449420f3c1891bf663c0623f1210bbbe066866cdc4c8da1cd1f9cbfa1eee")),
	FESTERING_MAGGOT(REVENANT, "Festering Maggot", DARK_PURPLE, DropItem.head("e828af3fa80154ccee135c64cd57412feda895cd1d21f240d876773ba9d6a56d")),
	BEHEADED_HORROR(REVENANT, "Beheaded Horror", DARK_PURPLE, DropItem.head("dbad99ed3c820b7978190ad08a934a68dfa90d9986825da1c97f6f21f49ad626")),
	SNAKE_RUNE(REVENANT, "Snake Rune", GREEN, DropItem.head("2c4a65c689b2d36409100a60c2ab8d3d0a67ce94eea3c1f7ac974fd893568b5d")),
	PESTILENCE_RUNE(REVENANT, "Pestilence Rune", DARK_GREEN, DropItem.head("a8c4811395fbf7f620f05cc3175cef1515aaf775ba04a01045027f0693a90147")),
	SMITE_VI(REVENANT, "Smite VI", BLUE, DropItem.book()),

	PRIMORDIAL_EYE(TARANTULA, "Primordial Eye", GOLD, DropItem.head("aad44b4c4635648d5bd21210dcb6b314d489dcd75bc7932c5690e12d88982a34")),
	ENSNARED_SNAIL(TARANTULA, "Ensnared Snail", GOLD, DropItem.head("64532b7e0fbd976d559fbb218d9f4e53c9354f68b1f363c0482127092724274d")),
	DIGESTED_MOSQUITO(TARANTULA, "Digested Mosquito", GOLD, DropItem.plain(() -> Items.ROTTEN_FLESH)),
	SHRIVELED_WASP(TARANTULA, "Shriveled Wasp", GOLD, DropItem.head("1ddc903ba80f44000fecef7cccf27fae6f0dcb2d094c567592bf2c1db4b2e970")),
	VIAL_OF_VENOM(TARANTULA, "Vial of Venom", DARK_PURPLE, DropItem.head("778067c034da7bfe4988e0bf515b0499f8ac2c992fd7fd0606fa02259f5a8c6f")),
	FLY_SWATTER(TARANTULA, "Fly Swatter", DARK_PURPLE, DropItem.fromHypixelsPack("slayer/spider/fly_swatter").shiny()),
	TARANTULA_TALISMAN(TARANTULA, "Tarantula Talisman", DARK_PURPLE, DropItem.head("2f0f123f10c9a19665d5561792d2c9aea067418a0f92dc20490dade70ed38cb1")),
	BITE_RUNE(TARANTULA, "Bite Rune", GREEN, DropItem.head("43a1ad4fcc42fb63c681328e42d63c83ca193b333af2a426728a25a8cc600692")),
	DARKNESS_WITHIN_RUNE(TARANTULA, "Darkness Within Rune", DARK_GRAY, DropItem.head("b8d05fd4fc6fd1cb32ccbabe87040a296b51427b4fa5ce57be5b411d86e234c8")),
	BANE_OF_ARTHROPODS_VI(TARANTULA, "Bane of Arthropods VI", BLUE, DropItem.book()),

	PLASMA_NUCLEUS(SVEN, "Plasma Nucleus", GOLD, DropItem.plain(() -> Items.DYE.purple())),
	SOUL_OF_THE_OMEGA(SVEN, "Soul of the Omega", GOLD, DropItem.fromHypixelsPack("slayer/wolf/spirit_of_the_omega")),
	POINTY_EYE(SVEN, "Pointy Eye", GOLD, DropItem.fromHypixelsPack("slayer/wolf/pointy_eye")),
	NATURE_SPIRIT(SVEN, "Nature Spirit", GOLD, DropItem.fromHypixelsPack("slayer/wolf/nature_spirit")),
	EVER_REGENERATING_HEART(SVEN, "Ever Regenerating Heart", GOLD, DropItem.fromHypixelsPack("slayer/wolf/ever_regenerating_heart")),
	OVERFLUX_CAPACITOR(SVEN, "Overflux Capacitor", DARK_PURPLE, DropItem.plain(() -> Items.QUARTZ).shiny()),
	SLAYENT_RING(SVEN, "Slayen't Ring", DARK_PURPLE, DropItem.fromHypixelsPack("slayer/wolf/slayent_ring")),
	BOWL_OF_FRESH_AIR(SVEN, "Bowl of Fresh Air", DARK_PURPLE, DropItem.fromHypixelsPack("slayer/wolf/bowl_of_fresh_air")),
	RED_CLAW_EGG(SVEN, "Red Claw Egg", DARK_PURPLE, DropItem.plain(() -> Items.MOOSHROOM_SPAWN_EGG)),
	GRIZZLY_BAIT(SVEN, "Grizzly Salmon", BLUE, DropItem.plain(() -> Items.SALMON)),
	COUTURE_RUNE(SVEN, "Couture Rune", GOLD, DropItem.head("734fb3203233efbae82628bd4fca7348cd071e5b7b52407f1d1d2794e31799ff")),
	SPIRIT_RUNE(SVEN, "Spirit Rune", AQUA, DropItem.head("c738b8af8d7ce1a26dc6d40180b3589403e11ef36a66d7c4590037732829542e")),
	CRITICAL_VI(SVEN, "Critical VI", BLUE, DropItem.book()),
	BUTCHER_VI(SVEN, "Butcher VI", BLUE, DropItem.book()),

	JUDGEMENT_CORE(VOIDGLOOM, "Judgement Core", GOLD, DropItem.head("95f3726f6bfbc81f07025f1d6cbec7f8f7fa7abdf3a0a86b8197e092214860ba")),
	ENDSTONE_IDOL(VOIDGLOOM, "End Stone Idol", GOLD, DropItem.head("c24d46459b70b9ad641506f97b8d93349d8705d0935ebbf16012fad3aca32cb4")),
	EXCEEDINGLY_RARE_ENDER_ARTIFACT_UPGRADER(VOIDGLOOM, "Exceedingly Rare Ender Artifact Upgrade", GOLD, DropItem.head("1259231a946987ea53141789a09496f098d6ecac412a01e0a24c906a99fdbd9a")),
	SINFUL_DICE(VOIDGLOOM, "Sinful Dice", DARK_PURPLE, DropItem.head("5b7a884fea792b83b27b064be7e436023681cfe42510d2297d48dfdd75ffb296")),
	PET_SKIN_ENDERMAN_SLAYER(VOIDGLOOM, "Void Conqueror Enderman Skin", DARK_PURPLE, DropItem.head("8fff41e1afc597b14f77b8e44e2a134dabe161a1526ade80e6290f2df331dc11")),
	HANDY_BLOOD_CHALICE(VOIDGLOOM, "Handy Blood Chalice", WHITE, DropItem.head("431cd7ed4e4bf07c3dfd9ba498708e730e69d807335affabc12d87ff542f6a88")),
	ENCHANT_RUNE(VOIDGLOOM, "Enchant Rune", GRAY, DropItem.head("59ffacec6ee5a23d9cb24a2fe9dc15b24488f5f71006924560bf12148421ae6d")),
	ENDERSNAKE_RUNE(VOIDGLOOM, "Endersnake Rune", DARK_PURPLE, DropItem.head("c3a9acbb7d3d49b1d54d26111104d0da57d8b4ab37885b4bbd240ac71074cad2")),
	BIG_BRAIN_III(VOIDGLOOM, "Big Brain III", BLUE, DropItem.book()),

	HIGH_CLASS_ARCHFIEND_DICE(INFERNO, "High Class Archfiend Dice", GOLD, DropItem.head("165c194fac1aeefe03f73e581a6ad31f706e2a6ad25fc83d127e99e6b5eee510")),
	SUBZERO_INVERTER(INFERNO, "Subzero Inverter", GOLD, DropItem.fromHypixelsPack("slayer/blaze/pets_related/subzero_inverter")),
	WILSON_ENGINEERING_PLANS(INFERNO, "Wilson's Engineering Plans", GOLD, DropItem.plain(() -> Items.PAPER).shiny()),
	SHARPNESS_VII(INFERNO, "Sharpness VII", DARK_PURPLE, DropItem.book()),
	SMOLDERING_VI(INFERNO, "Smoldering VI", BLUE, DropItem.book()),
	FIERY_BURST_RUNE(INFERNO, "Fiery Burst Rune", RED, DropItem.head("8d620e4e3d3abfed6ad81a58a56bcd085d9e9efc803cabb21fa6c9e3969e2d2e")),

	UNFANGED_VAMPIRE_PART(RIFTSTALKER, "Unfanged Vampire Part", GOLD, DropItem.head("e1883eb5e47ceeed02063fb8ec0f7584717ac8c79521ae32cf0606ebcf740e70")),
	ENCHANTED_BOOK_BUNDLE_THE_ONE(RIFTSTALKER, "Enchanted Book Bundle", GOLD, DropItem.head("e5be22b5d4a875d77df3f7710ff4578ef27939a9684cbdb3d31d973f166849")),
	MCGRUBBER_BURGER(RIFTSTALKER, "McGrubber's Burger", DARK_PURPLE, DropItem.head("d33ddb92cb6b3a79280b8bdced8976aeab13a4bffeaef2d46d828bd91dee0f3e"));

	private final SlayerBoss onlyBoss;
	private final String label;
	private final ChatFormatting colour;
	private final DropItem item;

	SlayerDrop(SlayerBoss onlyBoss, String label, ChatFormatting colour, DropItem item) {
		this.onlyBoss = onlyBoss;
		this.label = label;
		this.colour = colour;
		this.item = item;
	}

	public String label() {
		return label;
	}

	public String shortLabel() {
		return switch (this) {
			case EXCEEDINGLY_RARE_ENDER_ARTIFACT_UPGRADER -> "Ender Artifact Upgrade";
			case PET_SKIN_ENDERMAN_SLAYER -> "Void Conqueror Skin";
			case ENCHANTED_BOOK_BUNDLE_THE_ONE -> "The One Book Bundle";
			default -> label;
		};
	}

	public ChatFormatting colour() {
		return colour;
	}

	boolean comesFrom(SlayerBoss boss) {
		if (this == PARAGON_SHARD) return boss != RIFTSTALKER;
		return boss == onlyBoss;
	}

	public boolean animated() {
		return Settings.slayerDropAnimated(name());
	}

	public static void setAnimated(List<SlayerDrop> drops, boolean on) {
		Settings.setSlayerDropsAnimated(drops.stream().map(SlayerDrop::name).toList(), on);
	}

	static SlayerDrop named(String label) {
		for (SlayerDrop drop : values()) {
			if (drop.label.equals(label)) return drop;
		}
		return null;
	}

	private String skin() {
		return item.skin();
	}

	void warmHead(SkinManager skins) {
		if (skin() != null) skins.get(HeadItem.profile(name(), skin()));
	}

	boolean needsPack() {
		return item.needsPack();
	}

	public boolean isBook() {
		return item.item().get() == Items.ENCHANTED_BOOK;
	}

	public boolean isRune() {
		return label.endsWith(" Rune");
	}

	private boolean hasId() {
		return this != PARAGON_SHARD && !isBook() && !isRune();
	}

	public ItemStack stack() {
		ItemStack stack = item.stack(name());
		boolean plainPaperInstead = needsPack() && !stack.has(DataComponents.ITEM_MODEL);
		if (hasId() && !plainPaperInstead) {
			CompoundTag id = new CompoundTag();
			id.putString("id", name());
			stack.set(DataComponents.CUSTOM_DATA, CustomData.of(id));
		}
		return stack;
	}
}
