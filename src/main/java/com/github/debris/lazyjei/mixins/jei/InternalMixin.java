package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import mezz.jei.Internal;
import mezz.jei.ingredients.IngredientFilter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Internal.class, remap = false)
abstract class InternalMixin {
    @Unique
    private static final ThreadLocal<IngredientFilter> lazyjei$startupFilter = new ThreadLocal<>();

    @Inject(method = "setIngredientFilter", at = @At("HEAD"), cancellable = true)
    private static void lazyjei$stageIngredientFilter(IngredientFilter filter, CallbackInfo callback) {
        if (DeferredJei.workerProgress() != null) {
            lazyjei$startupFilter.set(filter);
            DeferredJei.onPublish(() -> Internal.setIngredientFilter(filter));
            callback.cancel();
        }
    }

    @Inject(method = "getIngredientFilter", at = @At("HEAD"), cancellable = true)
    private static void lazyjei$readStartupFilter(CallbackInfoReturnable<IngredientFilter> callback) {
        if (DeferredJei.workerProgress() != null) {
            IngredientFilter filter = lazyjei$startupFilter.get();
            if (filter != null) {
                callback.setReturnValue(filter);
            }
        }
    }
}
