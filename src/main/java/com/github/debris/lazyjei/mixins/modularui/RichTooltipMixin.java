package com.github.debris.lazyjei.mixins.modularui;

import com.cleanroommc.modularui.integration.jei.ModularUIJeiPlugin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.cleanroommc.modularui.screen.RichTooltip", remap = false)
abstract class RichTooltipMixin {
    @ModifyExpressionValue(method = "findIngredientArea(Lcom/cleanroommc/modularui/widget/sizer/Area;II)V",
            require = 0, at = @At(value = "INVOKE", target = "Lcom/cleanroommc/modularui/ModularUI$Mods;isLoaded()Z"))
    private static boolean lazyjei$canFindJeiIngredient(boolean loaded) {
        return loaded && ModularUIJeiPlugin.getRuntime() != null;
    }
}
