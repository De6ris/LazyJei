package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.Platform;
import com.github.debris.lazyjei.integration.jei.DeferredJei;
import mezz.jei.Internal;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.config.Config;
import mezz.jei.gui.GuiEventHandler;
import mezz.jei.input.InputHandler;
import mezz.jei.runtime.JeiRuntime;
import mezz.jei.startup.JeiStarter;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collections;
import java.util.List;

@Mixin(value = JeiStarter.class, remap = false)
abstract class JeiStarterMixin {
    @Shadow
    private static void sendRuntime(List<IModPlugin> plugins, IJeiRuntime runtime) {
        throw new AssertionError();
    }

    @Redirect(method = "start", at = @At(value = "INVOKE",
            target = "Lmezz/jei/Internal;setRuntime(Lmezz/jei/runtime/JeiRuntime;)V"))
    private void lazyjei$publishRuntime(JeiRuntime runtime) {
        DeferredJei.onPublish(() -> Internal.setRuntime(runtime));
    }

    @Redirect(method = "start", at = @At(value = "INVOKE",
            target = "Lmezz/jei/startup/JeiStarter;sendRuntime(Ljava/util/List;Lmezz/jei/api/IJeiRuntime;)V"))
    private void lazyjei$notifyPlugins(List<IModPlugin> plugins, IJeiRuntime runtime) {
        DeferredJei.onPublish(() -> sendRuntime(plugins, runtime));
    }

    @Redirect(method = "start", at = @At(value = "INVOKE",
            target = "Lmezz/jei/Internal;setGuiEventHandler(Lmezz/jei/gui/GuiEventHandler;)V"))
    private void lazyjei$publishGuiHandler(GuiEventHandler handler) {
        boolean deferred = DeferredJei.workerProgress() != null;
        DeferredJei.onPublish(() -> {
            Internal.setGuiEventHandler(handler);
            GuiScreen screen = Platform.currentScreen();
            if (deferred && screen != null) {
                handler.onGuiInit(new GuiScreenEvent.InitGuiEvent.Post(screen, Collections.emptyList()));
            }
        });
    }

    @Redirect(method = "start", at = @At(value = "INVOKE",
            target = "Lmezz/jei/Internal;setInputHandler(Lmezz/jei/input/InputHandler;)V"))
    private void lazyjei$publishInputHandler(InputHandler handler) {
        DeferredJei.onPublish(() -> Internal.setInputHandler(handler));
    }

    @Redirect(method = "start", at = @At(value = "INVOKE", target = "Lmezz/jei/config/Config;checkForModNameFormatOverride()V"))
    private void lazyjei$syncModNameFormatting() {
        DeferredJei.onPublish(Config::checkForModNameFormatOverride);
    }
}
