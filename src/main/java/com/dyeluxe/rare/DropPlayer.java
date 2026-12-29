package com.dyeluxe.rare;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.config.Settings;
import com.dyeluxe.pirate.PiratePopup;
import com.dyeluxe.pirate.subject.WonItems;
import com.dyeluxe.rare.sound.PopupSound;
import com.dyeluxe.totem.ItemRow;
import com.dyeluxe.totem.PopMode;
import com.dyeluxe.totem.SmallItem;
import com.dyeluxe.totem.TotemPop;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class DropPlayer {
	private final String id;
	private final Supplier<Settings.Animation> animation;
	private final BooleanSupplier namesOn;
	private final Predicate<Minecraft> mustWait;
	private final DropQueue queue = new DropQueue();
	private List<DropPop> showing = List.of();
	private ItemRow row;

	public DropPlayer(String id, Supplier<Settings.Animation> animation, BooleanSupplier namesOn, Predicate<Minecraft> mustWait) {
		this.id = id;
		this.animation = animation;
		this.namesOn = namesOn;
		this.mustWait = mustWait;
	}

	public void init() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Dyeluxe.id(id), new DropNames(this)::draw);
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(queue::clear));
	}

	public void play(RareDrop drop, DropTitle title) {
		Minecraft client = Minecraft.getInstance();
		client.execute(() -> {
			ItemStack stack = drop.stack();
			ResolvableProfile face = stack.get(DataComponents.PROFILE);
			var skin = face == null ? null : client.playerSkinRenderCache().lookup(face);
			queue.add(new DropPop(drop, title, stack, skin, PopMode.NONE), System.nanoTime());
		});
	}

	public void applyResult(HelmetResult result) {
		Minecraft.getInstance().execute(() -> applyResult(result, System.nanoTime()));
	}

	void applyResult(HelmetResult result, long now) {
		if (!queue.applyResult(result) && !changePlaying(result)) queue.keepForLater(result, now);
	}

	private boolean changePlaying(HelmetResult result) {
		if (PiratePopup.changeResultLate(result.drop().name(), result.doubled())) return true;
		boolean changed = onScreen() && TotemPop.smallCanChange() && DropPop.applyResult(showing, result);
		if (changed) {
			TotemPop.changeSmall(items());
			row = TotemPop.row();
		}
		return changed;
	}

	private void tick(Minecraft client) {
		if (!queue.tick()) return;
		if (client.player == null || client.player.itemActivation().isActive() || PiratePopup.busy()) return;
		if (mustWait.test(client)) return;
		boolean totemPop = animation.get() != Settings.Animation.PIRATE;
		boolean spriteGizmo = !totemPop && queue.waiting().stream().allMatch(pop -> pop.drop().usesSpriteGizmo());
		int mostShown = totemPop ? ItemRow.MOST : DropQueue.MOST_WAITING;
		if (!queue.skinsReady(mostShown)) return;
		try {
			List<DropPop> pops = queue.take(mostShown);
			if (totemPop) playTotemPop(client, pops);
			else if (spriteGizmo) playSpriteGizmo(pops);
			else playPirateToken(pops);
		} catch (Exception error) {
			showing = List.of();
			Dyeluxe.LOGGER.error("[Dyeluxe] Failed to play rare drop animation", error);
		}
	}

	private void playTotemPop(Minecraft client, List<DropPop> pops) {
		showing = pops;
		TotemPop.playSmall(client, items());
		row = TotemPop.row();
	}

	private void playPirateToken(List<DropPop> pops) {
		showing = List.of();
		PiratePopup.play(new WonItems(pops.stream().map(DropPop::onPirateToken).toList()), PopupSound.ofPirateToken());
	}

	private void playSpriteGizmo(List<DropPop> pops) {
		showing = List.of();
		PiratePopup.play(new WonItems(pops.stream().map(DropPop::onSpriteGizmo).toList()), PopupSound.ofSpriteGizmo());
	}

	private List<SmallItem> items() {
		return showing.stream().map(DropPop::item).toList();
	}

	private boolean onScreen() {
		return !showing.isEmpty() && row == TotemPop.row();
	}

	boolean namesOnScreen() {
		return namesOn.getAsBoolean() && onScreen();
	}

	List<DropPop> showing() {
		return showing;
	}

	DropQueue queue() {
		return queue;
	}
}
