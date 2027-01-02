package com.gtnewhorizons.angelica.mixins.early.celeritas.light;

import com.gtnewhorizons.angelica.api.BlockLightProvider;
import com.gtnewhorizons.angelica.api.ExtAoFaceData;
import com.gtnewhorizons.angelica.api.ExtLightDataAccess;
import com.gtnewhorizons.angelica.rendering.celeritas.compat.AoHelper;
import org.embeddedt.embeddium.impl.model.light.data.LightDataAccess;
import org.embeddedt.embeddium.impl.model.light.smooth.AoFaceData;
import org.embeddedt.embeddium.impl.model.quad.properties.ModelQuadFacing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AoFaceData.class, remap = false)
public class MixinAoFaceData implements ExtAoFaceData {

    /** Fused cache word with no light in any channel. */
    @Unique private static final long ANGELICA$UNLIT = 0x1000_0000_1000L;
    @Unique private static final long ANGELICA$RB = 0x0F0F_0000_0F0FL;

    @Unique private final float[] angelica$rl = new float[4];
    @Unique private final float[] angelica$gl = new float[4];
    @Unique private final float[] angelica$bl = new float[4];
    @Unique private final float[] angelica$skyRl = new float[4];
    @Unique private final float[] angelica$skyGl = new float[4];
    @Unique private final float[] angelica$skyBl = new float[4];

    @Override
    public float[] angelica$getRl() {
        return angelica$rl;
    }

    @Override
    public float[] angelica$getGl() {
        return angelica$gl;
    }

    @Override
    public float[] angelica$getBl() {
        return angelica$bl;
    }

    @Override
    public float angelica$getBlendedR(float[] w) {
        return angelica$rl[0] * w[0] + angelica$rl[1] * w[1] + angelica$rl[2] * w[2] + angelica$rl[3] * w[3];
    }

    @Override
    public float angelica$getBlendedG(float[] w) {
        return angelica$gl[0] * w[0] + angelica$gl[1] * w[1] + angelica$gl[2] * w[2] + angelica$gl[3] * w[3];
    }

    @Override
    public float angelica$getBlendedB(float[] w) {
        return angelica$bl[0] * w[0] + angelica$bl[1] * w[1] + angelica$bl[2] * w[2] + angelica$bl[3] * w[3];
    }

    @Override
    public float[] angelica$getSkyRl() {
        return angelica$skyRl;
    }

    @Override
    public float[] angelica$getSkyGl() {
        return angelica$skyGl;
    }

    @Override
    public float[] angelica$getSkyBl() {
        return angelica$skyBl;
    }

    @Override
    public float angelica$getBlendedSkyR(float[] w) {
        return angelica$skyRl[0] * w[0] + angelica$skyRl[1] * w[1] + angelica$skyRl[2] * w[2] + angelica$skyRl[3] * w[3];
    }

    @Override
    public float angelica$getBlendedSkyG(float[] w) {
        return angelica$skyGl[0] * w[0] + angelica$skyGl[1] * w[1] + angelica$skyGl[2] * w[2] + angelica$skyGl[3] * w[3];
    }

    @Override
    public float angelica$getBlendedSkyB(float[] w) {
        return angelica$skyBl[0] * w[0] + angelica$skyBl[1] * w[1] + angelica$skyBl[2] * w[2] + angelica$skyBl[3] * w[3];
    }

    @Inject(method = "initLightData", at = @At("TAIL"))
    private void angelica$initRGBData(LightDataAccess cache, int x, int y, int z, ModelQuadFacing direction, boolean offset, CallbackInfo ci) {
        final ExtLightDataAccess rgbCache = (ExtLightDataAccess) cache;
        if (!rgbCache.angelica$isRGBEnabled()) return;

        final int adjX, adjY, adjZ;

        if (offset) {
            adjX = x + direction.getStepX();
            adjY = y + direction.getStepY();
            adjZ = z + direction.getStepZ();
        } else {
            adjX = x;
            adjY = y;
            adjZ = z;
        }

        final ModelQuadFacing[] faces = AoHelper.getFaces(direction);

        // Edge opacity
        final boolean e0op = LightDataAccess.unpackOP(cache.get(adjX, adjY, adjZ, faces[0]));
        final boolean e1op = LightDataAccess.unpackOP(cache.get(adjX, adjY, adjZ, faces[1]));
        final boolean e2op = LightDataAccess.unpackOP(cache.get(adjX, adjY, adjZ, faces[2]));
        final boolean e3op = LightDataAccess.unpackOP(cache.get(adjX, adjY, adjZ, faces[3]));

        // Center
        final int adjWord = cache.get(adjX, adjY, adjZ);
        final boolean useFallback = offset && LightDataAccess.unpackFO(adjWord);
        final int caX = useFallback ? x : adjX;
        final int caY = useFallback ? y : adjY;
        final int caZ = useFallback ? z : adjZ;
        final int caIdx = rgbCache.angelica$getIndex(caX, caY, caZ);

        // Edge world coords
        final int e0x = adjX + faces[0].getStepX(), e0y = adjY + faces[0].getStepY(), e0z = adjZ + faces[0].getStepZ();
        final int e1x = adjX + faces[1].getStepX(), e1y = adjY + faces[1].getStepY(), e1z = adjZ + faces[1].getStepZ();
        final int e2x = adjX + faces[2].getStepX(), e2y = adjY + faces[2].getStepY(), e2z = adjZ + faces[2].getStepZ();
        final int e3x = adjX + faces[3].getStepX(), e3y = adjY + faces[3].getStepY(), e3z = adjZ + faces[3].getStepZ();

        // Edge indices
        final int e0Idx = rgbCache.angelica$getIndex(e0x, e0y, e0z);
        final int e1Idx = rgbCache.angelica$getIndex(e1x, e1y, e1z);
        final int e2Idx = rgbCache.angelica$getIndex(e2x, e2y, e2z);
        final int e3Idx = rgbCache.angelica$getIndex(e3x, e3y, e3z);

        // Corner world coords + indices; only compute if not occluded
        final int c0x, c0y, c0z, c0Idx;
        if (e2op && e0op) { c0x = c0y = c0z = c0Idx = 0; }
        else {
            c0x = e0x + faces[2].getStepX(); c0y = e0y + faces[2].getStepY(); c0z = e0z + faces[2].getStepZ();
            c0Idx = rgbCache.angelica$getIndex(c0x, c0y, c0z);
        }

        final int c1x, c1y, c1z, c1Idx;
        if (e3op && e0op) { c1x = c1y = c1z = c1Idx = 0; }
        else {
            c1x = e0x + faces[3].getStepX(); c1y = e0y + faces[3].getStepY(); c1z = e0z + faces[3].getStepZ();
            c1Idx = rgbCache.angelica$getIndex(c1x, c1y, c1z);
        }

        final int c2x, c2y, c2z, c2Idx;
        if (e2op && e1op) { c2x = c2y = c2z = c2Idx = 0; }
        else {
            c2x = e1x + faces[2].getStepX(); c2y = e1y + faces[2].getStepY(); c2z = e1z + faces[2].getStepZ();
            c2Idx = rgbCache.angelica$getIndex(c2x, c2y, c2z);
        }

        final int c3x, c3y, c3z, c3Idx;
        if (e3op && e1op) { c3x = c3y = c3z = c3Idx = 0; }
        else {
            c3x = e1x + faces[3].getStepX(); c3y = e1y + faces[3].getStepY(); c3z = e1z + faces[3].getStepZ();
            c3Idx = rgbCache.angelica$getIndex(c3x, c3y, c3z);
        }

        final long caF = rgbCache.angelica$getFusedByIndex(caIdx, caX, caY, caZ);
        final long e0F = rgbCache.angelica$getFusedByIndex(e0Idx, e0x, e0y, e0z);
        final long e1F = rgbCache.angelica$getFusedByIndex(e1Idx, e1x, e1y, e1z);
        final long e2F = rgbCache.angelica$getFusedByIndex(e2Idx, e2x, e2y, e2z);
        final long e3F = rgbCache.angelica$getFusedByIndex(e3Idx, e3x, e3y, e3z);
        final long c0F = (e2op && e0op) ? e0F : rgbCache.angelica$getFusedByIndex(c0Idx, c0x, c0y, c0z);
        final long c1F = (e3op && e0op) ? e0F : rgbCache.angelica$getFusedByIndex(c1Idx, c1x, c1y, c1z);
        final long c2F = (e2op && e1op) ? e1F : rgbCache.angelica$getFusedByIndex(c2Idx, c2x, c2y, c2z);
        final long c3F = (e3op && e1op) ? e1F : rgbCache.angelica$getFusedByIndex(c3Idx, c3x, c3y, c3z);

        angelica$corner(0, e3F, e0F, c1F, caF);
        angelica$corner(1, e2F, e0F, c0F, caF);
        angelica$corner(2, e2F, e1F, c2F, caF);
        angelica$corner(3, e3F, e1F, c3F, caF);
    }

    /** Fills unlit samples like AoFaceData.calculateCornerBrightness, or solid blocks would darken the color but not the lightmap. */
    @Unique
    private void angelica$corner(int i, long a, long b, long c, long d) {
        if (a == ANGELICA$UNLIT || b == ANGELICA$UNLIT || c == ANGELICA$UNLIT || d == ANGELICA$UNLIT) {
            final long min = angelica$minLit(angelica$minLit(a, b), angelica$minLit(c, d));
            if (a == ANGELICA$UNLIT) a = min;
            if (b == ANGELICA$UNLIT) b = min;
            if (c == ANGELICA$UNLIT) c = min;
            if (d == ANGELICA$UNLIT) d = min;
        }
        // Sums every other channel at once, a byte each
        final long rb = (a & ANGELICA$RB) + (b & ANGELICA$RB) + (c & ANGELICA$RB) + (d & ANGELICA$RB);
        final long g = (a >>> 4 & ANGELICA$RB) + (b >>> 4 & ANGELICA$RB) + (c >>> 4 & ANGELICA$RB) + (d >>> 4 & ANGELICA$RB);
        angelica$rl[i] = (rb >>> 40 & 0xFF) * 0.25f;
        angelica$gl[i] = (g >>> 32 & 0xFF) * 0.25f;
        angelica$bl[i] = (rb >>> 32 & 0xFF) * 0.25f;
        angelica$skyRl[i] = (rb >>> 8 & 0xFF) * 0.25f;
        angelica$skyGl[i] = (g & 0xFF) * 0.25f;
        angelica$skyBl[i] = (rb & 0xFF) * 0.25f;
    }

    @Unique
    private static long angelica$minLit(long a, long b) {
        if (a == ANGELICA$UNLIT) return b;
        if (b == ANGELICA$UNLIT) return a;
        return angelica$lightmap(a) <= angelica$lightmap(b) ? a : b;
    }

    @Unique
    private static int angelica$lightmap(long fused) {
        return angelica$max((int) fused) << 4 | angelica$max((int) (fused >>> 32));
    }

    @Unique
    private static int angelica$max(int rgb) {
        return Math.max(BlockLightProvider.unpackR(rgb), Math.max(BlockLightProvider.unpackG(rgb), BlockLightProvider.unpackB(rgb)));
    }
}
