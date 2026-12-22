package com.dyeluxe;

import org.joml.Quaternionf;

import com.dyeluxe.mixin.GuiGraphicsExtractorAccessor;
import com.dyeluxe.mixin.PictureInPictureRendererAccessor;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.textures.FilterMode;

import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;

public final class ModelPip {
	private ModelPip() {}

	public record State(EntityRenderState entity, float tilt, float block, float dx, float dy, int alpha,
			int x0, int y0, int x1, int y1, ScreenRectangle scissorArea, ScreenRectangle bounds) implements PictureInPictureRenderState {
		@Override
		public float scale() {
			return block;
		}
	}

	static void init() {
		PictureInPictureRendererRegistry.register(ctx -> new Renderer());
	}

	private static ItemStack leather(Item item, int rgb) {
		ItemStack s = new ItemStack(item);
		s.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb & 0xFFFFFF));
		return s;
	}

	private static AvatarRenderState dressed(LocalPlayer player, int rgb, float partial) {
		EntityRenderState got = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer((net.minecraft.world.entity.Entity) player).createRenderState(player, partial);
		if (!(got instanceof AvatarRenderState s)) return null;
		s.shadowPieces.clear();
		s.outlineColor = 0;
		s.lightCoords = 0xF000F0;
		s.nameTag = null;
		s.scoreText = null;
		s.leashStates = null;
		s.displayFireAnimation = false;
		s.isInvisible = false;
		s.isInvisibleToPlayer = false;
		s.isSpectator = false;
		s.isDiscrete = false;
		s.isCrouching = false;
		s.isFallFlying = false;
		s.isVisuallySwimming = false;
		s.isPassenger = false;
		s.isUsingItem = false;
		s.isInWater = false;
		s.isAutoSpinAttack = false;
		s.isFullyFrozen = false;
		s.hasRedOverlay = false;
		s.bedOrientation = null;
		s.pose = Pose.STANDING;
		s.swimAmount = 0;
		s.deathTime = 0;
		s.walkAnimationPos = 0;
		s.walkAnimationSpeed = 0;
		s.swingAnimation = 0;
		s.scale = 1;
		s.arrowCount = 0;
		s.stingerCount = 0;
		s.showCape = false;
		s.parrotOnLeftShoulder = null;
		s.parrotOnRightShoulder = null;
		s.heldOnHead.clear();
		s.headItem.clear();
		s.wornHeadType = null;
		s.wornHeadProfile = null;
		s.rightHandItemState.clear();
		s.leftHandItemState.clear();
		s.rightHandItemStack = ItemStack.EMPTY;
		s.leftHandItemStack = ItemStack.EMPTY;
		s.rightArmPose = HumanoidModel.ArmPose.EMPTY;
		s.leftArmPose = HumanoidModel.ArmPose.EMPTY;
		s.headEquipment = leather(Items.LEATHER_HELMET, rgb);
		s.chestEquipment = leather(Items.LEATHER_CHESTPLATE, rgb);
		s.legsEquipment = leather(Items.LEATHER_LEGGINGS, rgb);
		s.feetEquipment = leather(Items.LEATHER_BOOTS, rgb);
		return s;
	}

	static void draw(GuiGraphicsExtractor g, int rgb, double feetX, double feetY, double block, double yaw, double headYaw, double headPitch, double tilt, double alpha, float partial, ScreenRectangle clip) {
		LocalPlayer player = Minecraft.getInstance().player;
		int a = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255);
		if (player == null || a == 0) return;
		AvatarRenderState s = dressed(player, rgb, partial);
		if (s == null) return;
		s.bodyRot = (float) (180 - yaw);
		s.yRot = (float) -headYaw;
		s.xRot = (float) headPitch;
		int half = (int) Math.ceil(block * 1.5), up = (int) Math.ceil(block * 2.4), down = (int) Math.ceil(block * .6);
		int cx = (int) Math.round(feetX), fy = (int) Math.round(feetY);
		int x0 = cx - half, y0 = fy - up, x1 = cx + half, y1 = fy + down;
		ScreenRectangle rect = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0);
		if (clip != null) rect = rect.intersection(clip);
		if (rect == null) return;
		float dx = (float) ((feetX - cx) / block), dy = (float) ((feetY - (y0 + y1) / 2.0) / block);
		((GuiGraphicsExtractorAccessor) g).dyeluxe$guiRenderState().addPicturesInPictureState(
				new State(s, (float) tilt, (float) block, dx, dy, a, x0, y0, x1, y1, clip, rect));
	}

	static final class Renderer extends PictureInPictureRenderer<State> {
		@Override
		public Class<State> getRenderStateClass() {
			return State.class;
		}

		@Override
		protected String getTextureLabel() {
			return "dyeluxe player preview";
		}

		@Override
		protected float getTranslateY(int height, int guiScale) {
			return height / 2f;
		}

		@Override
		protected void renderToTexture(State s, PoseStack pose, SubmitNodeCollector out) {
			Minecraft mc = Minecraft.getInstance();
			mc.gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
			Quaternionf tilt = new Quaternionf().rotateX((float) -s.tilt());
			pose.translate(s.dx(), s.dy(), 0);
			pose.rotate(new Quaternionf().rotateZ((float) Math.PI).mul(tilt));
			CameraRenderState camera = new CameraRenderState();
			camera.orientation = tilt.conjugate(new Quaternionf()).rotateY((float) Math.PI);
			mc.getEntityRenderDispatcher().submit(s.entity(), camera, 0, 0, 0, pose, out);
		}

		@Override
		protected void blitTexture(State s, GuiRenderState gui) {
			gui.addBlitToCurrentLayer(new BlitRenderState(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
					TextureSetup.singleTexture(((PictureInPictureRendererAccessor) (Object) this).dyeluxe$textureView(), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
					s.pose(), s.x0(), s.y0(), s.x1(), s.y1(), 0f, 1f, 1f, 0f, HeadPip.tint(s.alpha(), 0xFFFFFF), s.scissorArea(), null));
		}
	}
}
