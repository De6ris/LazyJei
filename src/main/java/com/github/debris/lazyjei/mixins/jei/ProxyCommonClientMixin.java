package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import mezz.jei.api.IModPlugin;
import mezz.jei.gui.textures.Textures;
import mezz.jei.startup.JeiStarter;
import mezz.jei.startup.ProxyCommonClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = ProxyCommonClient.class, remap = false)
abstract class ProxyCommonClientMixin {
    private static final String START = "Lmezz/jei/startup/JeiStarter;start(Ljava/util/List;Lmezz/jei/gui/textures/Textures;)V";
    private static final String RELOAD = "lambda$loadComplete$0";

    @Shadow
    private Textures textures;

    @Redirect(method = "loadComplete", at = @At(value = "INVOKE", target = START))
    private void lazyjei$deferStart(JeiStarter starter, List<IModPlugin> plugins, Textures textures) {
        DeferredJei.defer(() -> starter.start(plugins, this.textures));
    }

    @Redirect(method = RELOAD, at = @At(value = "INVOKE", target = "Lmezz/jei/startup/JeiStarter;hasStarted()Z"))
    private boolean lazyjei$acceptReload(JeiStarter starter) {
        return DeferredJei.acceptsResourceReload(starter.hasStarted());
    }

    @Redirect(method = RELOAD, at = @At(value = "INVOKE", target = START))
    private void lazyjei$reload(JeiStarter starter, List<IModPlugin> plugins, Textures textures) {
        DeferredJei.reload(() -> starter.start(plugins, textures));
    }
}
