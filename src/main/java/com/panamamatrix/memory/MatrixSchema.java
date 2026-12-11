package com.panamamatrix.memory;

import java.lang.foreign.ValueLayout;

public final class MatrixSchema {
    public static final ValueLayout.OfFloat ELEMENT_LAYOUT = ValueLayout.JAVA_FLOAT;
    public static final long ELEMENT_BYTES = ELEMENT_LAYOUT.byteSize();

    private final int rows;
    private final int cols;

    public MatrixSchema(int rows, int cols) {
        if (rows < 0 || cols < 0) {
            throw new IllegalArgumentException(
                    "Matrix dimensions must be non-negative: rows=" + rows + ", cols=" + cols
            );
        }
        this.rows = rows;
        this.cols = cols;
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    public long elementCount() {
        return (long) rows * (long) cols;
    }

    public long totalBytes() {
        return Math.multiplyExact(elementCount(), ELEMENT_BYTES);
    }

    public long byteOffset(int row, int col) {
        checkBounds(row, col);
        long index = Math.multiplyExact((long) row, (long) cols) + (long) col;
        return Math.multiplyExact(index, ELEMENT_BYTES);
    }

    public void checkBounds(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            throw new IndexOutOfBoundsException(
                    String.format("Index (%d, %d) out of bounds for matrix [%d x %d]", row, col, rows, cols)
            );
        }
    }
}