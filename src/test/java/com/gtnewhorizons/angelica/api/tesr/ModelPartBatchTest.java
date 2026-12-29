package com.gtnewhorizons.angelica.api.tesr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelPartBatchTest {
    @Test
    void immediateScopesNestAndRecover() {
        try {
            ModelPartBatch.beginImmediate();
            ModelPartBatch.beginImmediate();
            ModelPartBatch.endImmediate();
            assertTrue(ModelPartBatch.isImmediate());
            ModelPartBatch.endImmediate();
            assertFalse(ModelPartBatch.isImmediate());
            assertThrows(IllegalStateException.class, ModelPartBatch::endImmediate);
            ModelPartBatch.beginImmediate();
        } finally {
            ModelPartBatch.resetAfterCrash();
        }
        assertFalse(ModelPartBatch.isImmediate());
    }
}
