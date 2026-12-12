package com.github.debris.lazyjei;

public final class ModReference {
    public static final String JEI = "jei";
    public static final String MODULAR_UI = "modularui";

    private ModReference() {
    }

    public static boolean hasMod(String modId) {
        return Platform.hasMod(modId);
    }

    public static boolean earlyHasMod(String modId) {
        return Platform.earlyHasMod(modId);
    }
}
