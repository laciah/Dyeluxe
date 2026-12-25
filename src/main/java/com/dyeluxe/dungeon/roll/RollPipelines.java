package com.dyeluxe.dungeon.roll;

import com.dyeluxe.Dyeluxe;
import com.dyeluxe.dungeon.loot.TileColour;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.List;

public final class RollPipelines {
	static final RenderPipeline FLASH = register(shape("case_flash", "case_flash"));
	private static final RenderPipeline LENS_TILE = register(shape("case_tile_lens", "case_tile"));
	private static final RenderPipeline STRIP_TILE = register(outsideLens(shape("case_tile_strip", "case_tile")));
	private static final RenderPipeline LENS_JACKPOT = register(jackpot(shape("case_jackpot_lens", "case_tile")));
	private static final RenderPipeline STRIP_JACKPOT = register(jackpot(outsideLens(shape("case_jackpot_strip", "case_tile"))));
	private static final RenderPipeline LENS_RAINBOW = register(rainbow(shape("case_rainbow_lens", "case_tile")));
	private static final RenderPipeline STRIP_RAINBOW = register(rainbow(outsideLens(shape("case_rainbow_strip", "case_tile"))));
	private static final RenderPipeline LENS_ITEM = register(item("case_item_lens"));
	private static final RenderPipeline STRIP_ITEM = register(outsideLens(item("case_item_strip")));

	private static final List<RenderPipeline> ALL = List.of(FLASH, LENS_TILE, STRIP_TILE, LENS_JACKPOT, STRIP_JACKPOT,
				LENS_RAINBOW, STRIP_RAINBOW, LENS_ITEM, STRIP_ITEM);

	private RollPipelines() {}

	public static void init() {}

	static boolean work() {
		for (RenderPipeline pipeline : ALL) {
			if (RenderSystem.getCompiledPipelineNullable(pipeline) == null) return false;
		}
		return true;
	}

	static RenderPipeline tile(TileSize size, TileColour colour) {
		boolean lens = size == TileSize.LENS;
		return switch (colour) {
			case JACKPOT -> lens ? LENS_JACKPOT : STRIP_JACKPOT;
			case RAINBOW -> lens ? LENS_RAINBOW : STRIP_RAINBOW;
			default -> lens ? LENS_TILE : STRIP_TILE;
		};
	}

	static RenderPipeline item(TileSize size) {
		return size == TileSize.LENS ? LENS_ITEM : STRIP_ITEM;
	}

	private static RenderPipeline.Builder shape(String name, String shader) {
		return drawnWith(shader, RenderPipeline.builder(RenderPipelines.GUI_SNIPPET))
				.withLocation(Dyeluxe.id("pipeline/" + name))
				.withVertexShader("core/position_tex_color")
				.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR);
	}

	private static RenderPipeline.Builder item(String name) {
		return drawnWith("case_item", RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET))
				.withLocation(Dyeluxe.id("pipeline/" + name));
	}

	private static RenderPipeline.Builder drawnWith(String shader, RenderPipeline.Builder pipeline) {
		return pipeline.withFragmentShader(Dyeluxe.id("core/" + shader))
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA));
	}

	private static RenderPipeline.Builder outsideLens(RenderPipeline.Builder pipeline) {
		return pipeline.withShaderDefine("OUTSIDE_LENS");
	}

	private static RenderPipeline.Builder jackpot(RenderPipeline.Builder pipeline) {
		return pipeline.withShaderDefine("JACKPOT");
	}

	private static RenderPipeline.Builder rainbow(RenderPipeline.Builder pipeline) {
		return pipeline.withShaderDefine("RAINBOW");
	}

	private static RenderPipeline register(RenderPipeline.Builder pipeline) {
		return RenderPipelines.registerOptional(pipeline.build());
	}
}
