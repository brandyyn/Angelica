package com.gtnewhorizons.angelica.client.rendering;

import com.gtnewhorizons.angelica.api.terrain.TerrainFog;
import com.gtnewhorizons.angelica.glsm.GLSMFog;
import org.embeddedt.embeddium.impl.render.chunk.fog.FogService;
import org.embeddedt.embeddium.impl.render.chunk.shader.ChunkFogMode;

public class AngelicaFogService implements FogService {
    public static final AngelicaFogService INSTANCE = new AngelicaFogService();

    private final float[] fogColorArray = new float[4];

    private static TerrainFog fog;

    public static TerrainFog setFog(TerrainFog override) {
        final var previous = fog;
        fog = override;
        return previous;
    }

    @Override
    public float getFogEnd() {
        final float value = GLSMFog.getFogState().getEnd();
        return fog == null ? value : fog.end(value);
    }

    @Override
    public float getFogStart() {
        final float value = GLSMFog.getFogState().getStart();
        return fog == null ? value : fog.start(value);
    }

    @Override
    public float getFogDensity() {
        return GLSMFog.getFogState().getDensity();
    }

    @Override
    public int getFogShapeIndex() {
        return 0; // 1.7.10 only has one fog shape
    }

    @Override
    public float getFogCutoff() {
        return getFogEnd();
    }

    @Override
    public float[] getFogColor() {
        final var fogState = GLSMFog.getFogState();
        final var color = fogState.getFogColor();
        fogColorArray[0] = (float) color.x;
        fogColorArray[1] = (float) color.y;
        fogColorArray[2] = (float) color.z;
        fogColorArray[3] = fogState.getFogAlpha();
        if (fog != null) fog.color(fogColorArray);
        return fogColorArray;
    }

    @Override
    public ChunkFogMode getFogMode() {
        if (!GLSMFog.getFogMode().isEnabled()) {
            return ChunkFogMode.NONE;
        }
        return ChunkFogMode.fromGLMode(GLSMFog.getFogState().getFogMode());
    }
}
