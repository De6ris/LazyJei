package com.github.debris.lazyjei.mixins.jei;

import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.plugins.vanilla.VanillaPlugin;
import net.minecraftforge.fml.common.eventhandler.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = VanillaPlugin.class, remap = false)
abstract class VanillaPluginMixin {
    @WrapOperation(method = "registerIngredients", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/fml/common/eventhandler/EventBus;register(Ljava/lang/Object;)V"))
    private void lazyjei$publishEnchantedBookCache(EventBus bus, Object cache, Operation<Void> original) {
        DeferredJei.onPublish(() -> original.call(bus, cache));
    }
}
