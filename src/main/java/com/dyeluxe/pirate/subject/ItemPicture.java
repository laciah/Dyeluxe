package com.dyeluxe.pirate.subject;

import com.dyeluxe.config.Settings;
import com.dyeluxe.effect.ItemBreak;
import com.dyeluxe.render.BigItem3D;
import com.dyeluxe.render.HeadAngle;
import com.dyeluxe.render.SkullTexture;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class ItemPicture implements PopupPicture {
	private static final double ITEM_SHARE = .815;
	private static final float FULL_SIZE = 143;
	private static final float SOUND_VOLUME = 0.8f;

	private final ItemStack stack;
	private final double headShare;
	private final boolean head;
	private final List<ItemBreak.BrokenPiece> pieces = new ArrayList<>();

	public ItemPicture(ItemStack stack, double headShare) {
		this.headShare = headShare;
		this.stack = stack;
		head = stack.has(DataComponents.PROFILE);
	}

	@Override
	public void draw(GuiGraphicsExtractor graphics, double width, HeadAngle turn, double opacity) {
		if (head) CardHead.draw(graphics, SkullTexture.of(stack), width * headShare, turn, opacity);
		else BigItem3D.draw(graphics, stack, (float) (width * ITEM_SHARE), CardHead.DRAWING_ROOM, turn, opacity);
	}

	@Override
	public SoundInstance breakSound() {
		return SimpleSoundInstance.forUI(SoundEvents.ITEM_BREAK.value(), 1, SOUND_VOLUME * Settings.animationLoudness());
	}

	@Override
	public void breakAt(float centreX, float centreY, float cardSize, Random random) {
		float size = head ? ItemBreak.sizeOfHead((float) (CardHead.SIZE * headShare)) : ItemBreak.sizeOfItem(FULL_SIZE);
		ItemBreak.burst(pieces, stack, BigItem3D.look(stack), centreX, centreY, size * cardSize, random);
	}

	@Override
	public void drawPieces(GuiGraphicsExtractor graphics, double ticks) {
		ItemBreak.draw(graphics, pieces, ticks);
	}
}
