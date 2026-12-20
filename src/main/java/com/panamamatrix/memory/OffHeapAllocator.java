package com.panamamatrix.memory;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

/**
 * Low-level factory and allocation helper for provisioning off-heap
 * {@link MemorySegment} buffers using Java 25's Project Panama {@link Arena} API.
 *
 * <p>Separates arena lifetime policies (confined vs. shared) and byte-alignment
 * rules from higher-level matrix accounting in {@link MemoryManager}, keeping
 * native allocation calls explicit and predictable.</p>
 *
 * <p>All matrix segments are aligned to {@link MatrixSchema#ELEMENT_BYTES} so
 * 32-bit float reads, writes, and downstream SIMD operations remain well-aligned.</p>
 */
public final class OffHeapAllocator {

    /**
     * Creates a confined arena whose native memory is bound to the creating thread
     * and deterministically released when closed.
     *
     * @return a new confined {@link Arena} instance
     */
    public Arena createConfinedArena() {
        // Confined arenas avoid cross-thread synchronization overhead for single-thread workloads.
        return Arena.ofConfined();
    }

    /**
     * Creates a shared arena whose native memory can be accessed across multiple threads
     * and released deterministically when closed.
     *
     * @return a new shared {@link Arena} instance
     */
    public Arena createSharedArena() {
        // Shared arenas support concurrent reads/writes across worker threads or tasks.
        return Arena.ofShared();
    }

    /**
     * Allocates an aligned off-heap {@link MemorySegment} sized for the given
     * {@link MatrixSchema} inside the supplied {@link Arena}.
     *
     * @param arena  target arena responsible for the allocation's lifecycle
     * @param schema matrix schema defining total element count and byte size
     * @return newly allocated off-heap {@link MemorySegment}
     * @throws IllegalArgumentException if {@code arena} or {@code schema} is {@code null}
     * @throws ArithmeticException      if {@code schema.totalBytes()} overflows {@code long}
     */
    public MemorySegment allocateMatrix(Arena arena, MatrixSchema schema) {
        // Guard against null arenas before attempting any native allocation call.
        if (arena == null) {
            throw new IllegalArgumentException("Arena must not be null");
        }

        // Guard against null schemas so dimension and byte-size rules are always present.
        if (schema == null) {
            throw new IllegalArgumentException("MatrixSchema must not be null");
        }

        // Compute exact byte capacity required by the matrix (checks for long overflow).
        long bytes = schema.totalBytes();

        // Use float element width (4 bytes) as the minimum byte alignment boundary.
        long alignment = MatrixSchema.ELEMENT_BYTES;

        // Allocate the off-heap segment from the arena with the requested alignment.
        return arena.allocate(bytes, alignment);
    }
}