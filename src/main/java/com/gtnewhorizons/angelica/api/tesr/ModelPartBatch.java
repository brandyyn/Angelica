package com.gtnewhorizons.angelica.api.tesr;

import com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher;
import net.minecraft.client.model.ModelRenderer;

import java.util.function.Predicate;

/** For parts that override {@code ModelRenderer.render} */
public final class ModelPartBatch {

    private static Predicate<ModelRenderer> immediate;

    private ModelPartBatch() {}

    /** Return true for parts whose draw state cannot be captured by the batch. */
    public static Predicate<ModelRenderer> setImmediateFilter(Predicate<ModelRenderer> filter) {
        final var previous = immediate;
        immediate = filter;
        return previous;
    }

    public static boolean isImmediate(ModelRenderer part) {
        return immediate != null && immediate.test(part);
    }

    /** @return false if it cannot be batched */
    public static boolean partDraw(ModelRenderer part, float scale) {
        return ModelPartBatcher.partDraw(part, scale, null);
    }

    public static boolean partDraw(ModelRenderer part, float scale, ModelPartMeshBuilder builder) {
        return ModelPartBatcher.partDraw(part, scale, builder);
    }
}
