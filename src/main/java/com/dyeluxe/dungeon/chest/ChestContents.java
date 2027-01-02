package com.dyeluxe.dungeon.chest;

import com.dyeluxe.chat.ChatText;
import com.dyeluxe.dungeon.loot.ChestKind;
import com.dyeluxe.dungeon.loot.Drop;
import com.dyeluxe.dungeon.loot.ChestRun;
import com.dyeluxe.dungeon.loot.LootPool;
import com.dyeluxe.dungeon.loot.PoolDrop;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record ChestContents(ChestMenu menu) {
	public static final int ROWS = 6;
	public static final int OPEN_BUTTON = 31;
	public static final int CLOSE_BUTTON = 49;
	private static final int LOOT_ROWS = 3;
	private static final int LOOT_SLOTS = LOOT_ROWS * AbstractContainerMenu.SLOTS_PER_ROW;
	private static final int ALL_SLOTS = ROWS * AbstractContainerMenu.SLOTS_PER_ROW;
	private static final String OPEN_BUTTON_NAME = "Open Reward Chest";
	private static final String BACK_TO = "To ";

	public record Winner(ItemStack stack, PoolDrop drop) {
		public String name() {
			return ShownName.of(stack);
		}
	}

	boolean fits() {
		return menu.getRowCount() == ROWS;
	}

	private ItemStack item(int slot) {
		return menu.getSlot(slot).getItem();
	}

	private static String name(ItemStack stack) {
		return ChatText.plain(stack.getHoverName()).strip();
	}

	public boolean hasOpenButton() {
		return name(item(OPEN_BUTTON)).equals(OPEN_BUTTON_NAME);
	}

	public boolean hasCloseButton() {
		return !item(CLOSE_BUTTON).isEmpty();
	}

	private List<ItemStack> loot() {
		List<ItemStack> loot = new ArrayList<>();
		for (int slot = 0; slot < LOOT_SLOTS; slot++) {
			ItemStack stack = item(slot);
			if (!stack.isEmpty() && !name(stack).isEmpty()) loot.add(stack);
		}
		return loot;
	}

	public Set<String> lootNames() {
		Set<String> names = new HashSet<>();
		for (ItemStack stack : loot()) names.add(SkyBlockName.of(stack) + name(stack));
		return names;
	}

	private Map<Drop, ItemStack> drops() {
		Map<Drop, ItemStack> found = new EnumMap<>(Drop.class);
		for (ItemStack stack : loot()) {
			Drop drop = Drop.named(SkyBlockName.of(stack));
			if (drop != null) found.putIfAbsent(drop, stack);
		}
		return found;
	}

	public Winner winner(LootPool pool) {
		Map<Drop, ItemStack> found = drops();
		PoolDrop best = pool.best(found.keySet());
		return best == null ? null : new Winner(found.get(best.drop()), best);
	}

	public ChestRun run(ChestKind kind) {
		for (int slot = LOOT_SLOTS; slot < ALL_SLOTS; slot++) {
			ItemStack stack = item(slot);
			if (stack.is(Items.ARROW)) return runBehind(stack, kind);
		}
		return ChestRun.withShortName(SidebarRun.shortName());
	}

	private ChestRun runBehind(ItemStack backArrow, ChestKind kind) {
		for (Component line : backArrow.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines()) {
			String text = ChatText.plain(line);
			if (text.startsWith(BACK_TO)) return runNamed(text.substring(BACK_TO.length()), kind);
		}
		return null;
	}

	private ChestRun runNamed(String menuName, ChestKind kind) {
		ChestRun run = ChestRun.withMenuName(menuName);
		if (run != null || !ChestRun.isRunMenu(menuName)) return run;
		return ChestRun.behindCutName(menuName, CroesusRun.lastClicked(), drops().keySet(), kind);
	}
}
