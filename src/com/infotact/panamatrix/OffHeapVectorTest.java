
package com.infotact.panamatrix;

import java.lang.foreign.Arena;

import com.panamamatrix.memory.MatrixSchema;
import com.panamamatrix.memory.MatrixStorage;
import com.panamamatrix.memory.MemoryManager;

public class OffHeapVectorTest {

    public static void main(String[] args) {

        int rowsA = 3;
        int colsA = 5;
        int colsB = 3;

        float[] a = {
                1, 2, 3, 4, 5,
                2, 3, 4, 5, 6,
                3, 4, 5, 6, 7
        };

        float[] b = {
                1, 2, 3,
                4, 5, 6,
                7, 8, 9,
                1, 2, 1,
                3, 2, 1
        };

        float[] expected = new float[rowsA * colsB];

        // Scalar reference calculation
        for (int i = 0; i < rowsA; i++) {
            for (int k = 0; k < colsA; k++) {
                for (int j = 0; j < colsB; j++) {
                    expected[i * colsB + j] +=
                            a[i * colsA + k] * b[k * colsB + j];
                }
            }
        }

        // MemoryManager owns and closes the Arena
        try (MemoryManager manager =
                     new MemoryManager(Arena.ofConfined())) {

            MatrixStorage matrixA = manager.allocateMatrix(
                    new MatrixSchema(rowsA, colsA));

            MatrixStorage matrixB = manager.allocateMatrix(
                    new MatrixSchema(colsA, colsB));

            MatrixStorage result = manager.allocateMatrix(
                    new MatrixSchema(rowsA, colsB));

            // Copy matrix A into off-heap memory
            for (int i = 0; i < rowsA; i++) {
                for (int j = 0; j < colsA; j++) {
                    matrixA.accessor().setFloat(
                            i, j, a[i * colsA + j]);
                }
            }

            // Copy matrix B into off-heap memory
            for (int i = 0; i < colsA; i++) {
                for (int j = 0; j < colsB; j++) {
                    matrixB.accessor().setFloat(
                            i, j, b[i * colsB + j]);
                }
            }

            // Execute off-heap SIMD multiplication
            OffHeapVectorMatrixMultiplier.multiply(
                    matrixA, matrixB, result);

            // Compare SIMD output with scalar reference
            float maxError = 0.0f;

            for (int i = 0; i < rowsA; i++) {
                for (int j = 0; j < colsB; j++) {

                    float actual =
                            result.accessor().getFloat(i, j);

                    float error = Math.abs(
                            expected[i * colsB + j] - actual);

                    maxError = Math.max(maxError, error);
                }
            }

            // Display test information
            System.out.println(
                    "========== OFF-HEAP SIMD TEST ==========");

            System.out.println(
                    "JDK: " + System.getProperty("java.version"));

            System.out.println(
                    "OS: " + System.getProperty("os.name"));

            System.out.println(
                    "Architecture: "
                            + System.getProperty("os.arch"));

            System.out.println(
                    "Matrix A: " + rowsA + " x " + colsA);

            System.out.println(
                    "Matrix B: " + colsA + " x " + colsB);

            System.out.println(
                    "Vector Length: "
                            + jdk.incubator.vector.FloatVector
                            .SPECIES_PREFERRED.length());

            System.out.println(
                    "Maximum Error: " + maxError);

            System.out.println("\nResult Matrix:");

            for (int i = 0; i < rowsA; i++) {
                for (int j = 0; j < colsB; j++) {
                    System.out.print(
                            result.accessor().getFloat(i, j) + "\t");
                }
                System.out.println();
            }

            if (maxError <= 1e-5f) {
                System.out.println(
                        "\nOFF-HEAP SIMD TEST: PASSED");
            } else {
                System.out.println(
                        "\nOFF-HEAP SIMD TEST: FAILED");
                throw new AssertionError(
                        "SIMD result does not match scalar result");
            }

            System.out.println(
                    "Allocated Bytes: "
                            + manager.currentAllocatedBytes());

        } // Arena automatically closes through MemoryManager

        System.out.println("Memory Cleanup: PASSED");
    }
}
