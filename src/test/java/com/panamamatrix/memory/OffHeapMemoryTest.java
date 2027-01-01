package com.panamamatrix.memory;

import java.lang.foreign.Arena;

/**
 * Standalone verification suite for the Person 1 off-heap memory module.
 *
 * <p>Exercises {@link MemoryManager}, {@link MatrixSchema}, {@link MatrixStorage},
 * {@link OffHeapAllocator}, and {@link MatrixAccessor} across confined and shared
 * Project Panama arenas, verifying read/write accuracy, row helpers, zero-dimension
 * handling, byte accounting, bounds enforcement, schema validation, and post-close
 * lifecycle protection.</p>
 *
 * <p>Designed to run without an external JUnit runner so contributors can compile
 * and execute it directly with OpenJDK 25.</p>
 */
public final class OffHeapMemoryTest {

    // Expected byte width of a single IEEE-754 float in off-heap storage.
    private static final long FLOAT_BYTES = 4L;

    /**
     * Entry point executing all off-heap memory checks sequentially.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // Verify basic row-major writes, reads, default zero values, and byte accounting.
        testSmallMatrixReadWrite();

        // Verify 0x0 matrix edge cases and out-of-range reads on empty allocations.
        testEmptyMatrix();

        // Verify multi-megabyte shared-arena allocation and high-index coordinates.
        testLargeMatrix();

        // Verify bulk row reads/writes, fillRow(), and zero() helpers.
        testRowReadWriteAndFillHelpers();

        // Verify multiple matrices allocated in one MemoryManager sum bytes correctly.
        testMultipleMatrixLifecycle();

        // Verify schema equality, shape helpers, and rowByteOffset math.
        testSchemaHelpers();

        // Verify negative and out-of-range indices are rejected before memory access.
        testOutOfBoundsRejected();

        // Verify negative matrix dimensions fail fast during schema construction.
        testNegativeDimensionsRejected();

        // Verify reading or writing after arena closure fails with IllegalStateException.
        testAccessAfterArenaCloseRejected();

        // Verify calling close() more than once is safe and leaves byte tracking at zero.
        testIdempotentClose();

        // Print summary confirmation once every check completes without throwing.
        System.out.println("All Person 1 off-heap memory checks passed.");
    }

    /**
     * Checks read/write round-trips, default zero initialization, and exact byte
     * accounting on a small 3x4 confined-arena matrix.
     */
    private static void testSmallMatrixReadWrite() {
        // Allocate within a confined arena scoped to this try-with-resources block.
        try (MemoryManager manager = new MemoryManager(Arena.ofConfined())) {
            // Define a 3-row by 4-column float matrix schema (12 elements, 48 bytes).
            MatrixSchema schema = new MatrixSchema(3, 4);
            MatrixStorage matrix = manager.allocateMatrix(schema);
            MatrixAccessor accessor = matrix.accessor();

            // Write representative positive, negative, and whole-number float values.
            accessor.setFloat(0, 0, 1.5f);
            accessor.setFloat(1, 2, -4.25f);
            accessor.setFloat(2, 3, 100.0f);

            // Confirm written values match exactly at their target coordinates.
            assertEquals(1.5f, accessor.getFloat(0, 0), "Mismatch at (0, 0)");
            assertEquals(-4.25f, accessor.getFloat(1, 2), "Mismatch at (1, 2)");
            assertEquals(100.0f, accessor.getFloat(2, 3), "Mismatch at (2, 3)");

            // Confirm untouched cells default to 0.0f.
            assertEquals(0.0f, accessor.getFloat(0, 1), "Unset element should default to 0.0f");

            // Confirm tracked bytes equal rows * cols * sizeof(float).
            long expectedBytes = 3L * 4L * FLOAT_BYTES;
            if (manager.currentAllocatedBytes() != expectedBytes) {
                throw new AssertionError("Unexpected allocated byte count");
            }
        }
    }

    /**
     * Checks that a 0x0 matrix reports zero elements/bytes and still rejects
     * any coordinate lookup with {@link IndexOutOfBoundsException}.
     */
    private static void testEmptyMatrix() {
        try (MemoryManager manager = new MemoryManager(Arena.ofConfined())) {
            // Create an empty schema with zero rows and zero columns.
            MatrixSchema emptySchema = new MatrixSchema(0, 0);
            MatrixStorage emptyMatrix = manager.allocateMatrix(emptySchema);

            // Verify both element count and byte size are zero.
            if (emptyMatrix.schema().elementCount() != 0 || emptyMatrix.schema().totalBytes() != 0) {
                throw new AssertionError("Empty matrix should have 0 elements and 0 bytes");
            }

            // Confirm convenience getter agrees with schema state.
            if (!emptyMatrix.isEmpty()) {
                throw new AssertionError("Expected emptyMatrix.isEmpty() to be true");
            }

            // Any read on a 0x0 matrix must fail bounds validation.
            expectThrows(IndexOutOfBoundsException.class, () -> emptyMatrix.accessor().getFloat(0, 0));
        }
    }

    /**
     * Checks a 1000x1000 (~4 MB) matrix allocated in a shared arena, including
     * corner-element access and exact byte-counter verification.
     */
    private static void testLargeMatrix() {
        // Use a shared arena to exercise cross-thread-capable allocation paths.
        try (MemoryManager manager = new MemoryManager(Arena.ofShared())) {
            MatrixSchema largeSchema = new MatrixSchema(1000, 1000); // 4,000,000 bytes (~4 MB)
            MatrixStorage largeMatrix = manager.allocateMatrix(largeSchema);
            MatrixAccessor accessor = largeMatrix.accessor();

            // Write and read back the final element at (999, 999).
            accessor.setFloat(999, 999, 42.75f);
            assertEquals(42.75f, accessor.getFloat(999, 999), "Mismatch at (999, 999)");

            // Verify total tracked bytes match the 4,000,000-byte allocation.
            if (manager.currentAllocatedBytes() != 4_000_000L) {
                throw new AssertionError("Expected 4,000,000 allocated bytes");
            }
        }
    }

    /**
     * Checks bulk row read/write, {@link MatrixAccessor#fillRow(int, float)},
     * and {@link MatrixAccessor#zero()} on a 3x3 matrix.
     */
    private static void testRowReadWriteAndFillHelpers() {
        try (MemoryManager manager = new MemoryManager(Arena.ofConfined())) {
            MatrixStorage matrix = manager.allocateMatrix(3, 3);
            MatrixAccessor accessor = matrix.accessor();

            // Write a complete row and verify each element reads back accurately.
            float[] rowValues = new float[]{1.0f, 2.5f, -3.75f};
            accessor.writeRow(1, rowValues);

            float[] readBack = accessor.readRow(1);
            for (int c = 0; c < rowValues.length; c++) {
                assertEquals(rowValues[c], readBack[c], "Row mismatch at col " + c);
            }

            // Fill row 2 with a constant and check the values.
            accessor.fillRow(2, 7.0f);
            assertEquals(7.0f, accessor.getFloat(2, 0), "fillRow mismatch at (2, 0)");
            assertEquals(7.0f, accessor.getFloat(2, 2), "fillRow mismatch at (2, 2)");

            // Reset the entire matrix to 0.0f and verify.
            accessor.zero();
            assertEquals(0.0f, accessor.getFloat(1, 1), "zero() failed at (1, 1)");
            assertEquals(0.0f, accessor.getFloat(2, 2), "zero() failed at (2, 2)");

            // Reject mismatched row array lengths.
            expectThrows(IllegalArgumentException.class, () -> accessor.writeRow(0, new float[]{1.0f}));
        }
    }

    /**
     * Checks that allocating multiple matrices from one {@link MemoryManager}
     * sums byte usage accurately and resets counters on {@link MemoryManager#close()}.
     */
    private static void testMultipleMatrixLifecycle() {
        MemoryManager manager = new MemoryManager(Arena.ofConfined());
        MatrixStorage a = manager.allocateMatrix(2, 5); // 40 bytes
        MatrixStorage b = manager.allocateMatrix(4, 3); // 48 bytes

        // Verify convenience getters match expected dimensions.
        if (a.rows() != 2 || a.cols() != 5 || b.byteSize() != 48L) {
            throw new AssertionError("MatrixStorage convenience getters returned unexpected values");
        }

        // Verify combined byte tracking and allocation count.
        if (manager.currentAllocatedBytes() != 88L || manager.allocationCount() != 2) {
            throw new AssertionError("Unexpected multi-matrix allocation tracking");
        }

        // Closing the manager must reset both counters and mark storage inactive.
        manager.close();
        if (manager.currentAllocatedBytes() != 0L || manager.allocationCount() != 0 || a.isActive()) {
            throw new AssertionError("Manager state not cleanly reset after close()");
        }
    }

    /**
     * Checks {@link MatrixSchema} shape inspection, equality, and row byte offsets.
     */
    private static void testSchemaHelpers() {
        MatrixSchema square = new MatrixSchema(4, 4);
        MatrixSchema same = new MatrixSchema(4, 4);
        MatrixSchema rect = new MatrixSchema(4, 2);

        if (!square.isSquare() || rect.isSquare()) {
            throw new AssertionError("isSquare() returned incorrect result");
        }
        if (!square.hasSameShape(same) || square.hasSameShape(rect) || !square.equals(same)) {
            throw new AssertionError("Shape comparison / equals() mismatch");
        }
        if (square.rowByteOffset(2) != 2L * 4L * FLOAT_BYTES) {
            throw new AssertionError("Unexpected rowByteOffset for row 2");
        }
    }

    /**
     * Checks that negative and out-of-range row/column indices throw
     * {@link IndexOutOfBoundsException} on both reads and writes.
     */
    private static void testOutOfBoundsRejected() {
        try (MemoryManager manager = new MemoryManager(Arena.ofConfined())) {
            MatrixSchema schema = new MatrixSchema(2, 2);
            MatrixAccessor accessor = manager.allocateMatrix(schema).accessor();

            // Negative row index, row equal to row count, and column equal to col count.
            expectThrows(IndexOutOfBoundsException.class, () -> accessor.getFloat(-1, 0));
            expectThrows(IndexOutOfBoundsException.class, () -> accessor.getFloat(2, 0));
            expectThrows(IndexOutOfBoundsException.class, () -> accessor.setFloat(0, 2, 1.0f));
        }
    }

    /**
     * Checks that constructing {@link MatrixSchema} with negative row or column
     * counts throws {@link IllegalArgumentException}.
     */
    private static void testNegativeDimensionsRejected() {
        // Negative row count must be rejected immediately.
        expectThrows(IllegalArgumentException.class, () -> new MatrixSchema(-1, 4));

        // Negative column count must be rejected immediately.
        expectThrows(IllegalArgumentException.class, () -> new MatrixSchema(4, -1));
    }

    /**
     * Checks that closing {@link MemoryManager} invalidates subsequent reads and
     * writes with {@link IllegalStateException}.
     */
    private static void testAccessAfterArenaCloseRejected() {
        // Manage the arena explicitly so we can assert behavior after close().
        MemoryManager manager = new MemoryManager(Arena.ofConfined());
        MatrixSchema schema = new MatrixSchema(2, 2);
        MatrixAccessor accessor = manager.allocateMatrix(schema).accessor();
        accessor.setFloat(0, 0, 9.0f);

        // Close the manager and release the underlying off-heap arena.
        manager.close();

        // Both reads and writes after closure must be rejected.
        expectThrows(IllegalStateException.class, () -> accessor.getFloat(0, 0));
        expectThrows(IllegalStateException.class, () -> accessor.setFloat(0, 0, 3.0f));
    }

    /**
     * Checks that invoking {@link MemoryManager#close()} repeatedly is idempotent
     * and keeps tracked bytes at zero.
     */
    private static void testIdempotentClose() {
        MemoryManager manager = new MemoryManager(Arena.ofConfined());
        manager.allocateMatrix(new MatrixSchema(2, 3));

        // First close releases native memory; second close should be a safe no-op.
        manager.close();
        manager.close();

        // Byte counter should remain 0 after teardown.
        if (manager.currentAllocatedBytes() != 0L) {
            throw new AssertionError("Expected 0 allocated bytes after close()");
        }
    }

    /**
     * Compares two {@code float} values using {@link Float#compare(float, float)}
     * and throws an {@link AssertionError} with context on mismatch.
     *
     * @param expected expected float value
     * @param actual   actual float value read from memory
     * @param message  failure context included in the assertion error
     */
    private static void assertEquals(float expected, float actual, String message) {
        if (Float.compare(expected, actual) != 0) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    /**
     * Executes {@code action} and verifies that it throws an instance of
     * {@code expectedType}.
     *
     * @param expectedType expected exception or throwable class
     * @param action       code block expected to throw
     */
    private static void expectThrows(Class<? extends Throwable> expectedType, Runnable action) {
        try {
            action.run();
        } catch (Throwable ex) {
            if (expectedType.isInstance(ex)) {
                return;
            }
            throw new AssertionError("Expected " + expectedType.getSimpleName() + " but got " + ex);
        }
        throw new AssertionError("Expected " + expectedType.getSimpleName() + " to be thrown");
    }
}