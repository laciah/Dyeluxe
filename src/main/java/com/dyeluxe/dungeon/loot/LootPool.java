package com.dyeluxe.dungeon.loot;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.random.RandomGenerator;

public final class LootPool {
	private static final double PLAIN_FILLERS = .4;
	private static final int FEWEST_PLAIN_FILLERS = 4;

	private final List<PoolDrop> bestFirst;
	private final List<PoolDrop> plainFillers;
	private final List<PoolDrop> colourfulFillers;

	LootPool(List<PoolDrop> bestFirst) {
		this.bestFirst = List.copyOf(bestFirst);
		List<PoolDrop> fillers = bestFirst.stream().filter(drop -> !drop.isJackpot()).toList();
		Set<TileColour> plain = plainColours(fillers);
		plainFillers = fillers.stream().filter(drop -> plain.contains(drop.tileColour())).toList();
		colourfulFillers = fillers.stream().filter(drop -> !plain.contains(drop.tileColour())).toList();
	}

	private static Set<TileColour> plainColours(List<PoolDrop> fillers) {
		long common = fillers.stream().filter(drop -> drop.tileColour() == TileColour.COMMON).count();
		return common < FEWEST_PLAIN_FILLERS ? Set.of(TileColour.COMMON, TileColour.UNCOMMON) : Set.of(TileColour.COMMON);
	}

	public List<PoolDrop> bestFirst() {
		return bestFirst;
	}

	public PoolDrop randomFiller(RandomGenerator random) {
		return randomByWeight(random.nextDouble() < PLAIN_FILLERS ? plainFillers : colourfulFillers, random);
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
