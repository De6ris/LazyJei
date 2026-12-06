package com.github.debris.lazyjei;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LazyJei {
    public static final String MOD_ID = Tags.MOD_ID;
    public static final String MOD_NAME = Tags.MOD_NAME;
    public static final String VERSION = Tags.VERSION;
    public static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    private LazyJei() {
    }
}
