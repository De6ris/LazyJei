package com.github.debris.lazyjei.integration.jei;

import net.minecraftforge.fml.common.ProgressManager.ProgressBar;

import java.util.ArrayDeque;
import java.util.Deque;

public final class LoadingProgress {
    public enum Stage {
        REGISTERING,
        RECIPES,
        INGREDIENTS,
        SEARCH,
        FINISHING
    }

    private static final int STAGE_COUNT = Stage.values().length;

    private final Deque<ProgressBar> bars = new ArrayDeque<>();
    private volatile ProgressBar currentBar;
    private volatile Stage stage = Stage.REGISTERING;
    private float displayedFraction;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Stage getStage() {
        return stage;
    }

    public float getFraction(Stage stage) {
        ProgressBar bar = currentBar;
        float withinStage = bar == null || bar.getSteps() == 0 ? 0 : (float) bar.getStep() / bar.getSteps();
        displayedFraction = Math.max(displayedFraction, (stage.ordinal() + withinStage) / STAGE_COUNT);
        return displayedFraction;
    }

    public boolean push(ProgressBar bar) {
        bars.push(bar);
        currentBar = bar;
        return true;
    }

    public boolean pop(ProgressBar bar) {
        boolean removed = bars.removeFirstOccurrence(bar);
        currentBar = bars.peek();
        return removed;
    }
}
