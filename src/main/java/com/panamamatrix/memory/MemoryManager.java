package com.panamamatrix.memory;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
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

    // Thread-safe counter tracking how many matrices have been allocated while open.
    private final AtomicInteger allocationCount = new AtomicInteger(0);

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
        // Reject null schemas early before touching the arena.
        Objects.requireNonNull(schema, "MatrixSchema must not be null");
        // Verify the arena is still open before requesting native memory.
        ensureOpen();
        // Allocate the backing off-heap MemorySegment for the requested schema.
        MemorySegment segment = allocator.allocateMatrix(arena, schema);
        // Update total tracked byte usage atomically for diagnostics and tests.
        allocatedBytes.addAndGet(schema.totalBytes());
        // Increment active matrix allocation counter.
        allocationCount.incrementAndGet();
        // Wrap segment, schema, and manager reference into a MatrixStorage view.
        return new MatrixStorage(schema, segment, this);
    }

    /**
     * Convenience overload that builds a {@link MatrixSchema} from row and column
     * counts and allocates the backing off-heap matrix.
     *
     * @param rows number of rows (must be 0 or greater)
     * @param cols number of columns (must be 0 or greater)
     * @return a {@link MatrixStorage} handle bound to this manager
     * @throws IllegalArgumentException if {@code rows} or {@code cols} is negative
     * @throws IllegalStateException    if the manager or arena is already closed
     */
    public MatrixStorage allocateMatrix(int rows, int cols) {
        return allocateMatrix(new MatrixSchema(rows, cols));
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
     * Returns the number of matrices allocated through this manager while open.
     *
     * @return allocation count (reset to {@code 0} after {@link #close()})
     */
    public int allocationCount() {
        return allocationCount.get();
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
     * Checks whether this manager or its underlying arena has already been closed.
     *
     * @return {@code true} if closed, {@code false} if still open
     */
    public boolean isClosed() {
        return !isOpen();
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
     * Closes the underlying arena idempotently and resets tracked allocation metrics.
     */
    @Override
    public void close() {
        // compareAndSet guarantees teardown runs at most once even under concurrency.
        if (closed.compareAndSet(false, true)) {
            // Clear tracked byte and matrix counters before releasing native resources.
            allocatedBytes.set(0L);
            allocationCount.set(0);
            // Release all off-heap segments associated with this arena.
            arena.close();
        }
    }

    /**
     * Returns a concise diagnostic summary of this manager's current state.
     *
     * @return string containing open status, matrix count, and allocated bytes
     */
    @Override
    public String toString() {
        return String.format(
                "MemoryManager[open=%s, allocations=%d, allocatedBytes=%d]",
                isOpen(), allocationCount(), currentAllocatedBytes()
        );
    }
}