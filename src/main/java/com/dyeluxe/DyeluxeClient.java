package com.dyeluxe;

import com.dyeluxe.aura.Auras;
import com.dyeluxe.badge.NameBadges;
import com.dyeluxe.command.DyeluxeCommand;
import com.dyeluxe.config.OldFiles;
import com.dyeluxe.config.Settings;
import com.dyeluxe.drop.DropPreview;
import com.dyeluxe.drop.DyeJingle;
import com.dyeluxe.drop.DyePurchases;
import com.dyeluxe.dungeon.chest.CaseOpening;
import com.dyeluxe.dungeon.roll.RollPipelines;
import com.dyeluxe.dye.DyeCollection;
import com.dyeluxe.dye.DyeLooks;
import com.dyeluxe.dye.DyeSources;
import com.dyeluxe.dye.NewProfileHint;
import com.dyeluxe.gui.DyeluxeScreen;
import com.dyeluxe.hypixel.Hypixel;
import com.dyeluxe.hypixel.PlayerRank;
import com.dyeluxe.online.ServerConnection;
import com.dyeluxe.skill.SkillDrops;
import com.dyeluxe.pirate.HeldChat;
import com.dyeluxe.pirate.HeldDropLines;
import com.dyeluxe.pirate.PiratePopup;
import com.dyeluxe.render.BigItem3D;
import com.dyeluxe.render.Head3D;
import com.dyeluxe.render.Item3D;
import com.dyeluxe.render.Entity3D;
import com.dyeluxe.dungeon.drop.DungeonDrops;
import com.dyeluxe.kuudra.KuudraDrops;
import com.dyeluxe.slayer.HiddenItems;
import com.dyeluxe.slayer.SlayerDrops;
import com.dyeluxe.totem.TotemPop;

import net.fabricmc.api.ClientModInitializer;

public class DyeluxeClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		OldFiles.tidy();
		Settings.load();
		DyeCollection.load();
		NewProfileHint.init();
		DyeSources.load();
		DyeLooks.init();
		Hypixel.init();
		PlayerRank.init();
		ServerConnection.init();
		NameBadges.init();
		Auras.init();
		DyePurchases.init();
		DyeJingle.init();
		DropPreview.init();
		DyeluxeCommand.init();
		HeldChat.init();
		HeldDropLines.init();
		PiratePopup.init();
		TotemPop.init();
		SlayerDrops.init();
		HiddenItems.init();
		DungeonDrops.init();
		KuudraDrops.init();
		SkillDrops.init();
		Head3D.init();
		Entity3D.init();
		Item3D.init();
		BigItem3D.init();
		RollPipelines.init();
		CaseOpening.init();
		DyeluxeScreen.register();
	}
}
