package com.infotact.panamatrix;

import jdk.incubator.vector.DoubleVector;
import jdk.incubator.vector.VectorSpecies;

public final class VectorMatrixMultiplier {

    private static final VectorSpecies<Double> SPECIES =
            DoubleVector.SPECIES_PREFERRED;

    private VectorMatrixMultiplier() {
    }

    public static double[] multiply(
            double[] matrixA,
            double[] matrixB,
            int rowsA,
            int colsA,
            int colsB) {

        validateInputs(matrixA, matrixB, rowsA, colsA, colsB);

        double[] result = new double[rowsA * colsB];

        int vectorLength = SPECIES.length();

        for (int i = 0; i < rowsA; i++) {

            for (int k = 0; k < colsA; k++) {

                double valueA = matrixA[i * colsA + k];

                DoubleVector vectorA =
                        DoubleVector.broadcast(SPECIES, valueA);

                int j = 0;

                for (; j <= colsB - vectorLength; j += vectorLength) {

                    int resultIndex = i * colsB + j;
                    int matrixBIndex = k * colsB + j;

                    DoubleVector vectorB =
                            DoubleVector.fromArray(
                                    SPECIES, matrixB, matrixBIndex);

                    DoubleVector vectorResult =
                            DoubleVector.fromArray(
                                    SPECIES, result, resultIndex);

                    vectorResult = vectorResult.add(
                            vectorA.mul(vectorB));

                    vectorResult.intoArray(result, resultIndex);
                }

                for (; j < colsB; j++) {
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

        if (matrixA.length != Math.multiplyExact(rowsA, colsA)
                || matrixB.length != Math.multiplyExact(colsA, colsB)) {
            throw new IllegalArgumentException(
                    "Invalid matrix dimensions");
        }

        Math.multiplyExact(rowsA, colsB);
    }
}
