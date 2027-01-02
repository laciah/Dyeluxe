package com.dyeluxe.dungeon.loot;

import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.item.DropItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

public enum Drop {
	DYE_LIVID(TileColour.LEGENDARY, DropItem.head(DyeLooks.skin("Livid Dye"))),
	DYE_NECRON(TileColour.LEGENDARY, DropItem.head(DyeLooks.skin("Necron Dye"))),

	BONZO_STAFF(TileColour.RARE, DropItem.fromHypixelsPack("island_relevant/dungeons/bonzos_staff").withoutPack(() -> Items.BLAZE_ROD)),
	BONZO_MASK(TileColour.RARE, DropItem.head("12716ecbf5b8da00b05f316ec6af61e8bd02805b21eb8e440151468dc656549c")),
	RED_NOSE(TileColour.RARE, DropItem.fromHypixelsPack("reforge_stones/red_nose")),
	BALLOON_SNAKE(TileColour.RARE, DropItem.fromHypixelsPack("island_relevant/dungeons/balloon_snake")),
	NECROMANCER_BROOCH(TileColour.RARE, DropItem.fromHypixelsPack("reforge_stones/necromancer_brooch")),

	STONE_BLADE(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/adaptive_blade").withoutPack(() -> Items.STONE_SWORD)),
	ADAPTIVE_BELT(TileColour.EPIC, DropItem.fromHypixelsPack("island_relevant/dungeons/adaptive_belt")),
	RED_SCARF(TileColour.RARE, DropItem.fromHypixelsPack("reforge_stones/red_scarf")),
	SCARF_STUDIES(TileColour.RARE, DropItem.head("33453d6a5aaca67affa01f432afd9c4cfeff4582d7251cca33c534e782c03ab1")),

	ADAPTIVE_HELMET(TileColour.EPIC, DropItem.head("16f0d34aaa714377983701c1bbe9b3f6e7b30cb38571bc0a2fd7541d7edb1637")),
	ADAPTIVE_CHESTPLATE(TileColour.EPIC, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.ADAPTIVE)),
	ADAPTIVE_LEGGINGS(TileColour.EPIC, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.ADAPTIVE)),
	ADAPTIVE_BOOTS(TileColour.EPIC, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.ADAPTIVE)),
	SUSPICIOUS_VIAL(TileColour.RARE, DropItem.fromHypixelsPack("reforge_stones/suspicious_vial")),

	ITEM_SPIRIT_BOW(TileColour.LEGENDARY, DropItem.fromHypixelsPack("island_relevant/dungeons/spirit_shortbow").withoutPack(() -> Items.BOW)),
	SPIRIT_SWORD(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/spirit_sword").withoutPack(() -> Items.IRON_SWORD)),
	SPIRIT_MASK(TileColour.EPIC, DropItem.head("9bbe721d7ad8ab965f08cbec0b834f779b5197f79da4aea3d13d253ece9dec2")),
	THORNS_BOOTS(TileColour.EPIC, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.SPIRIT)),
	SPIRIT_PET(TileColour.LEGENDARY, DropItem.head("8d9ccc670677d0cebaad4058d6aaf9acfab09abea5d86379a059902f2fe22655")),
	SPIRIT_WING(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/spirit_wing")),
	SPIRIT_BONE(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/spirit_bone")),
	SPIRIT_DECOY(TileColour.EPIC, DropItem.fromHypixelsPack("reforge_stones/spirit_decoy")),

	SHADOW_FURY(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/shadow_fury").withoutPack(() -> Items.DIAMOND_SWORD)),
	LAST_BREATH(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/last_breath").withoutPack(() -> Items.BOW)),
	LIVID_DAGGER(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/livid_dagger").withoutPack(() -> Items.IRON_SWORD)),
	SHADOW_ASSASSIN_HELMET(TileColour.EPIC, DropItem.head("a1aa14de9c158d3513949c85cabb9e37848b984ec3fb5b44a3219f4fb58a00da")),
	SHADOW_ASSASSIN_CHESTPLATE(TileColour.EPIC, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.BLACK)),
	SHADOW_ASSASSIN_LEGGINGS(TileColour.EPIC, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.BLACK)),
	SHADOW_ASSASSIN_BOOTS(TileColour.EPIC, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.BLACK)),
	SHADOW_ASSASSIN_CLOAK(TileColour.EPIC, DropItem.fromHypixelsPack("island_relevant/dungeons/shadow_assassin_cloak")),
	AOTE_STONE(TileColour.EPIC, DropItem.fromHypixelsPack("reforge_stones/aote_stone")),
	DARK_ORB(TileColour.RARE, DropItem.fromHypixelsPack("power_stones/dark_orb")),

	PRECURSOR_EYE(TileColour.LEGENDARY, DropItem.head("72c0683b2019ca3d3947273e394bfca1b4d71b61b67b39474c2d6d73a9b67508")),
	GIANTS_SWORD(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/giants_sword").withoutPack(() -> Items.IRON_SWORD)),
	NECROMANCER_SWORD(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/necromancers_sword").withoutPack(() -> Items.IRON_SWORD)),
	NECROMANCER_LORD_HELMET(TileColour.LEGENDARY, DropItem.head("7dade8bae567a0670fbeb025e63506a06e4010ef6644ff7b556bdf93d2608954")),
	NECROMANCER_LORD_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.BLACK)),
	NECROMANCER_LORD_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.NECROMANCER_LEGGINGS)),
	NECROMANCER_LORD_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.NECROMANCER_BOOTS)),
	SUMMONING_RING(TileColour.RARE, DropItem.head("770d1599eefd5621d10ab69963d2a9b1b0c9a1e8999ea88a59772445ed2f0396")),
	FEL_SKULL(TileColour.LEGENDARY, DropItem.head("3e7d5984701198b5f17c5b9307481c73f6ecb63ebcaed41c1ea85c99c2044cae")),
	SOULWEAVER_GLOVES(TileColour.EPIC, DropItem.fromHypixelsPack("island_relevant/dungeons/soulweaver_gloves")),
	SADAN_BROOCH(TileColour.EPIC, DropItem.fromHypixelsPack("reforge_stones/sadan_brooch")),
	GIANT_TOOTH(TileColour.EPIC, DropItem.fromHypixelsPack("reforge_stones/giant_tooth")),

	SHINY_NECRON_HANDLE(TileColour.LEGENDARY, DropItem.plain(() -> Items.STICK).shiny()),
	SHINY_WITHER_HELMET(TileColour.LEGENDARY, DropItem.head("691129409789589ae1b43e1d828c06fc9a213b78348a68b7313bdd401d7485cc").shiny()),
	SHINY_WITHER_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.BLACK).shiny()),
	SHINY_WITHER_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.BLACK).shiny()),
	SHINY_WITHER_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.BLACK).shiny()),

	DARK_CLAYMORE(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/dark_claymore").withoutPack(() -> Items.STONE_SWORD)),
	NECRON_HANDLE(TileColour.LEGENDARY, DropItem.plain(() -> Items.STICK).shiny()),
	IMPLOSION_SCROLL(TileColour.EPIC, DropItem.plain(() -> Items.WRITABLE_BOOK).shiny()),
	SHADOW_WARP_SCROLL(TileColour.EPIC, DropItem.plain(() -> Items.WRITABLE_BOOK).shiny()),
	WITHER_SHIELD_SCROLL(TileColour.EPIC, DropItem.plain(() -> Items.WRITABLE_BOOK).shiny()),
	AUTO_RECOMBOBULATOR(TileColour.LEGENDARY, DropItem.head("5dff8dbbab15bfbb11e23b1f50b34ef548ad9832c0bd7f5a13791adad0057e1b")),
	WITHER_HELMET(TileColour.LEGENDARY, DropItem.head("691129409789589ae1b43e1d828c06fc9a213b78348a68b7313bdd401d7485cc")),
	WITHER_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.BLACK)),
	WITHER_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.BLACK)),
	WITHER_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.BLACK)),
	WITHER_CLOAK(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/wither_cloak_sword").withoutPack(() -> Items.STONE_SWORD)),
	WITHER_BLOOD(TileColour.EPIC, DropItem.fromHypixelsPack("reforge_stones/wither_blood")),
	WITHER_CATALYST(TileColour.RARE, DropItem.fromHypixelsPack("uncategorized/wither_catalyst").shiny()),
	PRECURSOR_GEAR(TileColour.EPIC, DropItem.fromHypixelsPack("reforge_stones/precursor_gear")),
	GOLDOR_THE_FISH(TileColour.SPECIAL, DropItem.head("30a5bc72f376faf865f3e017d93303384ebfbded4cdf2a6491a2617fbe31f625").shiny()),
	MAXOR_THE_FISH(TileColour.SPECIAL, DropItem.head("cdf74e323ed41436965f5c57ddf2815d5332fe999e68fbb9d6cf5c8bd4139f").shiny()),
	STORM_THE_FISH(TileColour.SPECIAL, DropItem.head("14b0e504006ca28d853e43fdcecdbe757a64ead29bb86b5c4198e5b713de7817").shiny()),

	FIRST_MASTER_STAR(TileColour.EPIC, DropItem.head("6136724745c8c9abc75cdf2205f2cd1d33e6bfefa415f995be76922912169ec9")),
	SECOND_MASTER_STAR(TileColour.EPIC, DropItem.head("ad9913a661c38f5f700b80798a8c485d332d78345b7671d0a248a84b2099bf4e")),
	THIRD_MASTER_STAR(TileColour.EPIC, DropItem.head("d71b954e89aed156f90fafce6dc7788ac76b6466cecca3a4f4ec1e463eb914a1")),
	FOURTH_MASTER_STAR(TileColour.EPIC, DropItem.head("d37a159687be36877d4e3b05f61bb598d8331c79108acc3c1af80f2253892bb2")),
	FIFTH_MASTER_STAR(TileColour.EPIC, DropItem.head("71c8042527f81c8e293e2810113489f4394cc6efe15d1afac431571c73b62dc4")),
	MASTER_SKULL_TIER_1(TileColour.COMMON, DropItem.head("246d0d3d1069165a4523a858058a090c70b7429929abc869009cb6ebfcde7506")),
	MASTER_SKULL_TIER_2(TileColour.COMMON, DropItem.head("246d0d3d1069165a4523a858058a090c70b7429929abc869009cb6ebfcde7506")),
	MASTER_SKULL_TIER_3(TileColour.UNCOMMON, DropItem.head("ba153afeda1f80cb382b5cc317175102a1d9fbd1d6c26c925433979a63565014")),
	MASTER_SKULL_TIER_4(TileColour.UNCOMMON, DropItem.head("ba153afeda1f80cb382b5cc317175102a1d9fbd1d6c26c925433979a63565014")),
	MASTER_SKULL_TIER_5(TileColour.RARE, DropItem.head("910f9f1085d407141eb77617a4abdaaa08d8af33b960200fe8c126c1d1445682")),

	BONZO_SHARD(TileColour.EPIC, DropItem.head("91e79f7e628f21f427610cc6ced0ff153e21880d61cbac673bf862b1d4e4426b")),
	SCARF_SHARD(TileColour.EPIC, DropItem.head("7de7bbbdf22bfe17980d4e20687e386f11d59ee1db6f8b4762391b79a5ac532d")),
	THORN_SHARD(TileColour.EPIC, DropItem.head("8b6a72138d69fbbd2fea3fa251cabd87152e4f1c97e5f986bf685571db3cc0")),
	WITHER_SHARD(TileColour.RARE, DropItem.plain(() -> Items.WITHER_SKELETON_SKULL)),
	APEX_DRAGON_SHARD(TileColour.LEGENDARY, DropItem.head("1e4be873e7c2eb2f106cea349b5fa64b814f819a9372781074fb5091c46deaec")),
	POWER_DRAGON_SHARD(TileColour.LEGENDARY, DropItem.head("28ea6980418efc7ab98d28a1a371213e68e7ce786e6661315aee29b589b43fee")),

	RECOMBOBULATOR_3000(TileColour.LEGENDARY, DropItem.head("57ccd36dc8f72adcb1f8c8e61ee82cd96ead140cf2a16a1366be9b5a8e3cc3fc")),
	FUMING_POTATO_BOOK(TileColour.EPIC, DropItem.plain(() -> Items.WRITTEN_BOOK).shiny()),
	HOT_POTATO_BOOK(TileColour.EPIC, DropItem.plain(() -> Items.BOOK).shiny()),

	DYE_TENTACLE(TileColour.LEGENDARY, DropItem.head(DyeLooks.skin("Tentacle Dye"))),
	ANANKE_SHARD(TileColour.LEGENDARY, DropItem.head("f38190c099877dbf4ac20e4e658f633ec499e56fac736d707fbf0c39bdf4a2e4")),
	HELLSTORM_STAFF(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/hellstorm_wand")),
	TORMENTOR(TileColour.LEGENDARY, DropItem.fromHypixelsPack("island_relevant/crimson_isle/tormentor").withoutPack(() -> Items.IRON_SWORD)),
	ANANKE_FEATHER(TileColour.RARE, DropItem.plain(() -> Items.FEATHER).shiny()),
	BURNING_KUUDRA_CORE(TileColour.RARE, DropItem.head("368743497820c08627d2cc5e891c0f9fc3793f75b6e41e140ac9b007d3b505a5")),
	NETHER_FORTRESS_BOSS_TRAVEL_SCROLL(TileColour.EPIC, DropItem.plain(() -> Items.MAP)),
	RUNIC_STAFF(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/aurora_staff").withoutPack(() -> Items.BLAZE_ROD)),
	HOLLOW_WAND(TileColour.LEGENDARY, DropItem.fromHypixelsPack("island_relevant/crimson_isle/armors/hollow/hollow_wand").withoutPack(() -> Items.FEATHER).shiny()),
	MANDRAA(TileColour.RARE, DropItem.fromHypixelsPack("power_stones/mandraa")),
	MOLTEN_NECKLACE(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/molten_necklace")),
	MOLTEN_CLOAK(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/molten_cloak")),
	MOLTEN_BELT(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/molten_belt")),
	MOLTEN_BRACELET(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/molten_bracelet")),
	KUUDRA_MANDIBLE(TileColour.LEGENDARY, DropItem.fromHypixelsPack("reforge_stones/kuudra_mandible")),
	WHEEL_OF_FATE(TileColour.RARE, DropItem.head("5c87f59b02886fef594eaebb46dc337aabb845b2c41bb4d238c12607d8a09544")),
	HEAVY_PEARL(TileColour.LEGENDARY, DropItem.fromHypixelsPack("uncategorized/heavy_pearl")),
	KUUDRA_TEETH(TileColour.EPIC, DropItem.fromHypixelsPack("uncategorized/kuudra_teeth")),
	KUUDRA_TENTACLE(TileColour.RARE, DropItem.fromHypixelsPack("island_relevant/crimson_isle/kuudra/kuudra_tentacle")),

	AURORA_HELMET(TileColour.LEGENDARY, DropItem.head("763d2fe93881b4f26cbe1dd3b09da7cc48dbcdc568d19852ad635d5d16859611")),
	AURORA_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.AURORA_CHESTPLATE)),
	AURORA_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.AURORA_LEGGINGS)),
	AURORA_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.AURORA_BOOTS)),

	CRIMSON_HELMET(TileColour.LEGENDARY, DropItem.head("5051c83d9ebf69013f1ec8c9efc979ec2d925a921cc877ff64abe09aadd2f6cc")),
	CRIMSON_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.CRIMSON_CHESTPLATE)),
	CRIMSON_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.CRIMSON_LEGGINGS)),
	CRIMSON_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.CRIMSON_BOOTS)),

	TERROR_HELMET(TileColour.LEGENDARY, DropItem.head("52af8833697c81b46e83c8f1895266e606efbb3a59f1c3b4ca2816da2bcfa9d6")),
	TERROR_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.TERROR_CHESTPLATE)),
	TERROR_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.TERROR_LEGGINGS)),
	TERROR_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.TERROR_BOOTS)),

	FERVOR_HELMET(TileColour.LEGENDARY, DropItem.head("bc6e137e2a6a501dfc854ca900b5b681227dea4d5a9616849a3a68f09c6dc327")),
	FERVOR_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.FERVOR_CHESTPLATE)),
	FERVOR_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.FERVOR_LEGGINGS)),
	FERVOR_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.FERVOR_BOOTS)),

	HOLLOW_HELMET(TileColour.LEGENDARY, DropItem.head("4aacd705a29b790528a70ee93a1cbd92c029601a762d52805f60460e7a7ff8f7")),
	HOLLOW_CHESTPLATE(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_CHESTPLATE, LeatherColour.HOLLOW_CHESTPLATE)),
	HOLLOW_LEGGINGS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_LEGGINGS, LeatherColour.HOLLOW_LEGGINGS)),
	HOLLOW_BOOTS(TileColour.LEGENDARY, DropItem.leather(() -> Items.LEATHER_BOOTS, LeatherColour.HOLLOW_BOOTS)),

	DAEMON_SHARD(TileColour.LEGENDARY, DropItem.head("acb33d965439c38a875e859e4eee7785a9a6dad979bf11bb6fb95849ede2841")),
	LORD_JAWBUS_SHARD(TileColour.LEGENDARY, DropItem.head("a0dbb5093a3f9d770e8da4d97675c7ca26b0638f2da3a3b656f7ccad5c198b71")),
	MOLTENFISH_SHARD(TileColour.LEGENDARY, DropItem.head("b403ea1ab4359a775bf6161c3c39fe8cd8b331893e9c936cab77fe5b7651d066")),
	CINDERBAT_SHARD(TileColour.LEGENDARY, DropItem.head("e38095154f8529b61145812746f8939b0097a48a5bb328fa396821bb486560c6")),
	TAURUS_SHARD(TileColour.LEGENDARY, DropItem.head("1642a06cd75ef307c1913ba7a224fb2082d8a2c5254fd1bf006125a087a9a868")),
	HELLWISP_SHARD(TileColour.LEGENDARY, DropItem.head("199c3470ba4317913717ab36b626aec0b563266e28b3a517d71e9a0af0c90f96")),
	XYZ_SHARD(TileColour.EPIC, DropItem.head("4e8f19def33085db564909fc8c1b2eabc0ebc59cd89665f31e580f1fc2497b58")),
	BARBARIAN_DUKE_X_SHARD(TileColour.EPIC, DropItem.head("5951d7428cd5f4a73f9428e8b3075f717dbfdd28679c4ec842bff8a0d51299df")),
	FIRE_EEL_SHARD(TileColour.EPIC, DropItem.head("c63704a7fc7d437f7b923e23e9a08ae3bbe28937df4dafa9e3e8725b2ce4afa5")),
	FLARE_SHARD(TileColour.EPIC, DropItem.head("737623f79f7eb4f3f80da65b652cc44b2148eea41f9ffe2e86a23bdf49ab77b1")),
	LAVA_FLAME_SHARD(TileColour.RARE, DropItem.head("b78ef2e4cf2c41a2d14bfde9caff10219f5b1bf5b35a49eb51c6467882cb5f0")),
	KADA_KNIGHT_SHARD(TileColour.RARE, DropItem.head("74e9c6e98582ffd8ff8feb3322cd1849c43fb16b158abb11ca7b42eda7743eb")),
	MATCHO_SHARD(TileColour.RARE, DropItem.head("ef2daabb78a1f7aa12d145d88c0ca46b9e856f5534e9286e555faf0c291f4fd5")),
	WITHER_SPECTRE_SHARD(TileColour.RARE, DropItem.head("f6aa5acfd973f67ba8e249ae07a11ae7ca713c900d90d09ce0903c79ddd7dd9e")),
	MAGMA_SLUG_SHARD(TileColour.UNCOMMON, DropItem.head("38957d5023c937c4c41aa2412d43410bda23cf79a9f6ab36b76fef2d7c429")),
	BEZAL_SHARD(TileColour.COMMON, DropItem.head("2690d3097a97da8fd872680f3fb897c77e40b1b1eb88d082a7e2f6a48179dc6c")),

	FEATHER_FALLING(DropItem.book()),
	FEROCIOUS_MANA(DropItem.book()),
	GIANT_KILLER(DropItem.book()),
	HARDENED_MANA(DropItem.book()),
	INFINITE_QUIVER(DropItem.book()),
	LETHALITY(DropItem.book()),
	MANA_VAMPIRE(DropItem.book()),
	OVERLOAD(DropItem.book()),
	REJUVENATE(DropItem.book()),
	STRONG_MANA(DropItem.book()),
	THUNDERLORD(DropItem.book()),
	ULTIMATE_BANK(DropItem.book()),
	ULTIMATE_COMBO(DropItem.book()),
	ULTIMATE_FATAL_TEMPO(DropItem.book()),
	ULTIMATE_INFERNO(DropItem.book()),
	ULTIMATE_JERRY(DropItem.book()),
	ULTIMATE_LAST_STAND(DropItem.book()),
	ULTIMATE_LEGION(DropItem.book()),
	ULTIMATE_NO_PAIN_NO_GAIN(DropItem.book()),
	ULTIMATE_ONE_FOR_ALL(DropItem.book()),
	ULTIMATE_REND(DropItem.book()),
	ULTIMATE_SOUL_EATER(DropItem.book()),
	ULTIMATE_SWARM(DropItem.book()),
	ULTIMATE_WISDOM(DropItem.book()),
	ULTIMATE_WISE(DropItem.book());

	private final TileColour rarity;
	private final DropItem item;

	Drop(DropItem book) {
		this(null, book);
	}

	Drop(TileColour rarity, DropItem item) {
		this.rarity = rarity;
		this.item = item;
	}

	public DropItem item() {
		return item;
	}

	public ItemStack stack() {
		return item.stack(name());
	}

	TileColour rarity() {
		return rarity;
	}

	public boolean isBook() {
		return item.item().get() == Items.ENCHANTED_BOOK;
	}

	public static Drop named(String skyBlockName) {
		String wanted = skyBlockName.toUpperCase(Locale.ROOT);
		for (Drop drop : values()) {
			if (drop.name().equals(wanted)) return drop;
		}
		return null;
	}

	public static void warmHeads() {
		SkinManager skins = Minecraft.getInstance().getSkinManager();
		for (Drop drop : values()) drop.item.warmHead(drop.name(), skins);
	}
}
