package com.dyeluxe.totem;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.joml.Matrix4f;

public final class PopItems {
	static final float PAIR_SIZE = 0.75f;
	static final float PAIR_APART = 0.32f * (PAIR_SIZE + 0.08f);

	private static final Matrix4f SIDEWAYS = new Matrix4f();

	private PopItems() {}

	public static void draw(PlayerRenderState state, PoseStack pose, float partial,
			SubmitNodeCollector collector, Operation<Void> vanilla) {
		PlayerRenderState.ItemActivationRenderState activation = state.itemActivation;
		PopMode mode = activation == null ? PopMode.NONE : TotemPop.mode();
		switch (mode) {
			case NONE -> vanilla.call(state, pose, partial, collector);
			case SMALL -> drawRow(state, pose, partial, collector, vanilla);
			case DOUBLED -> drawPair(state, pose, partial, collector, vanilla);
			case DELETED -> {
				if (TotemCurve.pastPeak(activation.ticks, partial)) TotemPop.shatter(activation.offX, activation.offY);
				else drawPair(state, pose, partial, collector, vanilla);
			}
		}
	}

	private static void drawPair(PlayerRenderState state, PoseStack pose, float partial,
			SubmitNodeCollector collector, Operation<Void> vanilla) {
		float sideways = PAIR_APART / TotemCurve.depthAt(state.itemActivation.ticks, partial);
		drawMoved(state, pose, partial, collector, vanilla, sideways, PAIR_SIZE);
		drawMoved(state, pose, partial, collector, vanilla, -sideways, PAIR_SIZE);
	}

	private static void drawRow(PlayerRenderState state, PoseStack pose, float partial,
			SubmitNodeCollector collector, Operation<Void> vanilla) {
		Minecraft client = Minecraft.getInstance();
		PlayerRenderState.ItemActivationRenderState activation = state.itemActivation;
		ItemRow row = TotemPop.row();
		boolean broken = row.anyDeleted() && TotemCurve.pastPeak(activation.ticks, partial);
		if (broken) TotemPop.breakItems(activation.offX, activation.offY);
		float shrink = row.shrink(TotemView.aspect(client));
		float depth = TotemCurve.depthAt(activation.ticks, partial);
		try {
			for (ItemRow.Spot spot : row.spots()) {
				if (broken && spot.deleted()) continue;
				state.itemActivation = new PlayerRenderState.ItemActivationRenderState(
						spot.stack(), activation.ticks, activation.offX, activation.offY);
				ItemStackRenderState look = state.itemActivation.itemState;
				ItemLook.load(client, look, spot.stack());
				float sideways = -ItemRow.shift(spot.middle(), shrink) / depth;
				drawMoved(state, pose, partial, collector, vanilla, sideways, shrink * ItemLook.size(look, spot.stack()));
			}
		} finally {
			state.itemActivation = activation;
		}
	}

	private static void drawMoved(PlayerRenderState state, PoseStack pose, float partial,
			SubmitNodeCollector collector, Operation<Void> vanilla, float sideways, float size) {
		pose.pushPose();
		pose.last().pose().mul(SIDEWAYS.identity().m20(sideways));
		pose.scale(size, size, 1);
		vanilla.call(state, pose, partial, collector);
		pose.popPose();
	}
}
