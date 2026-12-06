package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.github.debris.lazyjei.integration.jei.LoadingProgress;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.ingredients.IngredientFilter;
import mezz.jei.ingredients.IngredientListElementFactory;
import mezz.jei.recipes.RecipeRegistry;
import mezz.jei.startup.JeiStarter;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = {JeiStarter.class, RecipeRegistry.class, IngredientListElementFactory.class, IngredientFilter.class}, remap = false)
abstract class StartupProgressMixin {
    private static final String MANAGER = "Lnet/minecraftforge/fml/common/ProgressManager;";
    private static final String BAR = "Lnet/minecraftforge/fml/common/ProgressManager$ProgressBar;";

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = MANAGER + "push(Ljava/lang/String;I)" + BAR))
    private static ProgressBar lazyjei$push(String title, int steps, Operation<ProgressBar> original) {
        LoadingProgress progress = DeferredJei.workerProgress();
        if (progress == null) {
            return original.call(title, steps);
        }
        progress.push(steps);
        // JEI passes this handle only to the wrapped step and pop calls.
        return null;
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = BAR + "step(Ljava/lang/String;)V"))
    private static void lazyjei$step(ProgressBar bar, String message, Operation<Void> original) {
        LoadingProgress progress = DeferredJei.workerProgress();
        if (progress != null && bar == null) {
            progress.step();
        } else {
            original.call(bar, message);
        }
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = MANAGER + "pop(" + BAR + ")V"))
    private static void lazyjei$pop(ProgressBar bar, Operation<Void> original) {
        LoadingProgress progress = DeferredJei.workerProgress();
        if (progress != null && bar == null) {
            progress.pop();
        } else {
            original.call(bar);
        }
    }
}
