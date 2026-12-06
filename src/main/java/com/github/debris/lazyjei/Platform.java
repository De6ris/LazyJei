package com.github.debris.lazyjei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.service.ModDiscoverer;

public final class Platform {
    private Platform() {
    }

    public static boolean hasMod(String modId) {
        return Loader.isModLoaded(modId);
    }

    public static boolean earlyHasMod(String modId) {
        return ModDiscoverer.isModPresent(modId);
    }

    public static Minecraft client() {
        return Minecraft.getMinecraft();
    }

    public static boolean isInWorld() {
        Minecraft client = client();
        return client.world != null && client.player != null;
    }

    public static GuiScreen currentScreen() {
        return client().currentScreen;
    }

    public static void runOnClient(Runnable action) {
        client().addScheduledTask(action);
    }
}
