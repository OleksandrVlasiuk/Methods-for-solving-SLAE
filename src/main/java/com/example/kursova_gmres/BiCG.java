package com.example.kursova_gmres;

import java.util.Arrays;

public class BiCG {
    public static double[] solve(SparseMatrix A, double[] b, int maxIterations, double tol) {
        int n = b.length;
        double[] x = new double[n];
        double[] r = subtract(b, A.multiply(x));
        double[] rTilde = Arrays.copyOf(r, r.length);
        double rho = dotProduct(rTilde, r);
        double[] p = Arrays.copyOf(r, r.length);
        double[] pTilde = Arrays.copyOf(rTilde, rTilde.length);

        System.out.println("Initial r: " + Arrays.toString(r));
        System.out.println("Initial rTilde: " + Arrays.toString(rTilde));
        System.out.println("Initial rho: " + rho);

        for (int k = 0; k < maxIterations; k++) {
            double[] Ap = A.multiply(p);
            double alpha = rho / dotProduct(pTilde, Ap);
            x = add(x, scale(alpha, p));
            r = subtract(r, scale(alpha, Ap));

            System.out.println("Iteration " + k + ":");
            System.out.println("alpha = " + alpha);
            System.out.println("rho = " + rho);
            System.out.println("x = " + Arrays.toString(x));
            System.out.println("r = " + Arrays.toString(r));
            System.out.println("norm(r) = " + norm(r));

            if (norm(r) < tol) {
                return x;
            }

            double[] ATildepTilde = A.transposeMultiply(pTilde);
            double[] rTildeNew = subtract(rTilde, scale(alpha, ATildepTilde));
            double rhoNew = dotProduct(rTildeNew, r);

            double beta = rhoNew / rho;
            p = add(r, scale(beta, p));
            pTilde = add(rTildeNew, scale(beta, pTilde));

            rTilde = rTildeNew;
            rho = rhoNew;

            System.out.println("beta = " + beta);
            System.out.println("rTilde = " + Arrays.toString(rTilde));
        }

        return x;
    }

    private static double[] subtract(double[] a, double[] b) {
        double[] result = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] - b[i];
        }
        return result;
    }

    private static double[] add(double[] a, double[] b) {
        double[] result = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] + b[i];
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
}
