package com.github.debris.lazyjei.integration.jei;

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

    private final Deque<Bar> bars = new ArrayDeque<>();
    private volatile Bar currentBar;
    private volatile Stage stage = Stage.REGISTERING;
    private float displayedFraction;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Stage getStage() {
        return stage;
    }

    public float getFraction(Stage stage) {
        Bar bar = currentBar;
        float withinStage = bar == null ? 0 : bar.getFraction();
        displayedFraction = Math.max(displayedFraction, (stage.ordinal() + withinStage) / STAGE_COUNT);
        return displayedFraction;
    }

    public void push(int steps) {
        Bar bar = new Bar(steps);
        bars.push(bar);
        currentBar = bar;
    }

    public void step() {
        Bar bar = bars.element();
        bar.completedSteps++;
    }

    public void pop() {
        bars.pop();
        currentBar = bars.peek();
    }

    private static final class Bar {
        private final int steps;
        private volatile int completedSteps;

        private Bar(int steps) {
            this.steps = steps;
        }

        private float getFraction() {
            return steps == 0 ? 0 : (float) Math.min(completedSteps, steps) / steps;
        }
    }
}
