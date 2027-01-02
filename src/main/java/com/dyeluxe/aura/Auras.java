package com.dyeluxe.aura;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.aura.engine.DyeAura;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.Entity;

import java.util.concurrent.TimeUnit;

public final class Auras {
	private static final long LONGEST_AURA = TimeUnit.SECONDS.toNanos(8);
	private static final WorldStage WORLD = new WorldStage();

	private static DyeAura current;
	private static long ownUntil = System.nanoTime();
	private static long runningUntil;

	private Auras() {}

	public static void init() {
		AuraCatalogue.init();
		ClientTickEvents.END_CLIENT_TICK.register(client -> tick());
		ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((client, level) -> reset());
	}

	public static boolean has(String dye) {
		return AuraCatalogue.find(dye) != null;
	}

	public static void start(String dye) {
		WORLD.moveToSelf();
		if (startInWorld(dye)) ownUntil = System.nanoTime() + LONGEST_AURA;
	}

	public static void startOn(String dye, Entity player) {
		if (player == null || System.nanoTime() - ownUntil < 0 || !has(dye)) return;
		WORLD.moveTo(player);
		startInWorld(dye);
	}

	private static boolean startInWorld(String dye) {
		DyeAura aura = AuraCatalogue.find(dye);
		if (aura == null) return false;
		stop();
		current = aura;
		aura.start(WORLD);
		runningUntil = System.nanoTime() + LONGEST_AURA;
		return true;
	}

	private static void tick() {
		if (WORLD.isOnOther() && System.nanoTime() - runningUntil > 0) WORLD.moveToSelf();
		try {
			if (current != null) current.tick();
		} catch (RuntimeException error) {
			Dyeluxe.LOGGER.warn("[Dyeluxe] Aura stopped after an error", error);
			stop();
		}
	}

	private static void reset() {
		stop();
		WORLD.moveToSelf();
	}

	private static void stop() {
		if (current != null) current.stop();
		current = null;
	}
}
