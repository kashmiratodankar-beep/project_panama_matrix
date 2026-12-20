package com.panamamatrix.memory;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

/**
 * Low-level factory and allocation helper for provisioning off-heap
 * {@link MemorySegment} buffers using Java 25's Project Panama {@link Arena} API.
 *
 * <p>Separates arena lifetime policies (confined vs. shared) and byte-alignment
 * rules from higher-level matrix accounting in {@link MemoryManager}, keeping
 * native allocation calls explicit, auditable, and predictable.</p>
 *
 * <p>All matrix segments are aligned to {@link MatrixSchema#ELEMENT_BYTES} so
 * 32-bit float reads, writes, and downstream SIMD operations remain well-aligned
 * and avoid unaligned native access penalties.</p>
 *
 * <p>Note: this class is intentionally stateless and {@code final}; callers that
 * need automatic closing or byte-usage accounting should manage arenas through
 * {@link MemoryManager} or try-with-resources blocks.</p>
 */
public final class OffHeapAllocator {

    /**
     * Creates a confined arena whose native memory is bound to the creating thread
     * and deterministically released when closed.
     *
     * <p>Use confined arenas for single-threaded matrix construction, local
     * scratch buffers, or short-lived tests where cross-thread sharing is not
     * required.</p>
     *
     * @return a new confined {@link Arena} instance
     */
    public Arena createConfinedArena() {
        // Confined arenas avoid cross-thread synchronization overhead for single-thread workloads.
        // Only the thread that creates the arena can access or close its segments.
        return Arena.ofConfined();
    }

    /**
     * Creates a shared arena whose native memory can be accessed across multiple threads
     * and released deterministically when closed.
     *
     * <p>Use shared arenas when worker threads, pricing pipelines, or test harnesses
     * read from the same off-heap matrix concurrently.</p>
     *
     * @return a new shared {@link Arena} instance
     */
    public Arena createSharedArena() {
        // Shared arenas support concurrent reads/writes across worker threads or tasks.
        // Closing a shared arena still invalidates all segments once no longer needed.
        return Arena.ofShared();
    }

    /**
     * Allocates an aligned off-heap {@link MemorySegment} sized for the given
     * {@link MatrixSchema} inside the supplied {@link Arena}.
     *
     * <p>Validation occurs before any native allocation so malformed inputs fail
     * loudly with clear exceptions rather than partial or uninitialized state.</p>
     *
     * @param arena  target arena responsible for the allocation's lifecycle
     * @param schema matrix schema defining total element count and byte size
     * @return newly allocated off-heap {@link MemorySegment}
     * @throws IllegalArgumentException if {@code arena} or {@code schema} is {@code null}
     * @throws ArithmeticException      if {@code schema.totalBytes()} overflows {@code long}
     */
    public MemorySegment allocateMatrix(Arena arena, MatrixSchema schema) {
        // Guard against null arenas before attempting any native allocation call.
        // Failing early prevents obscure NullPointerException traces deep in FFM internals.
        if (arena == null) {
            throw new IllegalArgumentException("Arena must not be null");
        }

        // Guard against null schemas so dimension and byte-size rules are always present.
        // A valid schema is required even for 0x0 matrices to compute totalBytes() safely.
        if (schema == null) {
            throw new IllegalArgumentException("MatrixSchema must not be null");
        }

        // Compute exact byte capacity required by the matrix (checks for long overflow).
        // For example, a 1000x1000 float matrix requires 4,000,000 bytes.
        long bytes = schema.totalBytes();

        // Use float element width (4 bytes) as the minimum byte alignment boundary.
        // Matches MatrixSchema.ELEMENT_LAYOUT so offsets stay naturally aligned.
        long alignment = MatrixSchema.ELEMENT_BYTES;

        // Allocate the off-heap segment from the arena with the requested alignment.
        // Ownership stays with 'arena', so closing the arena reclaims this memory.
        return arena.allocate(bytes, alignment);
    }
}