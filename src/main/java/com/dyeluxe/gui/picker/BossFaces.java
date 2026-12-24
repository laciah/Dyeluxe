package com.dyeluxe.gui.picker;

import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import com.dyeluxe.render.SkullTexture;
import com.dyeluxe.slayer.SlayerBoss;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.List;

final class BossFaces {
	static final int SIZE = 12;

	private static final double PARTS_ACROSS = 16;
	private static final int MOB_TEXTURE_WIDTH = 64;
	private static final int MOB_TEXTURE_HEIGHT = 32;
	private static final int SKIN_SIZE = 64;
	private static final Square FACE = new Square(8, 8, 8, 0, 0, 16);
	private static final Square HAT = new Square(40, 8, 8, 0, 0, 16);
	private static final Square SPIDER_FACE = new Square(40, 12, 8, 0, 0, 16);
	private static final Square WOLF_LEFT_EAR = new Square(17, 15, 2, 2, 0, 4);
	private static final Square WOLF_RIGHT_EAR = new Square(17, 15, 2, 10, 0, 4);
	private static final Square WOLF_HEAD = new Square(4, 4, 6, 2, 4, 12);
	private static final Square WOLF_SNOUT = new Square(4, 14, 3, 5, 10, 6);
	private static final List<Square> WOLF_FACE = List.of(WOLF_LEFT_EAR, WOLF_RIGHT_EAR, WOLF_HEAD, WOLF_SNOUT);

	private static final Identifier SPIDER = mob("spider/spider");
	private static final Identifier SPIDER_EYES = mob("spider/spider_eyes");
	private static final Identifier WOLF = mob("wolf/wolf_snowy");
	private static final Identifier ENDERMAN = mob("enderman/enderman");
	private static final Identifier ENDERMAN_EYES = mob("enderman/enderman_eyes");
	private static final Identifier BLAZE = mob("blaze/blaze");

	private record Square(int textureX, int textureY, int textureSize, int faceX, int faceY, int size) {}

	private final Painter draw;

	BossFaces(Painter draw) {
		this.draw = draw;
	}

	private static Identifier mob(String name) {
		return Identifier.withDefaultNamespace("textures/entity/" + name + ".png");
	}

	void draw(SlayerBoss boss, int left, int top) {
		switch (boss) {
			case REVENANT -> drawSkin(BossSkins.REVENANT_HOOD, left, top);
			case TARANTULA -> {
				drawMob(SPIDER, SPIDER_FACE, left, top);
				drawMob(SPIDER_EYES, SPIDER_FACE, left, top);
			}
			case SVEN -> WOLF_FACE.forEach(square -> drawMob(WOLF, square, left, top));
			case VOIDGLOOM -> {
				drawMob(ENDERMAN, FACE, left, top);
				drawMob(ENDERMAN_EYES, FACE, left, top);
			}
			case INFERNO -> drawMob(BLAZE, FACE, left, top);
			case RIFTSTALKER -> drawSkin(BossSkins.VAMPIRE, left, top);
		}
	}

	private void drawSkin(ResolvableProfile profile, int left, int top) {
		PlayerSkin loaded = SkullTexture.whenLoaded(profile);
		if (loaded == null) return;
		Identifier skin = loaded.body().texturePath();
		drawSquare(skin, SKIN_SIZE, SKIN_SIZE, FACE, left, top);
		drawSquare(skin, SKIN_SIZE, SKIN_SIZE, HAT, left, top);
	}

	private void drawMob(Identifier texture, Square square, int left, int top) {
		drawSquare(texture, MOB_TEXTURE_WIDTH, MOB_TEXTURE_HEIGHT, square, left, top);
	}

	private void drawSquare(Identifier texture, int textureWidth, int textureHeight, Square square, int left, int top) {
		double part = SIZE / PARTS_ACROSS;
		int size = draw.pixels(square.size() * part);
		int squareLeft = left + draw.pixels(square.faceX() * part);
		int squareTop = top + draw.pixels(square.faceY() * part);
		draw.graphics().blit(RenderPipelines.GUI_TEXTURED, texture, squareLeft, squareTop, square.textureX(), square.textureY(), size, size,
				square.textureSize(), square.textureSize(), textureWidth, textureHeight, draw.faded(Palette.WHITE));
	}
}
