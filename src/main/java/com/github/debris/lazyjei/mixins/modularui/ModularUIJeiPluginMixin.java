package com.github.debris.lazyjei.mixins.modularui;

import com.cleanroommc.modularui.integration.jei.ModularUIJeiPlugin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.cleanroommc.modularui.integration.jei.ModularUIJeiPlugin", remap = false)
abstract class ModularUIJeiPluginMixin {
    @Inject(method = {"getGhostDrag()Lmezz/jei/gui/ghost/GhostIngredientDrag;", "getHoverdObject()Ljava/lang/Object;"},
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void lazyjei$skipUnavailableIngredient(CallbackInfoReturnable<Object> callback) {
        if (ModularUIJeiPlugin.getRuntime() == null) {
            callback.setReturnValue(null);
        }
    }
}
