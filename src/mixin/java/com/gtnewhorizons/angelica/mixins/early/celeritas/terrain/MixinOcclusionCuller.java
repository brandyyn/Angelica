package com.gtnewhorizons.angelica.mixins.early.celeritas.terrain;

import com.gtnewhorizons.angelica.mixins.interfaces.ViewportSearch;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.embeddedt.embeddium.impl.render.chunk.occlusion.OcclusionCuller;
import org.embeddedt.embeddium.impl.render.viewport.Viewport;
import org.joml.Vector3ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = OcclusionCuller.class, remap = false)
public abstract class MixinOcclusionCuller {
    @ModifyExpressionValue(method = { "init", "initWithinWorld", "initOutsideWorldHeight", "process" },
        at = @At(value = "INVOKE", target = "Lorg/embeddedt/embeddium/impl/render/viewport/Viewport;getChunkCoord()Lorg/joml/Vector3ic;"),
        require = 4)
    private Vector3ic angelica$searchRoot(Vector3ic camera, @Local(argsOnly = true) Viewport viewport) {
        return ViewportSearch.origin(viewport, camera);
    }
}
