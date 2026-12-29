package com.gtnewhorizons.angelica.api.tesr;

import net.minecraft.util.ResourceLocation;

/** Applied when queuing item glint, including shadow replay. */
public interface ItemGlintStyle {
    ResourceLocation texture(ResourceLocation original);
    int colorABGR(int original);
}
