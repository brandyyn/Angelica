package com.gtnewhorizons.angelica.api.tesr;

import com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher;
import net.minecraft.client.model.ModelRenderer;

/** For parts that override {@code ModelRenderer.render} */
public final class ModelPartBatch {

    private static int immediateDepth;

    private ModelPartBatch() {}

    /** Render parts immediately while per-draw state cannot be captured. Pair with endImmediate in finally. */
    public static void beginImmediate() {
        immediateDepth++;
    }

    public static void endImmediate() {
        if (immediateDepth == 0) throw new IllegalStateException("endImmediate without beginImmediate");
        immediateDepth--;
    }

    public static void resetAfterCrash() {
        immediateDepth = 0;
    }

    public static boolean isImmediate() {
        return immediateDepth != 0;
    }

    /** @return false if it cannot be batched */
    public static boolean partDraw(ModelRenderer part, float scale) {
        return ModelPartBatcher.partDraw(part, scale, null);
    }

    public static boolean partDraw(ModelRenderer part, float scale, ModelPartMeshBuilder builder) {
        return ModelPartBatcher.partDraw(part, scale, builder);
    }
}
