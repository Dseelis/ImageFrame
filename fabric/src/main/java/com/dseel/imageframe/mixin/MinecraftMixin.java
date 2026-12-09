package com.dseel.imageframe.mixin;

import com.dseel.imageframe.client.FrameControls;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void imageframe$useFrame(CallbackInfo callback) {
        if (FrameControls.handleClick(true)) {
            callback.cancel();
        }
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void imageframe$attackFrame(CallbackInfoReturnable<Boolean> callback) {
        if (FrameControls.handleClick(false)) {
            callback.setReturnValue(false);
        }
    }
}
