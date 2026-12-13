package com.panamamatrix.memory;

import java.util.Objects;

public final class MatrixAccessor {
    private final MatrixStorage storage;

    public MatrixAccessor(MatrixStorage storage) {
        this.storage = Objects.requireNonNull(storage, "MatrixStorage must not be null");
    }

    public void setFloat(int row, int col, float value) {
        long offset = storage.schema().byteOffset(row, col);
        storage.segment().set(MatrixSchema.ELEMENT_LAYOUT, offset, value);
    }

    public float getFloat(int row, int col) {
        long offset = storage.schema().byteOffset(row, col);
        return storage.segment().get(MatrixSchema.ELEMENT_LAYOUT, offset);
    }

    public void fill(float value) {
        MatrixSchema schema = storage.schema();
        for (int r = 0; r < schema.rows(); r++) {
            for (int c = 0; c < schema.cols(); c++) {
                setFloat(r, c, value);
            }
        }
    }
}