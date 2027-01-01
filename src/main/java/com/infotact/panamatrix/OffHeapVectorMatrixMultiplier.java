
package com.infotact.panamatrix;

import com.panamamatrix.memory.MatrixSchema;
import com.panamamatrix.memory.MatrixStorage;

import java.lang.foreign.MemorySegment;
import java.nio.ByteOrder;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorSpecies;

public final class OffHeapVectorMatrixMultiplier {

    private static final VectorSpecies<Float> SPECIES =
            FloatVector.SPECIES_PREFERRED;

    private static final int VECTOR_LENGTH = SPECIES.length();

    private static final long ELEMENT_BYTES = Float.BYTES;

    private static final ByteOrder BYTE_ORDER =
            ByteOrder.nativeOrder();

    private OffHeapVectorMatrixMultiplier() {
    }

    public static void multiply(
            MatrixStorage matrixA,
            MatrixStorage matrixB,
            MatrixStorage result) {

        if (matrixA == null || matrixB == null || result == null) {
            throw new IllegalArgumentException(
                    "Matrices cannot be null");
        }

        MatrixSchema schemaA = matrixA.schema();
        MatrixSchema schemaB = matrixB.schema();
        MatrixSchema schemaC = result.schema();

        int rowsA = schemaA.rows();
        int colsA = schemaA.cols();
        int rowsB = schemaB.rows();
        int colsB = schemaB.cols();

        if (colsA != rowsB) {
            throw new IllegalArgumentException(
                    "Incompatible matrix dimensions");
        }

        if (schemaC.rows() != rowsA || schemaC.cols() != colsB) {
            throw new IllegalArgumentException(
                    "Incorrect result matrix dimensions");
        }

        if (!matrixA.isActive()
                || !matrixB.isActive()
                || !result.isActive()) {
            throw new IllegalStateException(
                    "Matrix memory is not active");
        }

        MemorySegment segmentA = matrixA.segment();
        MemorySegment segmentB = matrixB.segment();
        MemorySegment segmentC = result.segment();

        result.accessor().fill(0.0f);

        for (int i = 0; i < rowsA; i++) {

            for (int k = 0; k < colsA; k++) {

                float valueA = matrixA.accessor().getFloat(i, k);

                FloatVector vectorA =
                        FloatVector.broadcast(SPECIES, valueA);

                int j = 0;

                // Direct SIMD processing from off-heap memory
                for (; j <= colsB - VECTOR_LENGTH;
                     j += VECTOR_LENGTH) {

                    long offsetB =
                            ((long) k * colsB + j) * ELEMENT_BYTES;

                    long offsetC =
                            ((long) i * colsB + j) * ELEMENT_BYTES;

                    FloatVector vectorB =
                            FloatVector.fromMemorySegment(
                                    SPECIES,
                                    segmentB,
                                    offsetB,
                                    BYTE_ORDER);

                    FloatVector vectorC =
                            FloatVector.fromMemorySegment(
                                    SPECIES,
                                    segmentC,
                                    offsetC,
                                    BYTE_ORDER);

                    vectorC = vectorC.add(
                            vectorA.mul(vectorB));

                    vectorC.intoMemorySegment(
                            segmentC,
                            offsetC,
                            BYTE_ORDER);
                }

                // Scalar tail for remaining columns
                for (; j < colsB; j++) {

                    float current =
                            result.accessor().getFloat(i, j);

                    float valueB =
                            matrixB.accessor().getFloat(k, j);

                    result.accessor().setFloat(
                            i,
                            j,
                            current + valueA * valueB);
                }
            }
        }
    }
}
