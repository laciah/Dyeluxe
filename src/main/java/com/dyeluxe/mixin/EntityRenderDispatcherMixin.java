package com.dyeluxe.mixin;

import com.dyeluxe.slayer.HiddenItems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherMixin {
	@ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
	private boolean dyeluxe$hideSlayerItems(boolean shown, @Local(argsOnly = true) Entity entity) {
		return shown && !HiddenItems.hides(entity);
	}
}
