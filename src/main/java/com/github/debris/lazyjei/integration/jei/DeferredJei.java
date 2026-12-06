package com.github.debris.lazyjei.integration.jei;

import com.github.debris.lazyjei.LazyJei;
import com.github.debris.lazyjei.Platform;

import java.util.ArrayList;
import java.util.List;

public final class DeferredJei {
    private static final ThreadLocal<StartupWork> WORKER = new ThreadLocal<>();

    // The client thread owns the lifecycle. Only progress is shared with the startup worker.
    private static Runnable pendingStart;
    private static Runnable pendingReload;
    private static StartupWork activeWork;
    private static boolean failed;

    private DeferredJei() {
    }

    public static void defer(Runnable start) {
        pendingStart = start;
        LazyJei.LOGGER.info("Deferred JEI startup until the first supported screen");
    }

    public static void startIfPending() {
        Runnable start = pendingStart;
        if (start != null) {
            pendingStart = null;
            startWorker(start);
        }
    }

    public static boolean isPending() {
        return pendingStart != null;
    }

    public static boolean acceptsResourceReload(boolean jeiStarted) {
        return !failed && (activeWork != null || jeiStarted);
    }

    public static void reload(Runnable start) {
        if (activeWork != null) {
            pendingReload = start;
        } else {
            start.run();
        }
    }

    public static LoadingProgress progress() {
        return activeWork == null ? null : activeWork.progress;
    }

    public static boolean hasFailed() {
        return failed;
    }

    public static LoadingProgress workerProgress() {
        StartupWork work = WORKER.get();
        return work == null ? null : work.progress;
    }

    public static void onPublish(Runnable action) {
        StartupWork work = WORKER.get();
        if (work == null) {
            action.run();
        } else {
            work.publication.add(action);
        }
    }

    private static void startWorker(Runnable start) {
        StartupWork work = new StartupWork();
        activeWork = work;
        Thread worker = new Thread(() -> runStartup(start, work), "LazyJei startup");
        worker.setDaemon(true);
        worker.start();
    }

    private static void runStartup(Runnable start, StartupWork work) {
        WORKER.set(work);
        try {
            start.run();
            Platform.runOnClient(() -> publish(work));
        } catch (Throwable error) {
            Platform.runOnClient(() -> fail(error));
        } finally {
            WORKER.remove();
        }
    }

    private static void publish(StartupWork work) {
        if (pendingReload != null) {
            Runnable reload = pendingReload;
            pendingReload = null;
            startWorker(reload);
            return;
        }
        try {
            work.publication.forEach(Runnable::run);
            activeWork = null;
            LazyJei.LOGGER.info("JEI startup complete");
        } catch (Throwable error) {
            fail(error);
        }
    }

    private static void fail(Throwable error) {
        activeWork = null;
        pendingReload = null;
        failed = true;
        LazyJei.LOGGER.error("Deferred JEI startup failed", error);
    }

    private static final class StartupWork {
        private final LoadingProgress progress = new LoadingProgress();
        private final List<Runnable> publication = new ArrayList<>();
    }
}
