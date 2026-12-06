package com.github.debris.lazyjei.forge;

import com.github.debris.lazyjei.Platform;
import com.github.debris.lazyjei.integration.jei.DeferredJei;
import com.github.debris.lazyjei.integration.jei.LoadingProgress;
import com.github.debris.lazyjei.integration.jei.LoadingProgress.Stage;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;

import java.util.Locale;

final class LoadingOverlay {
    private static final int MARGIN = 6;
    private static final int MAX_WIDTH = 150;
    private static final int HOTBAR_WIDTH = 182;
    private static final int HUD_CLEARANCE = 52;
    private static final int TRACK_COLOR = 0xD0222222;
    private static final int PROGRESS_COLOR = 0xFF70C78C;
    private static final int FAILED_COLOR = 0xFFDC6D6D;

    private LoadingOverlay() {
    }

    static void draw(int screenWidth, int screenHeight, boolean showFailure) {
        LoadingProgress progress = DeferredJei.progress();
        if (progress != null) {
            Stage stage = progress.getStage();
            String key = "lazyjei.loading." + stage.name().toLowerCase(Locale.ROOT);
            drawBar(screenWidth, screenHeight, I18n.format(key), progress.getFraction(stage), PROGRESS_COLOR);
        } else if (showFailure) {
            drawBar(screenWidth, screenHeight, I18n.format("lazyjei.loading.failed"), 1, FAILED_COLOR);
        }
    }

    private static void drawBar(int screenWidth, int screenHeight, String label, float progress, int color) {
        int availableWidth = (screenWidth - HOTBAR_WIDTH) / 2 - 2 * MARGIN;
        int bottom = screenHeight - MARGIN;
        if (availableWidth < 48) {
            availableWidth = screenWidth - 2 * MARGIN;
            bottom -= HUD_CLEARANCE;
        }
        int width = Math.min(MAX_WIDTH, availableWidth);
        if (width <= 0) {
            return;
        }
        FontRenderer font = Platform.client().fontRenderer;
        int top = bottom - 4;
        Gui.drawRect(MARGIN, top, MARGIN + width, bottom, TRACK_COLOR);
        Gui.drawRect(MARGIN, top, MARGIN + Math.round(width * progress), bottom, color);
        font.drawStringWithShadow(font.trimStringToWidth(label, width), MARGIN, top - font.FONT_HEIGHT - 2, 0xFFFFFF);
    }
}
