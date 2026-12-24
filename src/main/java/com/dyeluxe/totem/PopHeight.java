package com.dyeluxe.totem;

import com.dyeluxe.effect.SolidPixel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class PopHeight {
	private static final float FLAT_ITEM_DEPTH = 0.1f;
	private static final float CHECK_EVERY = 0.02f;
	private static final float IN_FRONT_OF_CAMERA = -0.05f;
	private static final float TOTEM_SCALE = 0.8f;
	private static final double TOTEM_SPIN_DEGREES = 900;
	private static final double TOTEM_TILT_DEGREES = 6;
	private static final double TOTEM_TILT_SPEED = 8;

	private PopHeight() {}

	static float of(Minecraft client, List<SmallItem> items, float offsetY) {
		float highest = 0;
		for (SmallItem item : items) {
			ItemStackRenderState look = ItemLook.of(client, item.stack());
			float height = highest(outline(look), offsetY) * ItemLook.size(look, item.stack());
			highest = Math.max(highest, height);
		}
		return highest;
	}

	private static Set<Vector3f> outline(ItemStackRenderState look) {
		Set<Vector3f> points = new HashSet<>();
		AABB box = look.getModelBoundingBox();
		boolean flat = box.getZsize() <= FLAT_ITEM_DEPTH;
		Material.Baked material = flat ? look.pickParticleMaterial(RandomSource.create()) : null;
		if (material != null) {
			SpriteContents picture = material.sprite().contents();
			int[] frames = picture.getUniqueFrames().toIntArray();
			points.addAll(tops(box, picture.width(), picture.height(), (pixelX, pixelY) -> solidInAnyFrame(picture, frames, pixelX, pixelY)));
		}
		if (points.isEmpty()) look.visitExtents(point -> points.add(new Vector3f(point)));
		return points;
	}

	private static boolean solidInAnyFrame(SpriteContents picture, int[] frames, int pixelX, int pixelY) {
		for (int frame : frames) {
			if (!picture.isTransparent(frame, pixelX, pixelY)) return true;
		}
		return false;
	}

	static Set<Vector3f> tops(AABB box, int pictureWidth, int pictureHeight, SolidPixel solid) {
		Set<Vector3f> points = new HashSet<>();
		for (int pixelX = 0; pixelX < pictureWidth; pixelX++) {
			int pixelY = 0;
			while (pixelY < pictureHeight && !solid.test(pixelX, pixelY)) pixelY++;
			boolean emptyColumn = pixelY == pictureHeight;
			if (emptyColumn) continue;
			float top = (float) (box.maxY - box.getYsize() * pixelY / pictureHeight);
			addBothWays(points, box, pixelX / (double) pictureWidth, top);
			addBothWays(points, box, (pixelX + 1) / (double) pictureWidth, top);
		}
		return points;
	}

	private static void addBothWays(Set<Vector3f> points, AABB box, double across, float top) {
		double distance = box.getXsize() * across;
		points.add(new Vector3f((float) (box.minX + distance), top, 0));
		points.add(new Vector3f((float) (box.maxX - distance), top, 0));
	}

	static float highest(Iterable<Vector3f> points, float offsetY) {
		float highest = 0;
		Vector3f moved = new Vector3f();
		for (float progress = TotemPop.NAME_IN; progress <= TotemPop.NAME_OUT; progress += CHECK_EVERY) {
			Matrix4f totem = totemAt(progress, offsetY);
			for (Vector3f point : points) {
				totem.transformPosition(point, moved);
				if (moved.z >= IN_FRONT_OF_CAMERA) continue;
				float heightOnScreen = moved.y / (-2 * moved.z * TotemCurve.HALF_VIEW);
				highest = Math.max(highest, heightOnScreen);
			}
		}
		return highest;
	}

	private static Matrix4f totemAt(float progress, float offsetY) {
		float angle = TotemCurve.angle(progress);
		float spin = (float) Math.toRadians(TOTEM_SPIN_DEGREES * Math.abs(Math.sin(angle)));
		float tilt = (float) Math.toRadians(TOTEM_TILT_DEGREES * Math.cos(progress * TOTEM_TILT_SPEED));
		return new Matrix4f()
				.translate(0, offsetY * TotemCurve.SWAY * TotemCurve.drift(angle), -TotemCurve.depth(angle))
				.scale(TOTEM_SCALE)
				.rotateY(spin)
				.rotateX(tilt)
				.rotateZ(tilt);
	}
}
