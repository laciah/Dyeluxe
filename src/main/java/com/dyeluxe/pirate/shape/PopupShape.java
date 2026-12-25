package com.dyeluxe.pirate.shape;

import com.dyeluxe.Dyeluxe;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.Locale;

public enum PopupShape {
	GLOW(ShapeArea.around(1)),
	BAND(ShapeArea.around(1)),
	RAY(new ShapeArea(0, -72, PopupShape.RAY_LENGTH, 72)),
	SHADOW(ShapeArea.around(150)),
	CARD(ShapeArea.around(114)),
	RING(ShapeArea.around(852)),
	FLASH(new ShapeArea(-PopupShape.HALF_FLASH, -28, PopupShape.HALF_FLASH, 8)),
	WING(new ShapeArea(-92, -139, 99, 123)),
	WING_BLOCK(new ShapeArea(-2, -48, 134, 49)),
	WING_STREAK(new ShapeArea(13, -31, 402, 12)),
	CONFETTI(ShapeArea.around(16)),
	SPARKLE(ShapeArea.around(9));

	public static final double RAY_LENGTH = 550;
	public static final double RAY_HALF_ANGLE = .13;
	public static final double HALF_FLASH = 464;
	public static final double STREAK_START = 21.8;

	private final ShapeArea area;
	private final RenderPipeline pipeline;

	PopupShape(ShapeArea area) {
		this.area = area;
		String shader = "popup_" + name().toLowerCase(Locale.ROOT);
		pipeline = RenderPipelines.registerOptional(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
				.withLocation(Dyeluxe.id("pipeline/" + shader))
				.withVertexShader(Dyeluxe.id("core/popup"))
				.withFragmentShader(Dyeluxe.id("core/" + shader))
				.withVertexBinding(0, Corners.FORMAT)
				.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
				.build());
	}

	private static final class Corners {
		private static final VertexFormat FORMAT = VertexFormat.builder(0)
				.addAttribute("Position", GpuFormat.RGB32_FLOAT)
				.addAttribute("UV0", GpuFormat.RG32_FLOAT)
				.addAttribute("Color", GpuFormat.RGBA8_UNORM)
				.addAttribute("UV3", GpuFormat.RG32_FLOAT)
				.addAttribute("LineWidth", GpuFormat.R32_FLOAT)
				.build();
	}

	public static void init() {}

	ShapeArea area() {
		return area;
	}

	RenderPipeline pipeline() {
		return pipeline;
	}

	boolean works() {
		return RenderSystem.getCompiledPipelineNullable(pipeline) != null;
	}
}
