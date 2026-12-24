package com.dyeluxe.mixin;

import com.dyeluxe.pirate.CameraJolt;
import com.dyeluxe.pirate.PiratePopup;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
	private void dyeluxe$jolt(float partialTicks, CallbackInfo callback) {
		CameraJolt.Turn turn = PiratePopup.jolt(getFov());
		if (turn != null) setRotation(yRot() + turn.yaw(), xRot() + turn.pitch());
	}
}
