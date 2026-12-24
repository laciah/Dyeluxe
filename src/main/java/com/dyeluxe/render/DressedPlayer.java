package com.dyeluxe.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;

final class DressedPlayer {
	private DressedPlayer() {}

	static AvatarRenderState of(LocalPlayer player, int rgb, float partial) {
		var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer((Entity) player);
		EntityRenderState state = renderer.createRenderState(player, partial);
		if (!(state instanceof AvatarRenderState avatar)) return null;
		stripSurroundings(avatar);
		standStill(avatar);
		emptyBody(avatar);
		dress(avatar, rgb);
		return avatar;
	}

	private static void stripSurroundings(AvatarRenderState avatar) {
		avatar.shadowPieces.clear();
		avatar.outlineColor = 0;
		avatar.lightCoords = LightCoordsUtil.FULL_BRIGHT;
		avatar.nameTag = null;
		avatar.scoreText = null;
		avatar.leashStates = null;
		avatar.displayFireAnimation = false;
		avatar.isInvisible = false;
		avatar.isInvisibleToPlayer = false;
		avatar.isSpectator = false;
		avatar.isFullyFrozen = false;
		avatar.hasRedOverlay = false;
	}

	private static void standStill(AvatarRenderState avatar) {
		avatar.isDiscrete = false;
		avatar.isCrouching = false;
		avatar.isFallFlying = false;
		avatar.isVisuallySwimming = false;
		avatar.isPassenger = false;
		avatar.isUsingItem = false;
		avatar.isInWater = false;
		avatar.isAutoSpinAttack = false;
		avatar.bedOrientation = null;
		avatar.pose = Pose.STANDING;
		avatar.swimAmount = 0;
		avatar.deathTime = 0;
		avatar.walkAnimationPos = 0;
		avatar.walkAnimationSpeed = 0;
		avatar.swingAnimation = 0;
		avatar.scale = 1;
	}

	private static void emptyBody(AvatarRenderState avatar) {
		avatar.arrowCount = 0;
		avatar.stingerCount = 0;
		avatar.showCape = false;
		avatar.parrotOnLeftShoulder = null;
		avatar.parrotOnRightShoulder = null;
		avatar.heldOnHead.clear();
		avatar.headItem.clear();
		avatar.wornHeadType = null;
		avatar.wornHeadProfile = null;
		avatar.rightHandItemState.clear();
		avatar.leftHandItemState.clear();
		avatar.rightHandItemStack = ItemStack.EMPTY;
		avatar.leftHandItemStack = ItemStack.EMPTY;
		avatar.rightArmPose = HumanoidModel.ArmPose.EMPTY;
		avatar.leftArmPose = HumanoidModel.ArmPose.EMPTY;
	}

	private static void dress(AvatarRenderState avatar, int rgb) {
		avatar.headEquipment = leather(Items.LEATHER_HELMET, rgb);
		avatar.chestEquipment = leather(Items.LEATHER_CHESTPLATE, rgb);
		avatar.legsEquipment = leather(Items.LEATHER_LEGGINGS, rgb);
		avatar.feetEquipment = leather(Items.LEATHER_BOOTS, rgb);
	}

	private static ItemStack leather(Item item, int rgb) {
		ItemStack piece = new ItemStack(item);
		piece.set(DataComponents.DYED_COLOR, new DyedItemColor(ARGB.transparent(rgb)));
		return piece;
	}
}
