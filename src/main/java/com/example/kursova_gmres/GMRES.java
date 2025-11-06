package com.example.kursova_gmres;

import java.util.Arrays;

public class GMRES {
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
        double[] y = new double[maxIterations];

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

            for (int i = 0; i < k; i++) {
                applyGivensRotation(H, g, i, k);
            }

            double[] givens = computeGivens(H[k][k], H[k + 1][k]);
            applyGivensRotation(H, g, givens, k);

            if (Math.abs(g[k + 1]) <= tol) {
                return backSubstitution(H, g, k + 1, V);
            }
        }

        return backSubstitution(H, g, maxIterations, V);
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

    private static void applyGivensRotation(double[][] H, double[] g, double[] givens, int k) {
        double c = givens[0];
        double s = givens[1];

        double temp = c * H[k][k] + s * H[k + 1][k];
        H[k + 1][k] = -s * H[k][k] + c * H[k + 1][k];
        H[k][k] = temp;

        temp = c * g[k] + s * g[k + 1];
        g[k + 1] = -s * g[k] + c * g[k + 1];
        g[k] = temp;
    }

    private static void applyGivensRotation(double[][] H, double[] g, int i, int k) {
        double temp = H[i][k];
        H[i][k] = H[i + 1][k];
        H[i + 1][k] = temp;
        temp = g[i];
        g[i] = g[i + 1];
        g[i + 1] = temp;
    }

    private static double[] computeGivens(double v1, double v2) {
        double r = Math.hypot(v1, v2);
        double c = v1 / r;
        double s = v2 / r;
        return new double[]{c, s};
    }

    private static double[] backSubstitution(double[][] H, double[] g, int k, double[][] V) {
        double[] y = new double[k];
        for (int i = k - 1; i >= 0; i--) {
            y[i] = g[i];
            for (int j = i + 1; j < k; j++) {
                y[i] -= H[i][j] * y[j];
            }
            y[i] /= H[i][i];
        }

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
