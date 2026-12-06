package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import mezz.jei.plugins.vanilla.VanillaPlugin;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VanillaPlugin.class, remap = false)
abstract class VanillaPluginMixin {
    @Redirect(method = "registerIngredients", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/fml/common/eventhandler/EventBus;register(Ljava/lang/Object;)V"))
    private void lazyjei$publishEnchantedBookCache(EventBus bus, Object cache) {
        DeferredJei.onPublish(() -> bus.register(cache));
    }
}
