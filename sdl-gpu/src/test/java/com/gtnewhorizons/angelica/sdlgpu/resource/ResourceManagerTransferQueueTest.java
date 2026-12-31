package com.gtnewhorizons.angelica.sdlgpu.resource;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResourceManagerTransferQueueTest {
    @Test
    void fifoAcrossWrapGrowthAndRepeatedBursts() {
        final var queue = new ResourceManager.TransferQueue();
        long head = 0;
        long tail = 0;
        for (int n : new int[] { 32, 8192, 8192, 64, 16384 }) {
            for (int i = 0; i < n; i++) queue.enqueue(tail++);
            while (queue.size() > 3) assertEquals(head++, queue.dequeueLong());
        }
        while (head < tail) assertEquals(head++, queue.dequeueLong());
        assertThrows(NoSuchElementException.class, queue::dequeueLong);
    }
}
