package com.dyeluxe.dungeon.loot;

import java.util.Collection;
import java.util.List;
import java.util.random.RandomGenerator;

public final class LootPool {
	private static final double COMMON_FILLERS = .4;

	private final List<PoolDrop> bestFirst;
	private final List<PoolDrop> commonFillers;
	private final List<PoolDrop> colourfulFillers;

	LootPool(List<PoolDrop> bestFirst) {
		this.bestFirst = List.copyOf(bestFirst);
		commonFillers = fillers(true);
		colourfulFillers = fillers(false);
	}

	private List<PoolDrop> fillers(boolean common) {
		return bestFirst.stream()
				.filter(drop -> !drop.isJackpot() && common == (drop.rarity() == TileColour.COMMON))
				.toList();
	}

	public List<PoolDrop> bestFirst() {
		return bestFirst;
	}

	public PoolDrop randomFiller(RandomGenerator random) {
		return randomByWeight(random.nextDouble() < COMMON_FILLERS ? commonFillers : colourfulFillers, random);
	}

	private static PoolDrop randomByWeight(List<PoolDrop> choices, RandomGenerator random) {
		int left = random.nextInt(choices.stream().mapToInt(PoolDrop::weight).sum());
		for (PoolDrop drop : choices) {
			left -= drop.weight();
			if (left < 0) return drop;
		}
		throw new IllegalStateException("The pool has no filler drops");
	}

	boolean dropsAll(Collection<Drop> loot) {
		return bestFirst.stream().map(PoolDrop::drop).toList().containsAll(loot);
	}

	public PoolDrop best(Collection<Drop> found) {
		return bestFirst.stream().filter(drop -> found.contains(drop.drop())).findFirst().orElse(null);
	}
}
