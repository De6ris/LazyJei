package com.github.debris.lazyjei.api;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public final class JeiScreens {
    private static final Set<Class<? extends GuiScreen>> CUSTOM_SCREENS = new CopyOnWriteArraySet<>();

    private JeiScreens() {
    }

    /**
     * Registers a non-container screen that supplies an overlay through JEI's IGuiScreenHandler.
     * Call during normal mod initialization, before JEI invokes its plugins.
     */
    public static void register(Class<? extends GuiScreen> screenType) {
        CUSTOM_SCREENS.add(Objects.requireNonNull(screenType, "screenType"));
    }

    public static boolean supports(GuiScreen screen) {
        if (screen instanceof GuiContainer) {
            return true;
        }
        for (Class<? extends GuiScreen> screenType : CUSTOM_SCREENS) {
            if (screenType.isInstance(screen)) {
                return true;
            }
        }
        return false;
    }
}
