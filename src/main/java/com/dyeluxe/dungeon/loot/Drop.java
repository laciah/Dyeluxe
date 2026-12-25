package com.dyeluxe.dungeon.loot;

import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.item.DropItem;
import com.dyeluxe.render.HeadItem;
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

	FEATHER_FALLING(DropItem.book()),
	GIANT_KILLER(DropItem.book()),
	INFINITE_QUIVER(DropItem.book()),
	LETHALITY(DropItem.book()),
	OVERLOAD(DropItem.book()),
	REJUVENATE(DropItem.book()),
	THUNDERLORD(DropItem.book()),
	ULTIMATE_BANK(DropItem.book()),
	ULTIMATE_COMBO(DropItem.book()),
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
		for (Drop drop : values()) {
			if (drop.item.skin() != null) skins.get(HeadItem.profile(drop.name(), drop.item.skin()));
		}
	}
}
