package com.github.debris.lazyjei.mixins.forge;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.github.debris.lazyjei.integration.jei.LoadingProgress;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = ProgressManager.class, remap = false)
abstract class ProgressManagerMixin {
    private static final String PUSH = "push(Ljava/lang/String;IZ)Lnet/minecraftforge/fml/common/ProgressManager$ProgressBar;";

    @Redirect(method = PUSH, at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private static boolean lazyjei$pushWorkerBar(List<ProgressBar> forgeBars, Object bar) {
        LoadingProgress progress = DeferredJei.workerProgress();
        return progress == null ? forgeBars.add((ProgressBar) bar) : progress.push((ProgressBar) bar);
    }

    @Redirect(method = "pop", at = @At(value = "INVOKE", target = "Ljava/util/List;remove(Ljava/lang/Object;)Z"))
    private static boolean lazyjei$popWorkerBar(List<ProgressBar> forgeBars, Object bar) {
        LoadingProgress progress = DeferredJei.workerProgress();
        return progress == null ? forgeBars.remove(bar) : progress.pop((ProgressBar) bar);
    }

    @Redirect(method = {PUSH, "pop"}, require = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/fml/common/FMLCommonHandler;processWindowMessages()V"))
    private static void lazyjei$processWindowMessages(FMLCommonHandler handler) {
        if (DeferredJei.workerProgress() == null) {
            handler.processWindowMessages();
        }
    }
}
