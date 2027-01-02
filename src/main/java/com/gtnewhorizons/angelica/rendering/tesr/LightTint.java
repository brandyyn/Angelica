package com.gtnewhorizons.angelica.rendering.tesr;

import com.gtnewhorizons.angelica.api.BlockLightProvider;
import com.gtnewhorizons.angelica.api.TintRegistry;
import com.gtnewhorizons.angelica.glsm.GLSMCurrentAttribs;
import com.gtnewhorizons.angelica.glsm.GLStateManager;
import com.gtnewhorizons.angelica.glsm.hooks.GLSMHooks;
import net.coderbot.batchedentityrendering.impl.AngelicaBufferSource;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;

/**
 * Colored light on entities, tile entities, particles and the held item. Batched geometry takes it when queued, immediate draws through the shader color.
 * A tint is packed ABGR with the block light level it was sampled at in place of alpha.
 */
public final class LightTint {
    static final int NONE = -1;

    private static final float[] scratch = new float[3];
    private static int sampled = NONE;
    private static int current = NONE;

    static {
        GLSMHooks.LIGHTMAP_COORDS.addListener(event -> update(event.x));
    }

    private LightTint() {}

    static int begin(Entity entity) {
        // An entity outside any chunk drawn by another renderer (item frame contents, spawner preview) has no world position to sample
        if (!entity.addedToChunk && BatchEligibility.insideRenderer() || !inWorldPass()) return sampled;
        return set(sample(entity));
    }

    static int begin(TileEntity te) {
        if (te == null || !te.hasWorldObj() || !inWorldPass()) return sampled;
        return set(sample(te.getWorldObj(), te.xCoord, te.yCoord, te.zCoord));
    }

    public static int beginHand(EntityPlayer player) {
        if (!BlockLightProvider.isRegistered()) return sampled;
        return set(sample(player.worldObj, player.posX, player.posY, player.posZ));
    }

    /** Tints the vertices a particle added to the tessellator. */
    public static void tintParticle(EntityFX particle, Tessellator tessellator, int firstVertex) {
        if (!tessellator.hasColor) return;
        final int tint = particleTint(particle, tessellator.brightness);
        if (tint == NONE) return;
        // The particle may have drawn and restarted the tessellator
        if (firstVertex > tessellator.vertexCount) firstVertex = 0;
        final int[] data = tessellator.rawBuffer;
        for (int i = firstVertex * 8 + 5, end = tessellator.vertexCount * 8; i < end; i += 8) {
            data[i] = VertexTransform.mulColor(data[i], tint);
        }
    }

    public static int tintParticle(EntityFX particle, int colorABGR, int packedLight) {
        return VertexTransform.mulColor(colorABGR, particleTint(particle, packedLight));
    }

    private static int particleTint(EntityFX particle, int packedLight) {
        if (!BlockLightProvider.isRegistered()) return NONE;
        return lit(sample(particle), packedLight & 0xFFFF);
    }

    private static boolean inWorldPass() {
        return BlockLightProvider.isRegistered() && MinecraftForgeClient.getRenderPass() >= 0;
    }

    /** Returns the previous tint, for the caller to restore. */
    public static int set(int tint) {
        final int previous = sampled;
        sampled = tint;
        update(GLStateManager.ctx().lastBrightnessX);
        return previous;
    }

    private static void update(float blockLight) {
        final int tint = lit(sampled, blockLight);
        if (tint == current) return;
        current = tint;
        GLSMCurrentAttribs.setShaderColor((tint & 0xFF) / 255f, (tint >> 8 & 0xFF) / 255f, (tint >> 16 & 0xFF) / 255f, 1f);
    }

    /** White for anything drawn brighter than the light around it, which its renderer made glow. */
    private static int lit(int tint, float blockLight) {
        return tint == NONE || blockLight > ((tint >>> 24) + 1) * 16 ? NONE : tint | 0xFF000000;
    }

    static int apply(int colorABGR) {
        return VertexTransform.mulColor(colorABGR, current);
    }

    /** At the block Entity.getBrightnessForRender reads. */
    private static int sample(Entity entity) {
        final double height = (entity.boundingBox.maxY - entity.boundingBox.minY) * 0.66;
        return sample(entity.worldObj, entity.posX, entity.posY - entity.yOffset + height, entity.posZ);
    }

    private static int sample(World world, double x, double y, double z) {
        return sample(world, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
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
        return AngelicaBufferSource.packAbgr(scratch[0], scratch[1], scratch[2], Math.max(br, Math.max(bg, bb)) / 255f);
    }
}
