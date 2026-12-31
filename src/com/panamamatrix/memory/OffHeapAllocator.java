package com.panamamatrix.memory;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

public final class OffHeapAllocator {

    public Arena createConfinedArena() {
        return Arena.ofConfined();
    }

    public Arena createSharedArena() {
        return Arena.ofShared();
    }

    public MemorySegment allocateMatrix(Arena arena, MatrixSchema schema) {
        if (arena == null) {
            throw new IllegalArgumentException("Arena must not be null");
        }
        if (schema == null) {
            throw new IllegalArgumentException("MatrixSchema must not be null");
        }
        long bytes = schema.totalBytes();
        long alignment = MatrixSchema.ELEMENT_BYTES;
        return arena.allocate(bytes, alignment);
    }
}