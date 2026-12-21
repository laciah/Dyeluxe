package com.dyeluxe;

import java.util.List;
import java.util.Random;

import org.joml.Matrix3x2fStack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class BlockBreak {
	private static final float SHADE = .85f;
	private static final Identifier GLASS = Identifier.withDefaultNamespace("textures/block/white_stained_glass.png");
	static final double LIFE = 2.0;

	record Bit(float x, float y, float xd, float yd, float s, int life, float size, int side, float uo, float vo, boolean glass) {}

	private BlockBreak() {}

	static void burst(List<Bit> out, float left, float top, float w, float h, float s, boolean glass, Random r) {
		for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) for (int k = 0; k < 4; k++) {
			double xa = (i + .5) / 4 - .5, ya = .5 - (j + .5) / 4, za = (k + .5) / 4 - .5;
			double xd = xa + (r.nextFloat() * 2 - 1) * .4, yd = ya + (r.nextFloat() * 2 - 1) * .4, zd = za + (r.nextFloat() * 2 - 1) * .4;
			double f = (r.nextFloat() + r.nextFloat() + 1) * .15, d = Math.sqrt(xd * xd + yd * yd + zd * zd);
			xd = xd / d * f * .4;
			yd = yd / d * f * .4 + .1;
			int life = (int) (4 / (r.nextFloat() * .9f + .1f));
			float size = .1f * (r.nextFloat() * .5f + .5f) * 2 * s;
			out.add(new Bit(left + (i + .5f) / 4 * w, top + (j + .5f) / 4 * h, (float) (xd * s), (float) (-yd * s), s, life, size,
					r.nextInt(6), r.nextFloat() * 3, r.nextFloat() * 3, glass));
		}
	}

	static void draw(GuiGraphicsExtractor g, List<Bit> bits, double ticks, int[] sides, int fallback, int glassRgb) {
		if (ticks < 0) return;
		int n = (int) ticks;
		float f = (float) (ticks - n);
		int glass = shade(glassRgb == 0 ? 0x303030 : glassRgb);
		Matrix3x2fStack pose = g.pose();
		for (Bit b : bits) {
			if (ticks >= b.life()) continue;
			float x = b.x(), y = b.y(), xd = b.xd(), yd = b.yd(), px = x, py = y;
			for (int i = 0; i <= n; i++) {
				px = x;
				py = y;
				yd += .04f * b.s();
				x += xd;
				y += yd;
				xd *= .98f;
				yd *= .98f;
			}
			float cx = px + (x - px) * f, cy = py + (y - py) * f, s = b.size();
			pose.pushMatrix();
			pose.translate(cx - s / 2, cy - s / 2);
			if (b.glass()) {
				pose.scale(s / 4, s / 4);
				g.blit(RenderPipelines.GUI_TEXTURED, GLASS, 0, 0, b.uo() * 4, b.vo() * 4, 4, 4, 4, 4, 16, 16, 0xE6000000 | glass);
			} else {
				pose.scale(s / 2, s / 2);
				int ox = (int) (b.uo() * 2), oy = (int) (b.vo() * 2);
				for (int v = 0; v < 2; v++) for (int u = 0; u < 2; u++) {
					int c = sides != null ? sides[b.side() * 64 + (oy + v) * 8 + ox + u] : 0xFF000000 | fallback;
					if ((c >>> 24) == 0) continue;
					g.fill(u, v, u + 1, v + 1, 0xFF000000 | shade(c));
				}
			}
			pose.popMatrix();
		}
	}

	private static int shade(int rgb) {
		int r = (int) ((rgb >> 16 & 255) * SHADE), gr = (int) ((rgb >> 8 & 255) * SHADE), b = (int) ((rgb & 255) * SHADE);
		return r << 16 | gr << 8 | b;
	}
}
