
package com.infotact.panamatrix;

import jdk.incubator.vector.DoubleVector;

import java.util.Random;

public class MatrixBenchmark {

    private static final int[] SIZES = {128, 256, 512, 1024};

    private static final int WARMUP_ITERATIONS = 2;
    private static final int BENCHMARK_ITERATIONS = 5;

    private static final double TOLERANCE = 1e-9;

    private static volatile double resultCheck;

    public static void main(String[] args) {

        System.out.println("========== PANAMAMATRIX SIMD BENCHMARK ==========");

        System.out.println("JDK: " + System.getProperty("java.version"));
        System.out.println("OS: " + System.getProperty("os.name"));
        System.out.println("Architecture: " + System.getProperty("os.arch"));
        System.out.println("Preferred Vector Length: "
                + DoubleVector.SPECIES_PREFERRED.length());

        testTailHandling();

        System.out.println("\n========== PERFORMANCE RESULTS ==========");

        System.out.printf(
                "%-12s %-16s %-16s %-14s %-14s%n",
                "Matrix Size",
                "Scalar (ms)",
                "SIMD (ms)",
                "Speedup",
                "Max Error"
        );

        for (int size : SIZES) {

            double[] matrixA = generateMatrix(size * size);
            double[] matrixB = generateMatrix(size * size);

            // Warmup
            for (int i = 0; i < WARMUP_ITERATIONS; i++) {
                ScalarMatrixMultiplier.multiply(
                        matrixA, matrixB, size, size, size
                );

                VectorMatrixMultiplier.multiply(
                        matrixA, matrixB, size, size, size
                );
            }

            double scalarTime = benchmarkScalar(
                    matrixA, matrixB, size
            );

            double simdTime = benchmarkSIMD(
                    matrixA, matrixB, size
            );

            double[] scalarResult =
                    ScalarMatrixMultiplier.multiply(
                            matrixA, matrixB, size, size, size
                    );

            double[] simdResult =
                    VectorMatrixMultiplier.multiply(
                            matrixA, matrixB, size, size, size
                    );

            double maxError = calculateMaxError(
                    scalarResult, simdResult
            );

            double speedup = scalarTime / simdTime;

            System.out.printf(
                    "%-12d %-16.3f %-16.3f %-14.2fx %-14.3e%n",
                    size,
                    scalarTime,
                    simdTime,
                    speedup,
                    maxError
            );

            if (maxError <= TOLERANCE) {
                System.out.println("Accuracy: PASSED");
            } else {
                System.out.println("Accuracy: FAILED");
            }
        }

        System.out.println("============================================");
    }

    private static void testTailHandling() {

        System.out.println("\n========== TAIL VALIDATION ==========");

        int rows = 8;
        int shared = 8;

        // One extra element beyond the preferred vector width
        int cols = DoubleVector.SPECIES_PREFERRED.length() + 1;

        double[] matrixA = generateMatrix(rows * shared);
        double[] matrixB = generateMatrix(shared * cols);

        double[] scalarResult =
                ScalarMatrixMultiplier.multiply(
                        matrixA, matrixB, rows, shared, cols
                );

        double[] simdResult =
                VectorMatrixMultiplier.multiply(
                        matrixA, matrixB, rows, shared, cols
                );

        double maxError = calculateMaxError(
                scalarResult, simdResult
        );

        System.out.println("Matrix A: " + rows + " x " + shared);
        System.out.println("Matrix B: " + shared + " x " + cols);
        System.out.println("Preferred Vector Length: "
                + DoubleVector.SPECIES_PREFERRED.length());
        System.out.println("Maximum Numerical Error: " + maxError);

        if (maxError <= TOLERANCE) {
            System.out.println("Tail Validation: PASSED");
        } else {
            System.out.println("Tail Validation: FAILED");
        }

        System.out.println("=====================================");
    }

    private static double[] generateMatrix(int length) {

        Random random = new Random(42 + length);

        double[] matrix = new double[length];

        for (int i = 0; i < length; i++) {
            matrix[i] = random.nextDouble() * 10.0;
        }

        return matrix;
    }

    private static double benchmarkScalar(
            double[] matrixA,
            double[] matrixB,
            int size) {

        long start = System.nanoTime();

        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {

            double[] result =
                    ScalarMatrixMultiplier.multiply(
                            matrixA, matrixB, size, size, size
                    );

            resultCheck = result[0];
        }

        long end = System.nanoTime();

        return (end - start) / 1_000_000.0
                / BENCHMARK_ITERATIONS;
    }

    private static double benchmarkSIMD(
            double[] matrixA,
            double[] matrixB,
            int size) {

        long start = System.nanoTime();

        for (int i = 0; i < BENCHMARK_ITERATIONS; i++) {

            double[] result =
                    VectorMatrixMultiplier.multiply(
                            matrixA, matrixB, size, size, size
                    );

            resultCheck = result[0];
        }

        long end = System.nanoTime();

        return (end - start) / 1_000_000.0
                / BENCHMARK_ITERATIONS;
    }

    private static double calculateMaxError(
            double[] scalarResult,
            double[] simdResult) {

        if (scalarResult.length != simdResult.length) {
            throw new IllegalArgumentException(
                    "Result dimensions do not match"
            );
        }

        double maxError = 0.0;

        for (int i = 0; i < scalarResult.length; i++) {

            double error = Math.abs(
                    scalarResult[i] - simdResult[i]
            );

            if (error > maxError) {
                maxError = error;
            }
        }

        return maxError;
    }
}
