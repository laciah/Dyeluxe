package com.dyeluxe.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.dyeluxe.PiratePopup;

import net.minecraft.client.Camera;

@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	public abstract float xRot();

	@Shadow
	public abstract float yRot();

	@Shadow
	public abstract float getFov();

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void dyeluxe$jolt(float partialTicks, CallbackInfo ci) {
		float[] j = PiratePopup.jolt(getFov());
		if (j != null) setRotation(yRot() + j[0], xRot() + j[1]);
	}
}
