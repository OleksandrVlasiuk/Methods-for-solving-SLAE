package com.example.kursova_gmres;

import java.util.Arrays;

public class FOM {
    public static double[] solve(SparseMatrix A, double[] b, int maxIterations, double tol) {
        int n = b.length;
        double[] x = new double[n];
        double[] r = subtract(b, A.multiply(x));
        double beta = norm(r);

        if (beta <= tol) {
            return x;
        }

        double[][] V = new double[maxIterations + 1][n];
        double[][] H = new double[maxIterations + 1][maxIterations];
        double[] g = new double[maxIterations + 1];

        V[0] = scale(1.0 / beta, r);
        g[0] = beta;

        for (int k = 0; k < maxIterations; k++) {
            double[] w = A.multiply(V[k]);
            for (int j = 0; j <= k; j++) {
                H[j][k] = dotProduct(w, V[j]);
                w = subtract(w, scale(H[j][k], V[j]));
            }
            H[k + 1][k] = norm(w);

            if (H[k + 1][k] != 0.0) {
                V[k + 1] = scale(1.0 / H[k + 1][k], w);
            }

            // Compute the QR factorization of H and solve for y
            double[] y = leastSquaresSolve(H, g, k + 1);

            // Calculate the residual
            double residual = computeResidual(H, g, y, k + 1);
            if (residual <= tol) {
                return constructSolution(V, y, k + 1);
            }
        }

        double[] y = leastSquaresSolve(H, g, maxIterations);
        return constructSolution(V, y, maxIterations);
    }

    private static double[] subtract(double[] a, double[] b) {
        double[] result = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] - b[i];
        }
        return result;
    }

    private static double norm(double[] v) {
        return Math.sqrt(dotProduct(v, v));
    }

    private static double dotProduct(double[] a, double[] b) {
        double result = 0.0;
        for (int i = 0; i < a.length; i++) {
            result += a[i] * b[i];
        }
        return result;
    }

    private static double[] scale(double scalar, double[] v) {
        double[] result = new double[v.length];
        for (int i = 0; i < v.length; i++) {
            result[i] = scalar * v[i];
        }
        return result;
    }

    private static double[] leastSquaresSolve(double[][] H, double[] g, int k) {
        double[][] R = new double[k][k];
        double[] Qtg = new double[k];
        double[] y = new double[k];

        // QR decomposition using Givens rotations
        for (int i = 0; i < k; i++) {
            for (int j = i + 1; j < k; j++) {
                double[] givens = computeGivens(H[i][i], H[j][i]);
                applyGivensRotation(H, givens, i, j, k);
                applyGivensRotationToG(Qtg, g, givens, i, j);
            }
        }

        // Copy the upper triangular part of H into R
        for (int i = 0; i < k; i++) {
            for (int j = i; j < k; j++) {
                R[i][j] = H[i][j];
            }
            Qtg[i] = g[i];
        }

        // Solve R * y = Q^T * g using back substitution
        for (int i = k - 1; i >= 0; i--) {
            y[i] = Qtg[i];
            for (int j = i + 1; j < k; j++) {
                y[i] -= R[i][j] * y[j];
            }
            y[i] /= R[i][i];
        }

        return y;
    }

    private static double[] computeGivens(double a, double b) {
        double r = Math.hypot(a, b);
        double c = a / r;
        double s = -b / r;
        return new double[]{c, s};
    }

    private static void applyGivensRotation(double[][] H, double[] givens, int i, int j, int k) {
        double c = givens[0];
        double s = givens[1];

        for (int n = 0; n < k; n++) {
            double temp = c * H[i][n] + s * H[j][n];
            H[j][n] = -s * H[i][n] + c * H[j][n];
            H[i][n] = temp;
        }
    }

    private static void applyGivensRotationToG(double[] Qtg, double[] g, double[] givens, int i, int j) {
        double c = givens[0];
        double s = givens[1];

        double temp = c * g[i] + s * g[j];
        g[j] = -s * g[i] + c * g[j];
        g[i] = temp;
    }

    private static double computeResidual(double[][] H, double[] g, double[] y, int k) {
        double[] r = Arrays.copyOf(g, k + 1);
        for (int i = 0; i < k; i++) {
            for (int j = 0; j <= i; j++) {
                r[j] -= H[j][i] * y[i];
            }
        }
        return norm(r);
    }

    private static double[] constructSolution(double[][] V, double[] y, int k) {
        double[] result = new double[V[0].length];
        Arrays.fill(result, 0.0);

        for (int i = 0; i < k; i++) {
            for (int j = 0; j < result.length; j++) {
                result[j] += y[i] * V[i][j];
            }
        }

        return result;
    }
}
