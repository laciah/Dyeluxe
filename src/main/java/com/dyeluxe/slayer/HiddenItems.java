package com.dyeluxe.slayer;

import com.dyeluxe.config.Settings;
import com.dyeluxe.hypixel.Hypixel;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

public final class HiddenItems {
	private static final int HIDDEN_TICKS = 70;

	private static final Set<Entity> DROPS = new HashSet<>();
	private static BossSpot lastBoss;

	private HiddenItems() {}

	public static void init() {
		ClientEntityEvents.ENTITY_LOAD.register(HiddenItems::onAppeared);
		ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> onGone(entity));
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> {
			DROPS.clear();
			lastBoss = null;
		});
	}

	private static boolean isOn() {
		return Settings.slayerHideItems() && Hypixel.featuresOn();
	}

	private static void onAppeared(Entity entity, ClientLevel level) {
		if (entity instanceof ItemEntity && isOn() && isByMyBoss(entity.position(), level)) DROPS.add(entity);
	}

	private static boolean isByMyBoss(Vec3 item, ClientLevel level) {
		if (lastBoss != null && lastBoss.dropped(item, System.nanoTime())) return true;
		return !level.getEntitiesOfClass(ArmorStand.class, BossSpot.tagsNear(item), BossTag::isMine).isEmpty();
	}

	private static void onGone(Entity entity) {
		DROPS.remove(entity);
		if (isOn() && BossTag.isMine(entity)) lastBoss = new BossSpot(entity.position(), System.nanoTime());
	}

	public static boolean hides(Entity entity) {
		return !DROPS.isEmpty() && entity.tickCount < HIDDEN_TICKS && DROPS.contains(entity) && Settings.slayerHideItems();
	}
}
