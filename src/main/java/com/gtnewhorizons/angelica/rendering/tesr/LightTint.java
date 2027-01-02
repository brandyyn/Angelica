package com.gtnewhorizons.angelica.rendering.tesr;

import com.gtnewhorizons.angelica.api.BlockLightProvider;
import com.gtnewhorizons.angelica.api.TintRegistry;
import com.gtnewhorizons.angelica.glsm.GLSMCurrentAttribs;
import net.coderbot.batchedentityrendering.impl.AngelicaBufferSource;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;

/** Colored light on entities and tile entities. Batched geometry takes it when queued, immediate draws through the shader color. */
final class LightTint {
    static final int NONE = -1;

    private static final float[] scratch = new float[3];
    private static int current = NONE;

    private LightTint() {}

    static int begin(Entity entity) {
        // An entity outside any chunk drawn by another renderer (item frame contents, spawner preview) has no world position to sample
        if (!entity.addedToChunk && BatchEligibility.insideRenderer() || !inWorldPass()) return current;
        return set(sample(entity.worldObj, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY + entity.getEyeHeight()), MathHelper.floor_double(entity.posZ)));
    }

    static int begin(TileEntity te) {
        if (te == null || !te.hasWorldObj() || !inWorldPass()) return current;
        return set(sample(te.getWorldObj(), te.xCoord, te.yCoord, te.zCoord));
    }

    private static boolean inWorldPass() {
        return BlockLightProvider.isRegistered() && MinecraftForgeClient.getRenderPass() >= 0;
    }

    /** Returns the previous tint, for the caller to restore. */
    static int set(int tint) {
        final int previous = current;
        if (tint != previous) {
            current = tint;
            GLSMCurrentAttribs.setShaderColor((tint & 0xFF) / 255f, (tint >> 8 & 0xFF) / 255f, (tint >> 16 & 0xFF) / 255f, 1f);
        }
        return previous;
    }

    static int apply(int colorABGR) {
        return VertexTransform.mulColor(colorABGR, current);
    }

    static int sample(World world, int x, int y, int z) {
        final BlockLightProvider provider = BlockLightProvider.getInstance();
        final int block = provider.getBlockLightRGB(world, x, y, z);
        final int sky = world.provider.hasNoSky ? -1 : provider.getSkyLightRGB(world, x, y, z);
        if (block == -1 && sky == -1) return NONE;
        float br = 0, bg = 0, bb = 0, sr = 0, sg = 0, sb = 0;
        if (block != -1) {
            br = BlockLightProvider.unpackR(block);
            bg = BlockLightProvider.unpackG(block);
            bb = BlockLightProvider.unpackB(block);
        }
        if (sky != -1) {
            final int sub = world.skylightSubtracted;
            sr = Math.max(0, BlockLightProvider.unpackR(sky) - sub);
            sg = Math.max(0, BlockLightProvider.unpackG(sky) - sub);
            sb = Math.max(0, BlockLightProvider.unpackB(sky) - sub);
        }
        if (br == 0 && bg == 0 && bb == 0 && sr >= 15f && sg >= 15f && sb >= 15f) return NONE;
        TintRegistry.getCurrent().computeTint(br, bg, bb, sr, sg, sb, scratch);
        return AngelicaBufferSource.packAbgr(scratch[0], scratch[1], scratch[2], 1f);
    }
}
