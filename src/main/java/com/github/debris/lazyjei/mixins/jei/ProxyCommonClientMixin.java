package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.api.IModPlugin;
import mezz.jei.gui.textures.Textures;
import mezz.jei.startup.JeiStarter;
import mezz.jei.startup.ProxyCommonClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = ProxyCommonClient.class, remap = false)
abstract class ProxyCommonClientMixin {
    private static final String START = "Lmezz/jei/startup/JeiStarter;start(Ljava/util/List;Lmezz/jei/gui/textures/Textures;)V";
    private static final String RELOAD = "lambda$loadComplete$0";

    @Shadow
    private Textures textures;

    @WrapOperation(method = "loadComplete", at = @At(value = "INVOKE", target = START))
    private void lazyjei$deferStart(JeiStarter starter, List<IModPlugin> plugins, Textures textures,
                                   Operation<Void> original) {
        DeferredJei.defer(() -> original.call(starter, plugins, this.textures));
    }

    @ModifyExpressionValue(method = RELOAD, at = @At(value = "INVOKE", target = "Lmezz/jei/startup/JeiStarter;hasStarted()Z"))
    private boolean lazyjei$acceptReload(boolean started) {
        return DeferredJei.acceptsResourceReload(started);
    }

    @WrapOperation(method = RELOAD, at = @At(value = "INVOKE", target = START))
    private void lazyjei$reload(JeiStarter starter, List<IModPlugin> plugins, Textures textures,
                               Operation<Void> original) {
        DeferredJei.reload(() -> original.call(starter, plugins, textures));
    }
}
