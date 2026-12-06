package com.github.debris.lazyjei.forge;

import com.github.debris.lazyjei.Platform;
import com.github.debris.lazyjei.api.JeiScreens;
import com.github.debris.lazyjei.integration.jei.DeferredJei;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class ClientEvents {
    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        tryStart(event.getGui());
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            tryStart(Platform.currentScreen());
        }
    }

    private static void tryStart(GuiScreen screen) {
        if (DeferredJei.isPending() && Platform.isInWorld() && JeiScreens.supports(screen)) {
            DeferredJei.startIfPending();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void drawOnScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        GuiScreen screen = event.getGui();
        LoadingOverlay.draw(screen.width, screen.height, DeferredJei.hasFailed() && JeiScreens.supports(screen));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void drawOnHud(RenderGameOverlayEvent.Post event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL && Platform.currentScreen() == null) {
            LoadingOverlay.draw(event.getResolution().getScaledWidth(), event.getResolution().getScaledHeight(), false);
        }
    }
}
