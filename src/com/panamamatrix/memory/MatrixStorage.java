package com.panamamatrix.memory;

import java.lang.foreign.MemorySegment;
import java.util.Objects;

public final class MatrixStorage {
    private final MatrixSchema schema;
    private final MemorySegment segment;
    private final MemoryManager memoryManager;
    private final MatrixAccessor accessor;

    public MatrixStorage(MatrixSchema schema, MemorySegment segment, MemoryManager memoryManager) {
        this.schema = Objects.requireNonNull(schema, "MatrixSchema must not be null");
        this.segment = Objects.requireNonNull(segment, "MemorySegment must not be null");
        this.memoryManager = Objects.requireNonNull(memoryManager, "MemoryManager must not be null");
        this.accessor = new MatrixAccessor(this);
    }

    public MatrixSchema schema() {
        return schema;
    }

    public MemorySegment segment() {
        memoryManager.ensureOpen();
        return segment;
    }

    public MatrixAccessor accessor() {
        return accessor;
    }

    public boolean isActive() {
        return memoryManager.isOpen();
    }
}