package com.panamamatrix.memory;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public final class MemoryManager implements AutoCloseable {
    private final Arena arena;
    private final OffHeapAllocator allocator;
    private final AtomicLong allocatedBytes = new AtomicLong(0L);
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public MemoryManager(Arena arena) {
        this.arena = Objects.requireNonNull(arena, "Arena must not be null");
        this.allocator = new OffHeapAllocator();
    }

    public MatrixStorage allocateMatrix(MatrixSchema schema) {
        ensureOpen();
        MemorySegment segment = allocator.allocateMatrix(arena, schema);
        allocatedBytes.addAndGet(schema.totalBytes());
        return new MatrixStorage(schema, segment, this);
    }

    public long currentAllocatedBytes() {
        return allocatedBytes.get();
    }

    public boolean isOpen() {
        return !closed.get() && arena.scope().isAlive();
    }

    public void ensureOpen() {
        if (closed.get() || !arena.scope().isAlive()) {
            throw new IllegalStateException("MemoryManager/Arena is already closed");
        }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            allocatedBytes.set(0L);
            arena.close();
        }
    }
}