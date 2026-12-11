package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.github.debris.lazyjei.integration.jei.LoadingProgress;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// JEI 4.24.0.1043 moved the progress calls out of the original four classes.
@Pseudo
@Mixin(targets = {
        "mezz.jei.startup.JeiStarter",
        "mezz.jei.recipes.RecipeRegistry",
        "mezz.jei.ingredients.IngredientListElementFactory",
        "mezz.jei.ingredients.IngredientFilter",
        "mezz.jei.startup.StartupProgress"
}, remap = false)
abstract class StartupProgressMixin {
    private static final String MANAGER = "Lnet/minecraftforge/fml/common/ProgressManager;";
    private static final String BAR = "Lnet/minecraftforge/fml/common/ProgressManager$ProgressBar;";

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE", target = MANAGER + "push(Ljava/lang/String;I)" + BAR))
    private static ProgressBar lazyjei$push(String title, int steps, Operation<ProgressBar> original) {
        LoadingProgress progress = DeferredJei.workerProgress();
        if (progress == null) {
            return original.call(title, steps);
        }
        progress.push(steps);
        // JEI passes this handle only to the wrapped step and pop calls.
        return null;
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE", target = BAR + "step(Ljava/lang/String;)V"))
    private static void lazyjei$step(ProgressBar bar, String message, Operation<Void> original) {
        LoadingProgress progress = DeferredJei.workerProgress();
        if (progress != null && bar == null) {
            progress.step();
        } else {
            original.call(bar, message);
        }
    }

    @WrapOperation(method = "*", require = 0, at = @At(value = "INVOKE", target = MANAGER + "pop(" + BAR + ")V"))
    private static void lazyjei$pop(ProgressBar bar, Operation<Void> original) {
        LoadingProgress progress = DeferredJei.workerProgress();
        if (progress != null && bar == null) {
            progress.pop();
        } else {
            original.call(bar);
        }
    }
}
