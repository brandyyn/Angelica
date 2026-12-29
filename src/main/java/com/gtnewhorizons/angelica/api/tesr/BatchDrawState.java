package com.gtnewhorizons.angelica.api.tesr;

import com.gtnewhorizons.angelica.rendering.tesr.TesrBatchRenderer;

/** State shared by entity and block entity draws, including deferred flushes. */
public interface BatchDrawState {
    static BatchDrawState set(BatchDrawState state) {
        return TesrBatchRenderer.setDrawState(state);
    }

    /** Return true to request a matching end call. */
    boolean begin();
    void end();
}
