package com.dyeluxe.gui.tab;

import com.dyeluxe.gui.draw.HeadIcon;
import com.dyeluxe.gui.draw.Painter;
import com.dyeluxe.gui.draw.Palette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.EnumMap;
import java.util.Map;

final class TabIcons {
	static final int SIZE = 16;

	private static final int SKIN_SIZE = 64;
	private static final int SKIN_FACE = 8;
	private static final float FACE_X = 8;
	private static final float HAT_X = 40;
	private static final float FACE_Y = 8;
	private static final double FACE_SHARE_OF_ICON = 0.8;
	private static final String MADDOX_BATPHONE = "9336d7cc95cbf6689f5e8c954294ec8d1efc494a4031325bb427bc81d56a484d";
	private static final String MORT = "9b56895b9659896ad647f58599238af532d46db9c1b0389b8bbeb70999dab33d";

	private final Painter draw;
	private final Map<Tab, IconOffset> offsets = new EnumMap<>(Tab.class);
	private final Map<Tab, HeadIcon> heads;

	TabIcons(Painter draw) {
		this.draw = draw;
		heads = Map.of(
				Tab.SLAYERS, new HeadIcon(draw, "Maddox Batphone", MADDOX_BATPHONE),
				Tab.DUNGEONS, new HeadIcon(draw, "Mort", MORT));
	}

	void draw(Tab tab, int iconLeft, int iconTop, boolean lit) {
		int size = draw.pixels(SIZE);
		int tint = lit ? Palette.WHITE : Palette.ICON_DIM;
		HeadIcon head = heads.get(tab);
		if (head != null) {
			head.draw(iconLeft, iconTop, size, tint);
			return;
		}
		int colour = draw.faded(tint);
		LocalPlayer player = Minecraft.getInstance().player;
		if (tab == Tab.SETTINGS && player != null) {
			drawFace(player.getSkin().body().texturePath(), iconLeft, iconTop, size, colour);
			return;
		}
		IconOffset offset = offsets.computeIfAbsent(tab, unused -> IconOffset.of(tab.icon));
		int left = iconLeft + draw.pixels(offset.moveX());
		int top = iconTop + draw.pixels(offset.moveY());
		draw.graphics().blit(RenderPipelines.GUI_TEXTURED, tab.icon, left, top, 0f, 0f, size, size, SIZE, SIZE, SIZE, SIZE, colour);
	}

	private void drawFace(Identifier skin, int iconLeft, int iconTop, int iconSize, int colour) {
		int skinPixel = (int) (iconSize * FACE_SHARE_OF_ICON) / SKIN_FACE;
		int size = skinPixel * SKIN_FACE;
		int gap = (iconSize - size) / 2;
		int left = iconLeft + gap;
		int top = iconTop + gap - draw.onePixel() / 2;
		drawFaceLayer(skin, FACE_X, left, top, size, colour);
		drawFaceLayer(skin, HAT_X, left, top, size, colour);
	}

	private void drawFaceLayer(Identifier skin, float skinX, int left, int top, int size, int colour) {
		draw.graphics().blit(RenderPipelines.GUI_TEXTURED, skin, left, top, skinX, FACE_Y,
				size, size, SKIN_FACE, SKIN_FACE, SKIN_SIZE, SKIN_SIZE, colour);
	}
}
