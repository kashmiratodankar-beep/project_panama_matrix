package com.panamamatrix.memory;

import java.util.Objects;

/**
 * Provides safe, bounds-checked read, write, and fill operations over an off-heap
 * {@link MatrixStorage} instance backed by a Project Panama {@code MemorySegment}.
 *
 * <p>All element reads and writes translate two-dimensional {@code (row, col)}
 * coordinates into byte offsets using {@link MatrixSchema#byteOffset(int, int)} and
 * read or write 32-bit IEEE-754 floating-point values using
 * {@link MatrixSchema#ELEMENT_LAYOUT}.</p>
 *
 * <p>Because memory liveness and coordinate bounds are checked on each operation,
 * callers receive clear exceptions rather than risking invalid native memory access.</p>
 */
public final class MatrixAccessor {

    // Underlying off-heap matrix container holding the schema and memory segment.
    // Kept final so the bound storage reference cannot be swapped after construction.
    private final MatrixStorage storage;

    /**
     * Creates a new accessor bound to the given off-heap matrix storage.
     *
     * @param storage non-null off-heap matrix storage to read from and write to
     * @throws NullPointerException if {@code storage} is {@code null}
     */
    public MatrixAccessor(MatrixStorage storage) {
        // Reject a null MatrixStorage reference immediately at construction time
        // so later calls never fail unexpectedly with a late null dereference.
        this.storage = Objects.requireNonNull(storage, "MatrixStorage must not be null");
    }

    /**
     * Writes a single 32-bit float value into the specified matrix cell.
     *
     * @param row   zero-based row index
     * @param col   zero-based column index
     * @param value float value to store at {@code (row, col)}
     * @throws IndexOutOfBoundsException if {@code row} or {@code col} is out of range
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public void setFloat(int row, int col, float value) {
        // Step 1: Validate row/column indices and compute the byte offset
        // relative to the start of the matrix's off-heap memory segment.
        long offset = storage.schema().byteOffset(row, col);

        // Step 2: Obtain the active MemorySegment (which verifies that the arena
        // is still open) and store the float at the computed byte offset.
        storage.segment().set(MatrixSchema.ELEMENT_LAYOUT, offset, value);
    }

    /**
     * Reads a single 32-bit float value from the specified matrix cell.
     *
     * @param row zero-based row index
     * @param col zero-based column index
     * @return float value stored at {@code (row, col)}
     * @throws IndexOutOfBoundsException if {@code row} or {@code col} is out of range
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public float getFloat(int row, int col) {
        // Step 1: Resolve and validate the exact byte offset for the requested
        // (row, col) position according to the matrix's row-major layout.
        long offset = storage.schema().byteOffset(row, col);

        // Step 2: Access the live MemorySegment and read a 32-bit float using
        // ELEMENT_LAYOUT before returning it to the caller.
        return storage.segment().get(MatrixSchema.ELEMENT_LAYOUT, offset);
    }

    /**
     * Fills every cell in the matrix with the given float value in row-major order.
     *
     * @param value float value to assign to every element in the matrix
     * @throws IllegalStateException if the owning memory arena has already closed
     */
    public void fill(float value) {
        // Cache the matrix dimensions once before entering the nested loops
        // so row and column bounds are readily available for each pass.
        MatrixSchema schema = storage.schema();

        // Outer loop: walk row-by-row starting from index 0 up to schema.rows() - 1.
        for (int r = 0; r < schema.rows(); r++) {
            // Inner loop: walk column-by-column across the current row 'r'
            // from index 0 up to schema.cols() - 1.
            for (int c = 0; c < schema.cols(); c++) {
                // Delegate to setFloat so index validation, offset calculation,
                // and arena liveness checks stay in a single place.
                setFloat(r, c, value);
            }
        }
    }

    /**
     * Resets every cell in the matrix to {@code 0.0f}.
     *
     * @throws IllegalStateException if the owning memory arena has already closed
     */
    public void zero() {
        fill(0.0f);
    }

    /**
     * Fills all columns of the specified row with the given float value.
     *
     * @param row   zero-based row index to populate
     * @param value float value to write across the entire row
     * @throws IndexOutOfBoundsException if {@code row} is outside {@code [0, rows)}
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public void fillRow(int row, float value) {
        MatrixSchema schema = storage.schema();
        for (int c = 0; c < schema.cols(); c++) {
            setFloat(row, c, value);
        }
    }

    /**
     * Writes an entire row of float values into off-heap memory.
     *
     * @param row    zero-based row index to update
     * @param values non-null array whose length must match {@code cols}
     * @throws NullPointerException      if {@code values} is {@code null}
     * @throws IllegalArgumentException  if {@code values.length != cols}
     * @throws IndexOutOfBoundsException if {@code row} is outside {@code [0, rows)}
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public void writeRow(int row, float[] values) {
        Objects.requireNonNull(values, "Row values array must not be null");
        MatrixSchema schema = storage.schema();
        if (values.length != schema.cols()) {
            throw new IllegalArgumentException("Expected " + schema.cols() + " values, got " + values.length);
        }
        for (int c = 0; c < schema.cols(); c++) {
            setFloat(row, c, values[c]);
        }
    }

    /**
     * Reads an entire row from off-heap memory into a new {@code float[]} array.
     *
     * @param row zero-based row index to read
     * @return array containing all column values for the requested row
     * @throws IndexOutOfBoundsException if {@code row} is outside {@code [0, rows)}
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public float[] readRow(int row) {
        MatrixSchema schema = storage.schema();
        float[] result = new float[schema.cols()];
        for (int c = 0; c < schema.cols(); c++) {
            result[c] = getFloat(row, c);
        }
        return result;
    }

    /**
     * Fills all rows of the specified column with the given float value.
     *
     * @param col   zero-based column index to populate
     * @param value float value to write down the entire column
     * @throws IndexOutOfBoundsException if {@code col} is outside {@code [0, cols)}
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public void fillColumn(int col, float value) {
        MatrixSchema schema = storage.schema();
        // Step through every row index while keeping the column coordinate fixed.
        for (int r = 0; r < schema.rows(); r++) {
            setFloat(r, col, value);
        }
    }

    /**
     * Writes an entire column of float values into off-heap memory.
     *
     * @param col    zero-based column index to update
     * @param values non-null array whose length must match {@code rows}
     * @throws NullPointerException      if {@code values} is {@code null}
     * @throws IllegalArgumentException  if {@code values.length != rows}
     * @throws IndexOutOfBoundsException if {@code col} is outside {@code [0, cols)}
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public void writeColumn(int col, float[] values) {
        Objects.requireNonNull(values, "Column values array must not be null");
        MatrixSchema schema = storage.schema();
        if (values.length != schema.rows()) {
            throw new IllegalArgumentException("Expected " + schema.rows() + " values, got " + values.length);
        }
        for (int r = 0; r < schema.rows(); r++) {
            setFloat(r, col, values[r]);
        }
    }

    /**
     * Reads an entire column from off-heap memory into a new {@code float[]} array.
     *
     * @param col zero-based column index to read
     * @return array containing all row values for the requested column
     * @throws IndexOutOfBoundsException if {@code col} is outside {@code [0, cols)}
     * @throws IllegalStateException     if the owning memory arena has already closed
     */
    public float[] readColumn(int col) {
        MatrixSchema schema = storage.schema();
        float[] result = new float[schema.rows()];
        for (int r = 0; r < schema.rows(); r++) {
            result[r] = getFloat(r, col);
        }
        return result;
    }
}