package com.panamamatrix.memory;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Coordinates the lifecycle, allocation accounting, and deterministic cleanup of
 * off-heap matrix memory backed by a Java 25 Project Panama {@link Arena}.
 *
 * <p>Implements {@link AutoCloseable} so callers can scope allocations inside
 * try-with-resources blocks and guarantee native memory release on exit.</p>
 */
public final class MemoryManager implements AutoCloseable {

    // Underlying Project Panama arena that governs native segment lifetime.
    private final Arena arena;

    // Low-level allocator responsible for provisioning segments from the arena.
    private final OffHeapAllocator allocator;

    // Thread-safe counter tracking total bytes currently allocated in this manager.
    private final AtomicLong allocatedBytes = new AtomicLong(0L);

    // Guard flag ensuring close() performs teardown only once.
    private final AtomicBoolean closed = new AtomicBoolean(false);

    /**
     * Constructs a new {@code MemoryManager} wrapping the provided {@link Arena}.
     *
     * @param arena non-null arena whose scope controls off-heap allocations
     * @throws NullPointerException if {@code arena} is {@code null}
     */
    public MemoryManager(Arena arena) {
        // Reject a null arena immediately so allocation calls cannot fail late.
        this.arena = Objects.requireNonNull(arena, "Arena must not be null");
        // Instantiate a dedicated allocator helper for matrix segment creation.
        this.allocator = new OffHeapAllocator();
    }

    /**
     * Allocates an off-heap matrix described by {@code schema} and records its size.
     *
     * @param schema non-null matrix schema defining dimensions and byte layout
     * @return a {@link MatrixStorage} handle bound to this manager
     * @throws IllegalStateException if the manager or arena is already closed
     * @throws NullPointerException  if {@code schema} is {@code null}
     */
    public MatrixStorage allocateMatrix(MatrixSchema schema) {
        // Verify the arena is still open before requesting native memory.
        ensureOpen();
        // Allocate the backing off-heap MemorySegment for the requested schema.
        MemorySegment segment = allocator.allocateMatrix(arena, schema);
        // Update total tracked byte usage atomically for diagnostics and tests.
        allocatedBytes.addAndGet(schema.totalBytes());
        // Wrap segment, schema, and manager reference into a MatrixStorage view.
        return new MatrixStorage(schema, segment, this);
    }

    /**
     * Returns the total number of bytes currently tracked as allocated.
     *
     * @return tracked byte count (reset to {@code 0} after {@link #close()})
     */
    public long currentAllocatedBytes() {
        return allocatedBytes.get();
    }

    /**
     * Checks whether this manager has not been closed and its arena is still alive.
     *
     * @return {@code true} if active and safe for allocations, {@code false} otherwise
     */
    public boolean isOpen() {
        // Both the local close flag and the arena's scope liveness must agree.
        return !closed.get() && arena.scope().isAlive();
    }

    /**
     * Asserts that the manager and underlying arena are still open.
     *
     * @throws IllegalStateException if closed or if the arena scope is no longer alive
     */
    public void ensureOpen() {
        // Fail fast before returning or mutating any off-heap memory segment.
        if (closed.get() || !arena.scope().isAlive()) {
            throw new IllegalStateException("MemoryManager/Arena is already closed");
        }
    }

    /**
     * Closes the underlying arena idempotently and resets tracked allocation bytes.
     */
    @Override
    public void close() {
        // compareAndSet guarantees teardown runs at most once even under concurrency.
        if (closed.compareAndSet(false, true)) {
            // Clear tracked byte count before releasing native arena resources.
            allocatedBytes.set(0L);
            // Release all off-heap segments associated with this arena.
            arena.close();
        }
    }
}