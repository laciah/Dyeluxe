package com.dyeluxe.dungeon.roll;

import com.dyeluxe.dungeon.chest.ChestContents.Winner;
import com.dyeluxe.dungeon.loot.Drop;
import com.dyeluxe.dungeon.loot.LootPool;
import com.dyeluxe.dungeon.loot.PoolDrop;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

final class CaseRoll {
	static final int TILES = 38;
	static final int WINNING_TILE = 34;
	private static final int EARLIEST_STOP = 10;
	private static final int LATEST_STOP = 90;
	private static final double WHOLE_TILE = 100;

	private final List<RollTile> tiles;
	private final double stopsAt;
	private String winnerName = "";
	private int winnerColour;

	private CaseRoll(List<RollTile> tiles, double stopsAt) {
		this.tiles = tiles;
		this.stopsAt = stopsAt;
	}

	static CaseRoll of(LootPool pool, Winner winner, RandomGenerator random) {
		List<RollTile> tiles = new ArrayList<>();
		Map<Drop, ItemStack> stacks = new EnumMap<>(Drop.class);
		for (int index = 0; index < TILES; index++) {
			PoolDrop drop = pool.randomFiller(random);
			tiles.add(new RollTile(stacks.computeIfAbsent(drop.drop(), Drop::stack), drop.tileColour()));
		}
		CaseRoll roll = withRandomStop(tiles, random);
		roll.landOn(winner);
		return roll;
	}

	static CaseRoll withRandomStop(List<RollTile> tiles, RandomGenerator random) {
		return new CaseRoll(tiles, random.nextInt(EARLIEST_STOP, LATEST_STOP + 1) / WHOLE_TILE);
	}

	void landOn(Winner winner) {
		tiles.set(WINNING_TILE, new RollTile(winner.stack().copy(), winner.drop().tileColour()));
		winnerName = winner.name();
		winnerColour = winner.drop().rarity().colour();
	}

	List<RollTile> tiles() {
		return tiles;
	}

	String winnerName() {
		return winnerName;
	}

	int winnerColour() {
		return winnerColour;
	}

	double stopsAt() {
		return stopsAt;
	}

	double underLine(TileBox box, double time) {
		int start = box.reach();
		long stop = box.leftOf(WINNING_TILE) + Math.round(box.width() * stopsAt);
		return start + (stop - start) * RollTimeline.distanceRolled(time);
	}
}
