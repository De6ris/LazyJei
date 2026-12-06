package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import mezz.jei.util.ErrorUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ErrorUtil.class, remap = false)
abstract class ErrorUtilMixin {
    @Inject(method = "assertMainThread", at = @At("HEAD"), cancellable = true)
    private static void lazyjei$allowStartupWorker(CallbackInfo callback) {
        // JEI reuses its runtime mutation methods while building the private recipe registry.
        if (DeferredJei.workerProgress() != null) {
            callback.cancel();
        }
    }
}
