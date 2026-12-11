package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.github.debris.lazyjei.integration.jei.LoadingProgress;
import com.github.debris.lazyjei.integration.jei.LoadingProgress.Stage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"mezz.jei.startup.JeiStarter$LoggedTimer", "mezz.jei.util.LoggedTimer"}, remap = false)
abstract class LoggedTimerMixin {
    @Inject(method = "start", at = @At("HEAD"))
    private void lazyjei$reportStage(String message, CallbackInfo callback) {
        LoadingProgress progress = DeferredJei.workerProgress();
        if (progress == null) {
            return;
        }
        switch (message) {
            case "Building recipe registry":
                progress.setStage(Stage.RECIPES);
                break;
            case "Building ingredient list":
                progress.setStage(Stage.INGREDIENTS);
                break;
            case "Building ingredient filter":
                progress.setStage(Stage.SEARCH);
                break;
            case "Building bookmarks":
                progress.setStage(Stage.FINISHING);
                break;
            default:
                break;
        }
    }
}
