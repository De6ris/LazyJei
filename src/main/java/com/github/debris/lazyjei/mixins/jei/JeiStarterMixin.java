package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.Platform;
import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.gui.GuiEventHandler;
import mezz.jei.input.InputHandler;
import mezz.jei.runtime.JeiRuntime;
import mezz.jei.startup.JeiStarter;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collections;
import java.util.List;

@Mixin(value = JeiStarter.class, remap = false)
abstract class JeiStarterMixin {
    @WrapOperation(method = "start", at = @At(value = "INVOKE",
            target = "Lmezz/jei/Internal;setRuntime(Lmezz/jei/runtime/JeiRuntime;)V"))
    private void lazyjei$publishRuntime(JeiRuntime runtime, Operation<Void> original) {
        DeferredJei.onPublish(() -> original.call(runtime));
    }

    @WrapOperation(method = "start", require = 1, allow = 1, at = {
            @At(value = "INVOKE", target = "Lmezz/jei/startup/JeiStarter;sendRuntime(Ljava/util/List;Lmezz/jei/api/IJeiRuntime;)V"),
            @At(value = "INVOKE", target = "Lmezz/jei/load/PluginLoader;sendRuntime(Ljava/util/List;Lmezz/jei/api/IJeiRuntime;)V")
    })
    private void lazyjei$notifyPlugins(List<IModPlugin> plugins, IJeiRuntime runtime, Operation<Void> original) {
        DeferredJei.onPublish(() -> original.call(plugins, runtime));
    }

    @WrapOperation(method = "start", at = @At(value = "INVOKE",
            target = "Lmezz/jei/Internal;setGuiEventHandler(Lmezz/jei/gui/GuiEventHandler;)V"))
    private void lazyjei$publishGuiHandler(GuiEventHandler handler, Operation<Void> original) {
        boolean deferred = DeferredJei.workerProgress() != null;
        DeferredJei.onPublish(() -> {
            original.call(handler);
            GuiScreen screen = Platform.currentScreen();
            if (deferred && screen != null) {
                handler.onGuiInit(new GuiScreenEvent.InitGuiEvent.Post(screen, Collections.emptyList()));
            }
        });
    }

    @WrapOperation(method = "start", at = @At(value = "INVOKE",
            target = "Lmezz/jei/Internal;setInputHandler(Lmezz/jei/input/InputHandler;)V"))
    private void lazyjei$publishInputHandler(InputHandler handler, Operation<Void> original) {
        DeferredJei.onPublish(() -> original.call(handler));
    }

    @WrapOperation(method = "start", at = @At(value = "INVOKE", target = "Lmezz/jei/config/Config;checkForModNameFormatOverride()V"))
    private void lazyjei$syncModNameFormatting(Operation<Void> original) {
        DeferredJei.onPublish(() -> original.call());
    }
}
