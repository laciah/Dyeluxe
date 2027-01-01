package com.dyeluxe.gui.draw;

import com.dyeluxe.render.HeadItem;
import com.dyeluxe.render.SkullTexture;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;

public final class HeadIcon {
	private final HeadPainter heads;
	private final ResolvableProfile profile;

	public HeadIcon(Painter draw, String name, String skin) {
		heads = new HeadPainter(draw);
		profile = ResolvableProfile.createResolved(HeadItem.profile(name, skin));
	}

	public void draw(int left, int top, int slotSize, int tint) {
		PlayerSkin skin = SkullTexture.whenLoaded(profile);
		if (skin != null) heads.drawInSlot(skin.body().texturePath(), tint, left, top, slotSize);
	}
}
