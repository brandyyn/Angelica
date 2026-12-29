package com.gtnewhorizons.angelica.api.shaders;

import com.gtnewhorizons.angelica.glsm.states.FogState;

import java.util.function.IntSupplier;

public final class FragmentFog {
    public static final int DEFAULT = -1;
    public static final int RADIAL = FogState.FRAGMENT_RADIAL;
    public static final int RADIAL_FADE = FogState.FRAGMENT_RADIAL_FADE;

    private FragmentFog() {}

    /** Resolve distance while building the draw key. RADIAL_FADE attenuates alpha after alpha testing. */
    public static IntSupplier set(IntSupplier mode) {
        return FogState.setDistanceOverride(mode);
    }
}
