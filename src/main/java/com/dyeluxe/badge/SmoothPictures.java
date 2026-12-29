package com.dyeluxe.badge;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public final class SmoothPictures {
	private static final boolean SMALLER_COPIES = true;

	private static final Set<GpuTextureView> SHEETS = Collections.newSetFromMap(new IdentityHashMap<>());

	private SmoothPictures() {}

	public static void remember(GpuTextureView sheet) {
		SHEETS.add(sheet);
	}

	public static void forget(GpuTextureView sheet) {
		SHEETS.remove(sheet);
	}

	public static boolean contains(GpuTextureView sheet) {
		return !SHEETS.isEmpty() && SHEETS.contains(sheet);
	}

	public static GpuSampler sampler() {
		return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR, SMALLER_COPIES);
	}
}
