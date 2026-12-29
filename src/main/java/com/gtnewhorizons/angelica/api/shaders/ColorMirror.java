package com.gtnewhorizons.angelica.api.shaders;

import com.gtnewhorizons.angelica.glsm.ffp.ShaderManager;

/** Mirror fixed-function colour to draw buffer 1. The caller owns the framebuffer and draw buffers. */
public final class ColorMirror {
    private ColorMirror() {}

    /** Restore the previous setting before changing draw buffers. */
    public static boolean set(boolean enabled) {
        return ShaderManager.setColorMirror(enabled);
    }

    public static void release() {
        ShaderManager.releaseColorMirror();
    }
}
