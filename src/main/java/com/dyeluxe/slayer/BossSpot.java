package com.dyeluxe.slayer;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.TimeUnit;

record BossSpot(Vec3 tag, long goneSince) {
	private static final double BLOCKS_TO_EACH_SIDE = 2.5;
	private static final double BLOCKS_BELOW_TAG = 6;
	private static final double BLOCKS_ABOVE_TAG = 2;
	private static final long REMEMBERED_FOR = TimeUnit.MILLISECONDS.toNanos(3500);

	static AABB tagsNear(Vec3 item) {
		return new AABB(item.x - BLOCKS_TO_EACH_SIDE, item.y - BLOCKS_ABOVE_TAG, item.z - BLOCKS_TO_EACH_SIDE,
				item.x + BLOCKS_TO_EACH_SIDE, item.y + BLOCKS_BELOW_TAG, item.z + BLOCKS_TO_EACH_SIDE);
	}

	boolean dropped(Vec3 item, long now) {
		return now - goneSince < REMEMBERED_FOR && tagsNear(item).contains(tag);
	}
}
