package com.github.debris.lazyjei.mixins.forge;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.ProgressManager.ProgressBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ProgressBar.class, remap = false)
abstract class ProgressBarMixin {
    @Redirect(method = "step(Ljava/lang/String;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/fml/common/FMLCommonHandler;processWindowMessages()V"))
    private void lazyjei$processWindowMessages(FMLCommonHandler handler) {
        if (DeferredJei.workerProgress() == null) {
            handler.processWindowMessages();
        }
    }
}
