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
 * <p>All matrix segments are aligned to {@link MatrixSchema#ELEMENT_BYTES} by
 * default so 32-bit float reads, writes, and downstream SIMD operations remain
 * well-aligned and avoid unaligned native access penalties.</p>
 *
 * <p>Note: this class is intentionally stateless and {@code final}; callers that
 * need automatic closing or byte-usage accounting should manage arenas through
 * {@link MemoryManager} or try-with-resources blocks.</p>
 */
public final class OffHeapAllocator {

    /**
     * Returns the default byte alignment used for float matrix allocations.
     *
     * @return default alignment in bytes ({@link MatrixSchema#ELEMENT_BYTES})
     */
    public long defaultAlignment() {
        // Matches 32-bit IEEE-754 float width (4 bytes).
        return MatrixSchema.ELEMENT_BYTES;
    }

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
     * @param arena  target arena responsible for the allocation's lifecycle
     * @param schema matrix schema defining total element count and byte size
     * @return newly allocated off-heap {@link MemorySegment}
     * @throws IllegalArgumentException if {@code arena} or {@code schema} is {@code null}
     * @throws ArithmeticException      if {@code schema.totalBytes()} overflows {@code long}
     */
    public MemorySegment allocateMatrix(Arena arena, MatrixSchema schema) {
        // Delegate to the custom-alignment helper using the default float alignment.
        return allocateWithAlignment(arena, schema, defaultAlignment());
    }

    /**
     * Allocates an aligned off-heap {@link MemorySegment} and explicitly fills every
     * byte with zero so callers get a deterministic clean slate.
     *
     * @param arena  target arena responsible for the allocation's lifecycle
     * @param schema matrix schema defining total element count and byte size
     * @return zero-initialized off-heap {@link MemorySegment}
     * @throws IllegalArgumentException if {@code arena} or {@code schema} is {@code null}
     * @throws ArithmeticException      if {@code schema.totalBytes()} overflows {@code long}
     */
    public MemorySegment allocateZeroedMatrix(Arena arena, MatrixSchema schema) {
        MemorySegment segment = allocateMatrix(arena, schema);
        // Zero-fill the entire backing segment before returning it to the caller.
        segment.fill((byte) 0);
        return segment;
    }

    /**
     * Allocates an off-heap {@link MemorySegment} sized for {@code schema} using a
     * caller-specified byte alignment (must be a positive power of two).
     *
     * <p>Validation occurs before any native allocation so malformed inputs fail
     * loudly with clear exceptions rather than partial or uninitialized state.</p>
     *
     * @param arena     target arena responsible for the allocation's lifecycle
     * @param schema    matrix schema defining total element count and byte size
     * @param alignment byte alignment boundary (positive power of two)
     * @return newly allocated off-heap {@link MemorySegment}
     * @throws IllegalArgumentException if arguments are null or {@code alignment} is invalid
     * @throws ArithmeticException      if {@code schema.totalBytes()} overflows {@code long}
     */
    public MemorySegment allocateWithAlignment(Arena arena, MatrixSchema schema, long alignment) {
        // Guard against null arenas before attempting any native allocation call.
        if (arena == null) {
            throw new IllegalArgumentException("Arena must not be null");
        }

        // Guard against null schemas so dimension and byte-size rules are always present.
        if (schema == null) {
            throw new IllegalArgumentException("MatrixSchema must not be null");
        }

        // Ensure alignment is a positive power of two as required by Arena.allocate().
        if (alignment <= 0 || (alignment & (alignment - 1)) != 0) {
            throw new IllegalArgumentException("Alignment must be a positive power of two: " + alignment);
        }

        // Compute exact byte capacity required by the matrix (checks for long overflow).
        long bytes = schema.totalBytes();

        // Allocate the off-heap segment from the arena with the requested alignment.
        return arena.allocate(bytes, alignment);
    }

    /**
     * Checks whether the given alignment value is a positive power of two.
     *
     * @param alignment candidate alignment in bytes
     * @return {@code true} if valid for {@link Arena#allocate(long, long)}
     */
    public boolean isValidAlignment(long alignment) {
        return alignment > 0 && (alignment & (alignment - 1)) == 0;
    }

    /**
     * Returns a concise description of this allocator's default configuration.
     *
     * @return diagnostic string with default byte alignment
     */
    @Override
    public String toString() {
        return "OffHeapAllocator[defaultAlignment=" + defaultAlignment() + "]";
    }
}