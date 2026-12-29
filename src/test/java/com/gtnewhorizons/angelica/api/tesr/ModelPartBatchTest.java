package com.gtnewhorizons.angelica.api.tesr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelPartBatchTest {
    @Test
    void restoresPreviousFilter() {
        final var previous = ModelPartBatch.setImmediateFilter(part -> true);
        try {
            assertTrue(ModelPartBatch.isImmediate(null));
            final var first = ModelPartBatch.setImmediateFilter(null);
            assertFalse(ModelPartBatch.isImmediate(null));
            ModelPartBatch.setImmediateFilter(first);
            assertTrue(ModelPartBatch.isImmediate(null));
        } finally {
            ModelPartBatch.setImmediateFilter(previous);
        }
    }
}
