
package com.infotact.panamatrix;

import java.lang.foreign.Arena;
import java.util.Random;

import com.panamamatrix.memory.MatrixSchema;
import com.panamamatrix.memory.MatrixStorage;
import com.panamamatrix.memory.MemoryManager;

public class OffHeapMatrixBenchmark {

    private static final int[] SIZES = {32, 64, 128, 256, 512};

    private static final int WARMUP = 10;
    private static final int ITERATIONS = 20;

    private static final float TOLERANCE = 1e-3f;

    public static void main(String[] args) {

        System.out.println(
                "========== OFF-HEAP SIMD BENCHMARK ==========");

        System.out.println("JDK: "
                + System.getProperty("java.version"));

        System.out.println("OS: "
                + System.getProperty("os.name"));

        System.out.println("Architecture: "
                + System.getProperty("os.arch"));

        System.out.println("Available Processors: "
                + Runtime.getRuntime().availableProcessors());

        System.out.println("Maximum Heap Memory: "
                + Runtime.getRuntime().maxMemory() / (1024 * 1024)
                + " MB");

        System.out.println("Preferred Float Vector Length: "
                + jdk.incubator.vector.FloatVector
                .SPECIES_PREFERRED.length());

        System.out.println("Warmup Iterations: " + WARMUP);
        System.out.println("Measured Iterations: " + ITERATIONS);

        System.out.println();

        System.out.printf(
                "%-12s %-18s %-18s %-12s %-15s%n",
                "Matrix Size",
                "Scalar (ms)",
                "SIMD (ms)",
                "Speedup",
                "Max Error"
        );

        System.out.println(
                "--------------------------------------------------------------------------");

        for (int size : SIZES) {
            runBenchmark(size);
        }

        System.out.println(
                "========== BENCHMARK COMPLETED ==========");
    }

    private static void runBenchmark(int size) {

        try (MemoryManager manager =
                     new MemoryManager(Arena.ofConfined())) {

            MatrixStorage a = manager.allocateMatrix(
                    new MatrixSchema(size, size));

            MatrixStorage b = manager.allocateMatrix(
                    new MatrixSchema(size, size));

            MatrixStorage scalarResult = manager.allocateMatrix(
                    new MatrixSchema(size, size));

            MatrixStorage simdResult = manager.allocateMatrix(
                    new MatrixSchema(size, size));

            // Generate deterministic input matrices
            fillRandom(a, size * 10L + 1);
            fillRandom(b, size * 10L + 2);

            // Warm up both implementations
            for (int i = 0; i < WARMUP; i++) {

                scalarMultiply(a, b, scalarResult);

                OffHeapVectorMatrixMultiplier.multiply(
                        a, b, simdResult);
            }

            // Alternate execution order to reduce order bias
            long scalarTotal = 0;
            long simdTotal = 0;

            for (int i = 0; i < ITERATIONS; i++) {

                if (i % 2 == 0) {

                    long start = System.nanoTime();

                    scalarMultiply(a, b, scalarResult);

                    scalarTotal += System.nanoTime() - start;

                    start = System.nanoTime();

                    OffHeapVectorMatrixMultiplier.multiply(
                            a, b, simdResult);

                    simdTotal += System.nanoTime() - start;

                } else {

                    long start = System.nanoTime();

                    OffHeapVectorMatrixMultiplier.multiply(
                            a, b, simdResult);

                    simdTotal += System.nanoTime() - start;

                    start = System.nanoTime();

                    scalarMultiply(a, b, scalarResult);

                    scalarTotal += System.nanoTime() - start;
                }
            }

            // Average execution time
            double scalarMs =
                    scalarTotal / 1_000_000.0 / ITERATIONS;

            double simdMs =
                    simdTotal / 1_000_000.0 / ITERATIONS;

            double speedup = scalarMs / simdMs;

            // Compare final results
            float maxError = calculateMaxError(
                    scalarResult,
                    simdResult,
                    size);

            System.out.printf(
                    "%-12d %-18.3f %-18.3f %-12.2fx %-15.3e%n",
                    size,
                    scalarMs,
                    simdMs,
                    speedup,
                    maxError
            );

            if (maxError <= TOLERANCE) {

                System.out.println("Accuracy: PASSED");

            } else {

                System.out.println("Accuracy: FAILED");

                throw new AssertionError(
                        "Scalar and SIMD results do not match");
            }

            System.out.println();
        }
    }

    // Scalar reference multiplication using off-heap memory
    private static void scalarMultiply(
            MatrixStorage a,
            MatrixStorage b,
            MatrixStorage result) {

        int rows = a.schema().rows();
        int cols = a.schema().cols();
        int resultCols = b.schema().cols();

        result.accessor().fill(0.0f);

        for (int i = 0; i < rows; i++) {

            for (int k = 0; k < cols; k++) {

                float valueA =
                        a.accessor().getFloat(i, k);

                for (int j = 0; j < resultCols; j++) {

                    float current =
                            result.accessor().getFloat(i, j);

                    float valueB =
                            b.accessor().getFloat(k, j);

                    result.accessor().setFloat(
                            i,
                            j,
                            current + valueA * valueB
                    );
                }
            }
        }
    }

    // Fill off-heap matrix with deterministic random values
    private static void fillRandom(
            MatrixStorage matrix,
            long seed) {

        Random random = new Random(seed);

        for (int i = 0; i < matrix.schema().rows(); i++) {

            for (int j = 0; j < matrix.schema().cols(); j++) {

                matrix.accessor().setFloat(
                        i,
                        j,
                        random.nextFloat()
                );
            }
        }
    }

    // Calculate maximum numerical difference
    private static float calculateMaxError(
            MatrixStorage scalar,
            MatrixStorage simd,
            int size) {

        float maxError = 0.0f;

        for (int i = 0; i < size; i++) {

            for (int j = 0; j < size; j++) {

                float expected =
                        scalar.accessor().getFloat(i, j);

                float actual =
                        simd.accessor().getFloat(i, j);

                float error =
                        Math.abs(expected - actual);

                maxError = Math.max(maxError, error);
            }
        }

        return maxError;
    }
}
