package com.infotact.panamatrix;

public final class ScalarMatrixMultiplier {

    private ScalarMatrixMultiplier() {
        // Utility class - prevent object creation
    }

    /**
     * Performs matrix multiplication using scalar processing.
     *
     * A: rowsA x colsA
     * B: colsA x colsB
     * C: rowsA x colsB
     *
     * Matrices are stored in row-major order.
     */
    public static double[] multiply(
            double[] matrixA,
            double[] matrixB,
            int rowsA,
            int colsA,
            int colsB) {

        validateInputs(matrixA, matrixB, rowsA, colsA, colsB);

        double[] result = new double[rowsA * colsB];

        for (int i = 0; i < rowsA; i++) {

            for (int k = 0; k < colsA; k++) {

                double valueA = matrixA[i * colsA + k];

                for (int j = 0; j < colsB; j++) {

                    result[i * colsB + j] +=
                            valueA * matrixB[k * colsB + j];
                }
            }
        }

        return result;
    }

    private static void validateInputs(
            double[] matrixA,
            double[] matrixB,
            int rowsA,
            int colsA,
            int colsB) {

        if (matrixA == null || matrixB == null) {
            throw new IllegalArgumentException(
                    "Input matrices cannot be null");
        }

        if (rowsA <= 0 || colsA <= 0 || colsB <= 0) {
            throw new IllegalArgumentException(
                    "Matrix dimensions must be positive");
        }

        int expectedA = Math.multiplyExact(rowsA, colsA);
        int expectedB = Math.multiplyExact(colsA, colsB);

        if (matrixA.length != expectedA ||
                matrixB.length != expectedB) {
            throw new IllegalArgumentException(
                    "Invalid matrix dimensions");
        }

        Math.multiplyExact(rowsA, colsB);
    }
}
