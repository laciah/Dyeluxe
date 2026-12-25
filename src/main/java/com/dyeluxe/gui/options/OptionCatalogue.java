package com.dyeluxe.gui.options;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.Settings;
import com.dyeluxe.dungeon.chest.CaseOpening;
import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.gui.draw.Colours;
import com.dyeluxe.gui.page.InWorld;
import com.dyeluxe.slayer.SlayerDrops;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

final class OptionCatalogue {
	private static final int BLACK = 0x000000;
	private static final int WHITE = 0xFFFFFF;
	private static final int BINGO_BLUE = 0x002FA7;
	private static final int CHOCOLATE = 0x7B3F00;
	private static final Component ACCENT_HINT = Component.literal("Choose a dye colour for the menu's accent colour.");
	private static final String NEEDS_PIRATE = "Choose Pirate Token as the drop animation first.";
	private static final String NEEDS_ANIMATION = "Choose a drop animation first.";
	private static final String NEEDS_SLAYER_ANIMATION = "Turn on Rare Drop Animation first.";
	private static final String NEEDS_CASE_OPENING = "Turn on Case Opening first.";
	private static final String NEEDS_WORLD = "Join a world to choose drops.";

	private final AnimationDropdown animations;
	private final AccentDropdown accents;
	private final Runnable openDropPicker;
	private Component boughtHint;
	private ChatFormatting boughtPurple;

	OptionCatalogue(AnimationDropdown animations, AccentDropdown accents, Runnable openDropPicker) {
		this.animations = animations;
		this.accents = accents;
		this.openDropPicker = openDropPicker;
	}

	List<OptionGroup> effects() {
		return List.of(
				new OptionGroup("Animation", OptionGroup.LEFT,
						new DropdownOption("Drop Animation", animations::hint, animations),
						new SwitchOption("Hide Drop Message", "Holds your dye drop message until the pirate token shows the dye, then puts it in chat.",
								Settings::hideDropMessage, Settings::setHideDropMessage)
								.greyedOutUnless(() -> Settings.animation() == Settings.Animation.PIRATE, NEEDS_PIRATE),
						new SwitchOption("High Class Archfiend Helmet",
								"Plays a special animation when your helmet doubles or deletes your dye drop.",
								Settings::archfiendHelmet, Settings::setArchfiendHelmet)
								.greyedOutUnless(() -> Settings.animation() != Settings.Animation.NONE, NEEDS_ANIMATION)),
				new OptionGroup("Aura", OptionGroup.LEFT,
						new SwitchOption("Custom Aura Particles", "Aura particles play around you when you drop a dye.",
								Settings::auraParticles, Settings::setAuraParticles),
						new SwitchOption("Aura on Other Players", "Plays the aura around other players when they drop a dye near you.",
								Settings::auraOthers, Settings::setAuraOthers)),
				new OptionGroup("Purchases", OptionGroup.RIGHT,
						new SwitchOption("Custom Dye Message", "Puts the dye drop message for purchasable dyes in chat.",
								Settings::purchaseMessage, Settings::setPurchaseMessage),
						new SwitchOption("Animate Bought Dyes", this::boughtHint, Settings::animateBought, Settings::setAnimateBought)));
	}

	List<OptionGroup> slayers() {
		return List.of(
				new OptionGroup("Animation", OptionGroup.LEFT,
						new SwitchOption("Rare Drop Animation", "Plays a small totem pop when you get a rare drop from a slayer boss.",
								Settings::slayerDrops, OptionCatalogue::setSlayerDrops),
						new SwitchOption("Show Item Name", "Shows the drop title and the item's name above it.",
								Settings::slayerNames, Settings::setSlayerNames)
								.greyedOutUnless(Settings::slayerDrops, NEEDS_SLAYER_ANIMATION)),
				new OptionGroup("Drops", OptionGroup.RIGHT,
						new ButtonOption("Animated Drops", "Choose which slayer drops play the animation.", "Choose", openDropPicker)
								.greyedOutUnless(Settings::slayerDrops, NEEDS_SLAYER_ANIMATION)
								.greyedOutUnless(InWorld::now, NEEDS_WORLD),
						new SwitchOption("High Class Archfiend Helmet",
								"Plays a special animation when your helmet doubles or deletes a slayer drop.",
								Settings::slayerHelmet, Settings::setSlayerHelmet)
								.greyedOutUnless(Settings::slayerDrops, NEEDS_SLAYER_ANIMATION)));
	}

	List<OptionGroup> dungeons() {
		return List.of(new OptionGroup("Reward Chests", OptionGroup.LEFT,
				new SwitchOption("Case Opening", "Opens Obsidian and Bedrock chests from every floor like a CS case.",
						Settings::caseOpening, OptionCatalogue::setCaseOpening),
				new SwitchOption("Case Opening in Croesus", "Opens cases at Croesus too, and hides what is inside until you open them.",
						Settings::caseInCroesus, Settings::setCaseInCroesus)
						.greyedOutUnless(Settings::caseOpening, NEEDS_CASE_OPENING)));
	}

	List<OptionGroup> extras() {
		return List.of(new OptionGroup("Screenshot", OptionGroup.LEFT,
				new SwitchOption("Auto Screenshot", "Takes a screenshot of your dye drop automatically.",
						Settings::autoScreenshot, Settings::setAutoScreenshot)));
	}

	List<OptionGroup> settings() {
		return List.of(
				new OptionGroup("Menu", OptionGroup.LEFT, new DropdownOption("Accent Colour", () -> ACCENT_HINT, accents)),
				new OptionGroup("Servers", OptionGroup.RIGHT,
						new SwitchOption("Work Outside of SkyBlock", "Lets the features work in singleplayer and on other servers too.",
								Settings::workOutside, Settings::setWorkOutside)));
	}

	private static void setSlayerDrops(boolean on) {
		Settings.setSlayerDrops(on);
		if (on) SlayerDrops.warmHeads();
	}

	private static void setCaseOpening(boolean on) {
		Settings.setCaseOpening(on);
		CaseOpening.getReady();
	}

	private Component boughtHint() {
		ChatFormatting purple = DyeLooks.nameColour("Dark Purple Dye");
		if (boughtHint == null || purple != boughtPurple) {
			boughtPurple = purple;
			boughtHint = Component.literal("Animates purchases of the ")
					.append(Colours.tinted("Pure Black", ChatText.textColor(BLACK))).append(", ")
					.append(Colours.tinted("Pure White", WHITE)).append(", ")
					.append(Colours.tinted("Bingo Blue", BINGO_BLUE)).append(", ")
					.append(Colours.tinted("Chocolate", CHOCOLATE)).append(" and ")
					.append(Component.literal("Dark Purple").withStyle(purple)).append(" dyes.");
		}
		return boughtHint;
	}
}
