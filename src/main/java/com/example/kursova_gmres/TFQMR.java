package com.example.kursova_gmres;

import java.util.Arrays;

public class TFQMR {
    public static double[] solve(SparseMatrix A, double[] b, int maxIterations, double tol) {
        int n = b.length;
        double[] x = new double[n];
        double[] r = Arrays.copyOf(b, n);
        double[] r_tilde = Arrays.copyOf(r, n);
        double[] q = new double[n];
        double[] p = new double[n];
        double[] v = new double[n];
        double[] s = new double[n];
        double[] u = new double[n];
        double[] t = new double[n];
        double[] d = new double[n];
        double[] y = new double[n];

        double rho_prev = 1;
        double tau_prev = norm(r); // tau0 = ||r0||
        double gamma_prev = 0;

        for (int k = 0; k < maxIterations; k++) {
            double rho = dot(r_tilde, r); // rho_n = <˜r0, r_n>
            if (Math.abs(rho) < tol) {
                break;
            }

            double beta = (rho / rho_prev) * (gamma_prev / tau_prev);

            // u_n = r_n + beta * (u_n - tau_n * v_n)
            for (int i = 0; i < n; i++) {
                u[i] = r[i] + beta * (u[i] - tau_prev * v[i]);
            }

            // p_n = u_n + beta * (q_n + beta * p_n-1)
            for (int i = 0; i < n; i++) {
                p[i] = u[i] + beta * (q[i] + beta * p[i]);
            }

            // v_n = A * p_n
            v = A.multiply(p);

            double sigma = dot(r_tilde, v); // sigma_n = <˜r0, v_n>

            double alpha = rho / sigma;

            // q_n+1 = u_n - alpha * v_n
            for (int i = 0; i < n; i++) {
                q[i] = u[i] - alpha * v[i];
            }

            // t_n = A * q_n+1
            t = A.multiply(q);

            // s_n = r_n - alpha * t_n
            for (int i = 0; i < n; i++) {
                s[i] = r[i] - alpha * t[i];
            }

            // Check for convergence
            if (norm(s) < tol) {
                for (int i = 0; i < n; i++) {
                    x[i] += alpha * y[i];
                }
                break;
            }

            double omega;
            if ((k + 1) % 2 == 0) {
                omega = dot(s, t) / dot(t, t);
            } else {
                omega = dot(s, s) / dot(r_tilde, s);
            }

            double gamma = omega * (1 - Math.pow(omega, 2) / 2);

            double cm;
            if ((k + 1) % 2 == 0) {
                cm = 1 / Math.sqrt(1 + Math.pow(gamma_prev, 2));
            } else {
                cm = 1;
            }

            double tau = tau_prev * gamma * cm;
            double eta = cm * Math.pow(gamma_prev, 2) * alpha;

            for (int i = 0; i < n; i++) {
                if ((k + 1) % 2 == 0) {
                    y[i] = q[i];
                } else {
                    y[i] = u[i];
                }
                d[i] = y[i] + gamma_prev * eta * alpha * d[i];
                x[i] = x[i] + eta * d[i];
            }

            // Update variables for next iteration
            rho_prev = rho;
            tau_prev = tau;
            gamma_prev = gamma;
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

    private static double dot(double[] x, double[] y) {
        double result = 0;
        for (int i = 0; i < x.length; i++) {
            result += x[i] * y[i];
        }
        return result;
    }
}
