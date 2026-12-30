package com.gtnewhorizons.angelica.api.glstate;

import com.gtnewhorizons.angelica.glsm.DisplayListManager;
import com.gtnewhorizons.angelica.glsm.GLSMBlend;
import com.gtnewhorizons.angelica.glsm.GLSMBuffers;
import com.gtnewhorizons.angelica.glsm.GLSMDepthStencilAlpha;
import com.gtnewhorizons.angelica.glsm.GLSMEnable;
import com.gtnewhorizons.angelica.glsm.GLSMFog;
import com.gtnewhorizons.angelica.glsm.GLSMFramebuffer;
import com.gtnewhorizons.angelica.glsm.GLSMMatrices;
import com.gtnewhorizons.angelica.glsm.GLSMPrograms;
import com.gtnewhorizons.angelica.glsm.GLSMRasterizer;
import com.gtnewhorizons.angelica.glsm.GLSMTextures;
import com.gtnewhorizons.angelica.glsm.GLSMVertexInput;
import com.gtnewhorizons.angelica.glsm.GLStateManager;
import com.gtnewhorizons.angelica.glsm.backend.BackendManager;
import com.gtnewhorizons.angelica.glsm.ffp.ShaderManager;
import com.gtnewhorizons.angelica.glsm.stacks.FogStateStack;
import java.nio.FloatBuffer;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

/** Read-only access to the GL state Angelica tracks. Call from the render thread. */
public final class GLState {

    private GLState() {}

    public static boolean isFogEnabled() {
        return GLSMFog.getFogMode().isEnabled();
    }

    /** @return The fog mode: GL_EXP, GL_EXP2 or GL_LINEAR. */
    public static int getFogMode() {
        return GLSMFog.getFogState().getFogMode();
    }

    public static float getFogStart() {
        return GLSMFog.getFogState().getStart();
    }

    public static float getFogEnd() {
        return GLSMFog.getFogState().getEnd();
    }

    public static float getFogDensity() {
        return GLSMFog.getFogState().getDensity();
    }

    public static Vector4f getFogColor(Vector4f dest) {
        final FogStateStack fog = GLSMFog.getFogState();
        return dest.set((float) fog.getFogColor().x, (float) fog.getFogColor().y, (float) fog.getFogColor().z, fog.getFogAlpha());
    }

    public static Vector3d getFogColor(Vector3d dest) {
        return dest.set(GLSMFog.getFogState().getFogColor());
    }

    /** Writes the fog color as RGBA at the buffer's position. The position is not changed. */
    public static void getFogColor(FloatBuffer rgba) {
        final FogStateStack fog = GLSMFog.getFogState();
        final int pos = rgba.position();
        rgba.put(pos, (float) fog.getFogColor().x);
        rgba.put(pos + 1, (float) fog.getFogColor().y);
        rgba.put(pos + 2, (float) fog.getFogColor().z);
        rgba.put(pos + 3, fog.getFogAlpha());
    }

    public static Matrix4f getModelViewMatrix(Matrix4f dest) {
        return dest.set(GLSMMatrices.getModelViewMatrix());
    }

    public static Matrix4f getProjectionMatrix(Matrix4f dest) {
        return dest.set(GLSMMatrices.getProjectionMatrix());
    }

    public static String getRenderBackendName() {
        return GLStateManager.getRenderBackendName();
    }

    public static boolean isRenderThread() {
        return GLStateManager.isMainThread();
    }

    public static boolean isRecording() {
        return DisplayListManager.isRecording();
    }

    public static boolean isCachingEnabled() {
        return GLStateManager.isCachingEnabled();
    }

    public static boolean supportsGpuProfiling() {
        return BackendManager.RENDER_BACKEND.supportsGpuProfiling();
    }

    public static boolean hasShaderManager() {
        return ShaderManager.getInstance() != null;
    }

    public static boolean depthWriteEnabled() {
        return GLSMDepthStencilAlpha.getDepthState().isEnabled();
    }

    public static boolean hasDefaultDepthClear() {
        return GLSMDepthStencilAlpha.getDepthState().getClearValue() == 1.0;
    }

    public static int getMatrixMode() {
        return GLSMMatrices.getMatrixMode().getMode();
    }

    public static int getActiveProgram() {
        return GLSMPrograms.getActiveProgram();
    }

    public static int getBoundVAO() {
        return GLSMVertexInput.getBoundVAO();
    }

    public static int getBoundVBO() {
        return GLSMBuffers.getBoundVBO();
    }

    public static int getReadFramebuffer() {
        return GLSMFramebuffer.getReadFramebuffer();
    }

    public static int getDrawFramebuffer() {
        return GLSMFramebuffer.getDrawFramebuffer();
    }

    public static int getActiveTextureUnitForServerState() {
        return GLSMTextures.getActiveTextureUnitForServerState();
    }

    public static int getClientActiveTextureUnit() {
        return GLSMTextures.getClientActiveTextureUnit();
    }

    public static int getViewportX() {
        return GLSMRasterizer.getViewportState().x;
    }

    public static int getViewportY() {
        return GLSMRasterizer.getViewportState().y;
    }

    public static int getViewportWidth() {
        return GLSMRasterizer.getViewportState().width;
    }

    public static int getViewportHeight() {
        return GLSMRasterizer.getViewportState().height;
    }

    public static int getBoundTextureForServerState(int unit) {
        return GLSMTextures.getBoundTextureForServerState(unit);
    }

    public static boolean matchesFogColor(FloatBuffer values) {
        final var fog = GLSMFog.getFogState();
        final var rgb = fog.getFogColor();
        final int i = values.position();
        return rgb.x == values.get(i) && rgb.y == values.get(i + 1)
            && rgb.z == values.get(i + 2) && fog.getFogAlpha() == values.get(i + 3);
    }

    public static void getProjectionMatrix(float[] values) {
        GLSMMatrices.getProjectionMatrix().get(values);
    }

    public static void getModelViewMatrix(float[] values) {
        GLSMMatrices.getModelViewMatrix().get(values);
    }

    public static Matrix4f getModelViewProjection(Matrix4f dest) {
        return getProjectionMatrix(dest).mul(GLSMMatrices.getModelViewMatrix());
    }

    /** State required to cover a color-only target with a counter-clockwise triangle. */
    public static boolean hasFullColorCoverage() {
        final var mask = GLSMBlend.getColorMask();
        if (!mask.red || !mask.green || !mask.blue || !mask.alpha
            || GLSMRasterizer.getScissorTest().isEnabled()
            || GLSMBlend.getColorLogicOpState().isEnabled()
            || GLSMRasterizer.getPolygonStippleState().isEnabled()
            || GLSMRasterizer.getPolygonSmoothState().isEnabled()
            || GLSMRasterizer.getSampleAlphaToCoverageState().isEnabled()
            || GLSMRasterizer.getSampleCoverageState().isEnabled()
            || GLSMEnable.glIsEnabled(GL11.GL_STENCIL_TEST)
            || GLSMEnable.glIsEnabled(org.lwjgl.opengl.GL30.GL_RASTERIZER_DISCARD)) return false;
        final var polygon = GLSMRasterizer.getPolygonState();
        if (polygon.getFrontMode() != GL11.GL_FILL || polygon.getBackMode() != GL11.GL_FILL) return false;
        if (GLSMRasterizer.getCullState().isEnabled()) {
            final boolean ccw = polygon.getFrontFace() == GL11.GL_CCW;
            if (polygon.getCullFaceMode() != (ccw ? GL11.GL_BACK : GL11.GL_FRONT)) return false;
        }
        for (final var clip : GLSMRasterizer.getClipPlaneStates()) {
            if (clip.isEnabled()) return false;
        }
        return true;
    }
}
