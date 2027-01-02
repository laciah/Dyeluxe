package com.dyeluxe.gui.options;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.config.Settings;
import com.dyeluxe.config.SkillSettings;
import com.dyeluxe.dungeon.chest.CaseOpening;
import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.gui.draw.Colours;
import com.dyeluxe.online.ServerConnection;
import com.dyeluxe.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

final class OptionCatalogue {
	private static final int BLACK = 0x000000;
	private static final int WHITE = 0xFFFFFF;
	private static final int BINGO_BLUE = 0x002FA7;
	private static final int CHOCOLATE = 0x7B3F00;
	private static final Component ACCENT_HINT = Component.literal("Choose a dye colour for the menu's accent colour.");
	private static final String NEEDS_PIRATE = "Choose Pirate Token as the drop animation first.";
	private static final String NEEDS_ANY_PIRATE = "Choose Pirate Token as a drop animation in any tab first.";
	private static final String NEEDS_ANIMATION = "Choose a drop animation first.";
	private static final String NEEDS_TOTEM = "Only Totem Pop needs this, Pirate Token always shows the name.";
	private static final String NEEDS_CASE_OPENING = "Turn on Case Opening first.";

	private final AnimationDropdown dyeAnimations;
	private final AnimationDropdown slayerAnimations;
	private final AnimationDropdown dungeonAnimations;
	private final AnimationDropdown kuudraAnimations;
	private final Map<Skill, AnimationDropdown> skillAnimations;
	private final AccentDropdown accents;
	private final Runnable openVolume;
	private final Runnable askToDisconnect;
	private Component boughtHint;
	private ChatFormatting boughtPurple;

	OptionCatalogue(AnimationDropdown dyeAnimations, AnimationDropdown slayerAnimations,
			AnimationDropdown dungeonAnimations, AnimationDropdown kuudraAnimations,
			Map<Skill, AnimationDropdown> skillAnimations, AccentDropdown accents,
			Runnable openVolume, Runnable askToDisconnect) {
		this.dyeAnimations = dyeAnimations;
		this.slayerAnimations = slayerAnimations;
		this.dungeonAnimations = dungeonAnimations;
		this.kuudraAnimations = kuudraAnimations;
		this.skillAnimations = skillAnimations;
		this.accents = accents;
		this.openVolume = openVolume;
		this.askToDisconnect = askToDisconnect;
	}

	List<OptionGroup> effects() {
		return List.of(
				new OptionGroup("Animation", OptionGroup.LEFT,
						new DropdownOption("Drop Animation", dyeAnimations::hint, dyeAnimations),
						new SwitchOption("Hide Drop Message", "Holds your dye drop message until the pirate token animation shows the dye, then puts it in chat.",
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
						new DropdownOption("Drop Animation", slayerAnimations::hint, slayerAnimations),
						new SwitchOption("Show Item Name", "Shows the drop title and the item's name above it.",
								Settings::slayerNames, Settings::setSlayerNames)
								.greyedOutUnless(Settings::slayersAnimated, NEEDS_ANIMATION)
								.greyedOutUnless(() -> !Settings.slayersUsePirateToken(), NEEDS_TOTEM)),
				new OptionGroup("Drops", OptionGroup.RIGHT,
						new SwitchOption("High Class Archfiend Helmet",
								"Plays a special animation when your helmet doubles or deletes a slayer drop.",
								Settings::slayerHelmet, Settings::setSlayerHelmet)
								.greyedOutUnless(Settings::slayersAnimated, NEEDS_ANIMATION),
						new SwitchOption("Hide Drop Message",
								"Holds your slayer drop message until the pirate token animation shows the drop, then puts it in chat.",
								Settings::slayerHideMessage, Settings::setSlayerHideMessage)
								.greyedOutUnless(Settings::slayersUsePirateToken, NEEDS_PIRATE),
						new SwitchOption("Hide Dropped Items", "Hides the items your slayer boss drops for 3.5 seconds.",
								Settings::slayerHideItems, Settings::setSlayerHideItems)));
	}

	List<OptionGroup> dungeons() {
		return List.of(
				new OptionGroup("Animation", OptionGroup.LEFT,
						new DropdownOption("Drop Animation", dungeonAnimations::hint, dungeonAnimations),
						new SwitchOption("Show Item Name", "Shows the drop title and the item's name above it.",
								Settings::dungeonNames, Settings::setDungeonNames)
								.greyedOutUnless(Settings::dungeonsAnimated, NEEDS_ANIMATION)
								.greyedOutUnless(() -> Settings.dungeonAnimation() != Settings.Animation.PIRATE, NEEDS_TOTEM),
						new SwitchOption("High Class Archfiend Helmet",
								"Plays a special animation when your helmet doubles or deletes a rare dungeon drop.",
								Settings::dungeonHelmet, Settings::setDungeonHelmet)
								.greyedOutUnless(Settings::dungeonsAnimated, NEEDS_ANIMATION)),
				new OptionGroup("Reward Chests", OptionGroup.RIGHT,
						new SwitchOption("Case Opening", "Opens Obsidian and Bedrock chests from every floor like a CS case.",
								Settings::caseOpening, OptionCatalogue::setCaseOpening),
						new SwitchOption("Case Opening in Croesus", "Opens cases at Croesus too, and hides what is inside until you open them.",
								Settings::caseInCroesus, Settings::setCaseInCroesus)
								.greyedOutUnless(Settings::caseOpening, NEEDS_CASE_OPENING)));
	}

	List<OptionGroup> kuudra() {
		return List.of(
				new OptionGroup("Animation", OptionGroup.LEFT,
						new DropdownOption("Drop Animation", kuudraAnimations::hint, kuudraAnimations),
						new SwitchOption("Show Item Name", "Shows the drop title and the item's name above it.",
								Settings.KUUDRA::names, Settings.KUUDRA::setNames)
								.greyedOutUnless(Settings.KUUDRA::animated, NEEDS_ANIMATION)
								.greyedOutUnless(() -> !Settings.KUUDRA.usesPirateToken(), NEEDS_TOTEM),
						new SwitchOption("High Class Archfiend Helmet",
								"Plays a special animation when your helmet doubles or deletes a rare Kuudra drop.",
								Settings.KUUDRA::helmet, Settings.KUUDRA::setHelmet)
								.greyedOutUnless(Settings.KUUDRA::animated, NEEDS_ANIMATION)),
				new OptionGroup("Reward Chests", OptionGroup.RIGHT,
						new SwitchOption("Case Opening", "Opens Paid Chests from every Kuudra tier like a CS case.",
								Settings::kuudraCaseOpening, OptionCatalogue::setKuudraCaseOpening),
						new SwitchOption("Case Opening in Vesuvius", "Opens cases at Vesuvius and Croesus too, and hides what is inside until you open them.",
								Settings::kuudraCaseInVesuvius, Settings::setKuudraCaseInVesuvius)
								.greyedOutUnless(Settings::kuudraCaseOpening, NEEDS_CASE_OPENING)));
	}

	List<OptionGroup> skill(Skill skill) {
		SkillSettings settings = skill.settings();
		AnimationDropdown animations = skillAnimations.get(skill);
		return List.of(
				new OptionGroup("Animation", OptionGroup.LEFT,
						new DropdownOption("Drop Animation", animations::hint, animations),
						new SwitchOption("Show Item Name", "Shows the drop title and the item's name above it.",
								settings::names, settings::setNames)
								.greyedOutUnless(settings::animated, NEEDS_ANIMATION)
								.greyedOutUnless(() -> !settings.usesPirateToken(), NEEDS_TOTEM)),
				new OptionGroup("Drops", OptionGroup.RIGHT,
						new SwitchOption("High Class Archfiend Helmet",
								"Plays a special animation when your helmet doubles or deletes one of these drops.",
								settings::helmet, settings::setHelmet)
								.greyedOutUnless(settings::animated, NEEDS_ANIMATION),
						new SwitchOption("Hide Drop Message", "Holds the drop message until the animation shows your drop, then puts it in chat.",
								settings::hideMessage, settings::setHideMessage)
								.greyedOutUnless(settings::usesPirateToken, NEEDS_PIRATE)));
	}

	List<OptionGroup> settings() {
		return List.of(
				new OptionGroup("Menu", OptionGroup.LEFT, new DropdownOption("Accent Colour", () -> ACCENT_HINT, accents)),
				new OptionGroup("Screenshot", OptionGroup.LEFT,
						new SwitchOption("Auto Screenshot", "Takes a screenshot of your dye drop automatically.",
								Settings::autoScreenshot, Settings::setAutoScreenshot)),
				new OptionGroup("Servers", OptionGroup.RIGHT,
						new SwitchOption("Work Outside of SkyBlock", "Lets the features work in singleplayer and on other servers too.",
								Settings::workOutside, Settings::setWorkOutside),
						new SwitchOption("Dyeluxe Server", "See Dyeluxe cosmetics.",
								Settings::dyeluxeServer, this::setDyeluxeServer)),
				new OptionGroup("Sound", OptionGroup.RIGHT,
						new ButtonOption("Animation Sound Volume", "How loud the Pirate Token and Sprite Gizmo animations are.", "Adjust", openVolume)
								.greyedOutUnless(Settings::pirateTokenChosen, NEEDS_ANY_PIRATE)));
	}

	private void setDyeluxeServer(boolean on) {
		if (on) ServerConnection.set(true);
		else askToDisconnect.run();
	}

	private static void setCaseOpening(boolean on) {
		Settings.setCaseOpening(on);
		CaseOpening.getReady();
	}

	private static void setKuudraCaseOpening(boolean on) {
		Settings.setKuudraCaseOpening(on);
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
