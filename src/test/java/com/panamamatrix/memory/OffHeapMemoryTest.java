package com.panamamatrix.memory;

import java.lang.foreign.Arena;

public final class OffHeapMemoryTest {

    public static void main(String[] args) {
        testSmallMatrixReadWrite();
        testEmptyMatrix();
        testLargeMatrix();
        testOutOfBoundsRejected();
        testAccessAfterArenaCloseRejected();
        System.out.println("All Person 1 off-heap memory checks passed.");
    }

    private static void testSmallMatrixReadWrite() {
        try (MemoryManager manager = new MemoryManager(Arena.ofConfined())) {
            MatrixSchema schema = new MatrixSchema(3, 4);
            MatrixStorage matrix = manager.allocateMatrix(schema);
            MatrixAccessor accessor = matrix.accessor();

            accessor.setFloat(0, 0, 1.5f);
            accessor.setFloat(1, 2, -4.25f);
            accessor.setFloat(2, 3, 100.0f);

            assertEquals(1.5f, accessor.getFloat(0, 0), "Mismatch at (0, 0)");
            assertEquals(-4.25f, accessor.getFloat(1, 2), "Mismatch at (1, 2)");
            assertEquals(100.0f, accessor.getFloat(2, 3), "Mismatch at (2, 3)");
            assertEquals(0.0f, accessor.getFloat(0, 1), "Unset element should default to 0.0f");
            if (manager.currentAllocatedBytes() != 3L * 4L * 4L) {
                throw new AssertionError("Unexpected allocated byte count");
            }
        }
    }

    private static void testEmptyMatrix() {
        try (MemoryManager manager = new MemoryManager(Arena.ofConfined())) {
            MatrixSchema emptySchema = new MatrixSchema(0, 0);
            MatrixStorage emptyMatrix = manager.allocateMatrix(emptySchema);
            if (emptyMatrix.schema().elementCount() != 0 || emptyMatrix.schema().totalBytes() != 0) {
                throw new AssertionError("Empty matrix should have 0 elements and 0 bytes");
            }
            expectThrows(IndexOutOfBoundsException.class, () -> emptyMatrix.accessor().getFloat(0, 0));
        }
    }

    private static void testLargeMatrix() {
        try (MemoryManager manager = new MemoryManager(Arena.ofShared())) {
            MatrixSchema largeSchema = new MatrixSchema(1000, 1000); // 4,000,000 bytes (~4 MB)
            MatrixStorage largeMatrix = manager.allocateMatrix(largeSchema);
            MatrixAccessor accessor = largeMatrix.accessor();

            accessor.setFloat(999, 999, 42.75f);
            assertEquals(42.75f, accessor.getFloat(999, 999), "Mismatch at (999, 999)");
            if (manager.currentAllocatedBytes() != 4_000_000L) {
                throw new AssertionError("Expected 4,000,000 allocated bytes");
            }
        }
    }

    private static void testOutOfBoundsRejected() {
        try (MemoryManager manager = new MemoryManager(Arena.ofConfined())) {
            MatrixSchema schema = new MatrixSchema(2, 2);
            MatrixAccessor accessor = manager.allocateMatrix(schema).accessor();

            expectThrows(IndexOutOfBoundsException.class, () -> accessor.getFloat(-1, 0));
            expectThrows(IndexOutOfBoundsException.class, () -> accessor.getFloat(2, 0));
            expectThrows(IndexOutOfBoundsException.class, () -> accessor.setFloat(0, 2, 1.0f));
        }
    }

    private static void testAccessAfterArenaCloseRejected() {
        MemoryManager manager = new MemoryManager(Arena.ofConfined());
        MatrixSchema schema = new MatrixSchema(2, 2);
        MatrixAccessor accessor = manager.allocateMatrix(schema).accessor();
        accessor.setFloat(0, 0, 9.0f);

        manager.close();

        expectThrows(IllegalStateException.class, () -> accessor.getFloat(0, 0));
        expectThrows(IllegalStateException.class, () -> accessor.setFloat(0, 0, 3.0f));
    }

    private static void assertEquals(float expected, float actual, String message) {
        if (Float.compare(expected, actual) != 0) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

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