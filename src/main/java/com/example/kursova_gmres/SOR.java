package com.example.kursova_gmres;

import java.util.Arrays;


    public class SOR {

        public static double[] solve(SparseMatrix A, double[] b, int maxIterations, double tol) {
            int n = b.length;
            double[] x = new double[n];
            double omega = 1.2;

            for (int k = 0; k < maxIterations; k++) {
                double[] xPrev = Arrays.copyOf(x, n); // Копіюємо на початку ітерації
                for (int i = 0; i < n; i++) {
                    double sigma = 0.0;
                    for (int j = 0; j < n; j++) {
                        if (j != i) {
                            sigma += A.get(i, j) * x[j]; // Використовуємо поточне значення x[j]
                        }
                    }
                    double diag = A.getDiagonal(i);
                    if (diag == 0) {
                        throw new ArithmeticException("Zero diagonal element found at row " + i);
                    }
                    x[i] = (1 - omega) * x[i] + (omega / diag) * (b[i] - sigma);
                    if (Double.isNaN(x[i])) {
                        throw new ArithmeticException("NaN encountered in computation at iteration " + k + ", index " + i);
                    }
                }

                if (norm(subtract(x, xPrev)) < tol) {
                    return x;
                }
            }

            return x;
        }

        private static double norm(double[] x) {
            double sum = 0.0;
            for (double v : x) {
                sum += v * v;
            }
            return Math.sqrt(sum);
        }

        private static double[] subtract(double[] a, double[] b) {
            int n = a.length;
            double[] result = new double[n];
            for (int i = 0; i < n; i++) {
                result[i] = a[i] - b[i];
            }
            return result;
        }

        public static void main(String[] args) {
            double[] aelem = {4, -1, -1, 4, -1, -1, 4}; // Ненульові елементи матриці
            int[] jptr = {0, 1, 2, 0, 2, 1, 2}; // Індекси стовпців ненульових елементів
            int[] iptr = {0, 2, 4, 7}; // Початкові позиції ненульових елементів для кожного рядка

            // Очікувана матриця:
            // [ 4, -1, -1 ]
            // [ -1, 4, -1 ]
            // [ -1, -1, 4 ]

            SparseMatrix A = new CSRMatrix(aelem, jptr, iptr);
            double[] b = {15, 10, 10};
            int maxIterations = 100;
            double tol = 1e-6;

            try {
                double[] solution = SOR.solve(A, b, maxIterations, tol);
                System.out.println("Solution: " + Arrays.toString(solution));
            } catch (ArithmeticException e) {
                System.err.println(e.getMessage());
            }
        }

    }
