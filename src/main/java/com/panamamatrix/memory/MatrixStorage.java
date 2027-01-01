package com.panamamatrix.memory;

import java.lang.foreign.MemorySegment;
import java.util.Objects;

/**
 * Holds a single off-heap matrix allocation together with its layout metadata,
 * owning {@link MemoryManager}, and pre-bound {@link MatrixAccessor}.
 *
 * <p>This class does not own the underlying arena directly; instead, it delegates
 * lifecycle and liveness checks to {@link MemoryManager} so callers cannot read
 * or write native memory after the arena closes.</p>
 */
public final class MatrixStorage {

    // Immutable matrix dimensions and byte-offset rules for this allocation.
    private final MatrixSchema schema;

    // Backing off-heap memory segment allocated from the manager's arena.
    private final MemorySegment segment;

    // Owning lifecycle manager used to verify whether the segment is still valid.
    private final MemoryManager memoryManager;

    // Reusable accessor bound to this storage instance for element operations.
    private final MatrixAccessor accessor;

    /**
     * Creates a new off-heap matrix storage wrapper and validates all dependencies.
     *
     * @param schema        non-null matrix schema describing rows, columns, and layout
     * @param segment       non-null off-heap memory segment backing the matrix
     * @param memoryManager non-null manager controlling arena lifetime
     * @throws NullPointerException if any constructor argument is {@code null}
     */
    public MatrixStorage(MatrixSchema schema, MemorySegment segment, MemoryManager memoryManager) {
        // Fail fast on null arguments so invalid storage instances cannot be built.
        this.schema = Objects.requireNonNull(schema, "MatrixSchema must not be null");
        this.segment = Objects.requireNonNull(segment, "MemorySegment must not be null");
        this.memoryManager = Objects.requireNonNull(memoryManager, "MemoryManager must not be null");

        // Bind a MatrixAccessor to this storage instance once at construction time.
        this.accessor = new MatrixAccessor(this);
    }

    /**
     * Returns the {@link MatrixSchema} describing this matrix's shape and byte layout.
     *
     * @return matrix schema
     */
    public MatrixSchema schema() {
        return schema;
    }

    /**
     * Returns the number of rows in this matrix.
     *
     * @return row count from {@link #schema()}
     */
    public int rows() {
        return schema.rows();
    }

    /**
     * Returns the number of columns in this matrix.
     *
     * @return column count from {@link #schema()}
     */
    public int cols() {
        return schema.cols();
    }

    /**
     * Returns the total number of float elements in this matrix.
     *
     * @return element count ({@code rows * cols})
     */
    public long elementCount() {
        return schema.elementCount();
    }

    /**
     * Returns the total off-heap byte size allocated for this matrix.
     *
     * @return byte size from {@link #schema()}
     */
    public long byteSize() {
        return schema.totalBytes();
    }

    /**
     * Returns {@code true} if this matrix has zero total elements.
     *
     * @return whether the matrix is empty
     */
    public boolean isEmpty() {
        return schema.isEmpty();
    }

    /**
     * Returns the backing {@link MemorySegment} after confirming the arena is still open.
     *
     * @return active off-heap memory segment
     * @throws IllegalStateException if the owning {@link MemoryManager} has closed
     */
    public MemorySegment segment() {
        // Enforce arena liveness before exposing the underlying off-heap segment.
        ensureActive();
        return segment;
    }

    /**
     * Returns the {@link MatrixAccessor} associated with this matrix storage.
     *
     * @return matrix accessor instance
     */
    public MatrixAccessor accessor() {
        return accessor;
    }

    /**
     * Reports whether the owning memory arena is still open and safe to access.
     *
     * @return {@code true} if active, {@code false} after the manager is closed
     */
    public boolean isActive() {
        // Delegate liveness state directly to the owning MemoryManager.
        return memoryManager.isOpen();
    }

    /**
     * Asserts that the owning {@link MemoryManager} and arena are still open.
     *
     * @throws IllegalStateException if the arena has already been closed
     */
    public void ensureActive() {
        memoryManager.ensureOpen();
    }

    /**
     * Returns a concise diagnostic summary of this matrix storage instance.
     *
     * @return string containing dimensions, byte size, and active status
     */
    @Override
    public String toString() {
        return String.format(
                "MatrixStorage[shape=%dx%d, bytes=%d, active=%s]",
                rows(), cols(), byteSize(), isActive()
        );
    }
}