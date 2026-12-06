package com.github.debris.lazyjei.mixin;

import com.github.debris.lazyjei.ModReference;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.connect.IMixinConnector;

public final class MixinConnector implements IMixinConnector {
    @Override
    public void connect() {
        if (ModReference.earlyHasMod(ModReference.JEI)) {
            Mixins.addConfiguration("mixins.lazyjei.jei.json");
        }
    }
}
