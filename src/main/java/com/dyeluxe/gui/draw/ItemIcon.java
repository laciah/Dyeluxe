package com.dyeluxe.gui.draw;

import com.dyeluxe.render.BigItem3D;
import com.dyeluxe.render.HeadAngle;
import com.dyeluxe.render.SkullTexture;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.function.Supplier;

public final class ItemIcon {
	private static final int TEXTURE_PIXELS = 16;
	private static final float DRAWING_ROOM = 1.5f;

	private final Supplier<TrackingItemStackRenderState> look;
	private final ResolvableProfile face;

	public ItemIcon(ItemStack stack) {
		this(() -> BigItem3D.look(stack), stack.get(DataComponents.PROFILE));
	}

	private ItemIcon(Supplier<TrackingItemStackRenderState> look, ResolvableProfile face) {
		this.look = look;
		this.face = face;
	}

	public static ItemIcon withoutWorld(Identifier model) {
		return new ItemIcon(() -> BigItem3D.lookWithoutWorld(model), null);
	}

	public void draw(Painter draw, int left, int top, int slotSize, int tint) {
		boolean stillLoading = face != null && SkullTexture.whenLoaded(face) == null;
		if (stillLoading) return;
		int size = sharpSize(slotSize);
		float middle = slotSize / 2f;
		var pose = draw.graphics().pose();
		pose.pushMatrix();
		pose.translate(left + middle, top + middle);
		BigItem3D.draw(draw.graphics(), look.get(), size, slotSize * DRAWING_ROOM,
				HeadAngle.NOT_TURNED, draw.fade(), tint, draw.clipped());
		pose.popMatrix();
	}

	private static int sharpSize(int slotSize) {
		boolean smallerThanTexture = slotSize < TEXTURE_PIXELS;
		return smallerThanTexture ? slotSize : slotSize - slotSize % TEXTURE_PIXELS;
	}
}
