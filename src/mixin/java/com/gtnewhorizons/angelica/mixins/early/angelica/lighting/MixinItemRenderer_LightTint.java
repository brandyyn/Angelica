package com.gtnewhorizons.angelica.mixins.early.angelica.lighting;

import com.gtnewhorizons.angelica.experimental.surround.Surround;
import com.gtnewhorizons.angelica.rendering.tesr.LightTint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer_LightTint {

    @Surround(method = "renderItemInFirstPerson")
    private void angelica$tintHand(float partialTicks) {
        @Surround.Carry
        final int outerTint = LightTint.beginHand(Minecraft.getMinecraft().thePlayer);
    }

    @Surround.Finally
    private void angelica$restoreTint(@Surround.Carry int outerTint) {
        LightTint.set(outerTint);
    }
}
