package com.gtnewhorizons.angelica.api.options;

public final class VideoOptions {
    private static boolean mipmapLevelsVisible = true;

    private VideoOptions() {}

    /** Set before the quality page is built. */
    public static void setMipmapLevelsVisible(boolean visible) {
        mipmapLevelsVisible = visible;
    }

    public static boolean isMipmapLevelsVisible() {
        return mipmapLevelsVisible;
    }
}
