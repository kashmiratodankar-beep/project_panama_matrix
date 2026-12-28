package com.panamamatrix.memory;

import java.lang.foreign.ValueLayout;
import java.util.Objects;

/**
 * Defines the two-dimensional row-major layout of a float matrix stored in
 * off-heap memory via Java 25's Project Panama {@code MemorySegment} API.
 *
 * <p>Each element is stored as a 32-bit IEEE-754 {@code float} using
 * {@link ValueLayout#JAVA_FLOAT}. Dimension and byte-offset math use
 * {@code long} arithmetic and {@link Math#multiplyExact} where appropriate
 * to prevent 32-bit integer overflow on large financial matrices.</p>
 */
public final class MatrixSchema {

    // Shared memory layout representing a single 32-bit float element.
    public static final ValueLayout.OfFloat ELEMENT_LAYOUT = ValueLayout.JAVA_FLOAT;

    // Byte size of a single float element (4 bytes).
    public static final long ELEMENT_BYTES = ELEMENT_LAYOUT.byteSize();

    // Total number of rows in the matrix (non-negative).
    private final int rows;

    // Total number of columns in the matrix (non-negative).
    private final int cols;

    /**
     * Constructs a new {@code MatrixSchema} with the specified row and column counts.
     *
     * @param rows number of rows (must be 0 or greater)
     * @param cols number of columns (must be 0 or greater)
     * @throws IllegalArgumentException if {@code rows} or {@code cols} is negative
     */
    public MatrixSchema(int rows, int cols) {
        // Reject negative dimensions early so invalid schemas cannot be allocated.
        if (rows < 0 || cols < 0) {
            throw new IllegalArgumentException(
                    "Matrix dimensions must be non-negative: rows=" + rows + ", cols=" + cols
            );
        }
        // Store validated row and column counts.
        this.rows = rows;
        this.cols = cols;
    }

    /**
     * Returns the number of rows in this matrix schema.
     *
     * @return row count
     */
    public int rows() {
        return rows;
    }

    /**
     * Returns the number of columns in this matrix schema.
     *
     * @return column count
     */
    public int cols() {
        return cols;
    }

    /**
     * Returns the total number of float elements in the matrix.
     *
     * @return total element count ({@code rows * cols})
     */
    public long elementCount() {
        // Widen to long before multiplying to avoid int overflow on larger grids.
        return (long) rows * (long) cols;
    }

    /**
     * Computes the total off-heap byte size required for the entire matrix.
     *
     * @return required byte size ({@code elementCount() * ELEMENT_BYTES})
     * @throws ArithmeticException if the byte count overflows {@code long}
     */
    public long totalBytes() {
        // Throw ArithmeticException rather than wrapping around on huge allocations.
        return Math.multiplyExact(elementCount(), ELEMENT_BYTES);
    }

    /**
     * Computes the byte offset for element {@code (row, col)} in row-major order.
     *
     * @param row zero-based row index
     * @param col zero-based column index
     * @return byte offset from the start of the matrix memory segment
     * @throws IndexOutOfBoundsException if {@code row} or {@code col} is out of range
     * @throws ArithmeticException       if the offset calculation overflows {@code long}
     */
    public long byteOffset(int row, int col) {
        // Verify row and column indices fall within [0, rows) and [0, cols).
        checkBounds(row, col);
        // Convert 2D coordinates (row, col) into a flat 1D row-major element index.
        long index = Math.multiplyExact((long) row, (long) cols) + (long) col;
        // Convert element index into byte offset using ELEMENT_BYTES.
        return Math.multiplyExact(index, ELEMENT_BYTES);
    }

    /**
     * Computes the starting byte offset of the specified row in row-major order.
     *
     * @param row zero-based row index
     * @return starting byte offset for {@code row}
     * @throws IndexOutOfBoundsException if {@code row} is outside {@code [0, rows)}
     * @throws ArithmeticException       if the offset calculation overflows {@code long}
     */
    public long rowByteOffset(int row) {
        if (row < 0 || row >= rows) {
            throw new IndexOutOfBoundsException(
                    String.format("Row index %d out of bounds for matrix [%d x %d]", row, rows, cols)
            );
        }
        long index = Math.multiplyExact((long) row, (long) cols);
        return Math.multiplyExact(index, ELEMENT_BYTES);
    }

    /**
     * Validates that {@code row} and {@code col} lie within the matrix bounds.
     *
     * @param row zero-based row index to check
     * @param col zero-based column index to check
     * @throws IndexOutOfBoundsException if {@code row} or {@code col} is out of bounds
     */
    public void checkBounds(int row, int col) {
        // Ensure both row and column indices are non-negative and strictly below limits.
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            throw new IndexOutOfBoundsException(
                    String.format("Index (%d, %d) out of bounds for matrix [%d x %d]", row, col, rows, cols)
            );
        }
    }

    /**
     * Returns {@code true} if the matrix has zero total elements.
     *
     * @return whether this schema represents an empty matrix
     */
    public boolean isEmpty() {
        return rows == 0 || cols == 0;
    }

    /**
     * Returns {@code true} if the matrix has an equal number of rows and columns.
     *
     * @return whether this schema is square
     */
    public boolean isSquare() {
        return rows == cols;
    }

    /**
     * Checks whether another schema has identical row and column dimensions.
     *
     * @param other schema to compare against
     * @return {@code true} if non-null and dimensions match
     */
    public boolean hasSameShape(MatrixSchema other) {
        return other != null && this.rows == other.rows && this.cols == other.cols;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MatrixSchema other)) return false;
        return this.rows == other.rows && this.cols == other.cols;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols);
    }

    @Override
    public String toString() {
        return String.format("MatrixSchema[%dx%d, elements=%d, bytes=%d]", rows, cols, elementCount(), totalBytes());
    }
}