package com.example.kursova_gmres;

import java.util.Arrays;

public interface SparseMatrix {
    double[] multiply(double[] vector);

    double[] transposeMultiply(double[] vector);

    double[] getAelem();
    int[] getJptr();
    int[] getIptr();
    double[] getAdiag();
    double[] getAltr();
    double[] getAutr();
    double get(int i, int j);
    double getDiagonal(int i);
}

class CSRMatrix implements SparseMatrix {
    private double[] aelem;
    private int[] jptr;
    private int[] iptr;

    public CSRMatrix(double[] aelem, int[] jptr, int[] iptr) {
        this.aelem = aelem;
        this.jptr = jptr;
        this.iptr = iptr;
    }

    @Override
    public double[] multiply(double[] vector) {
        int n = iptr.length - 1;
        double[] result = new double[n];

        for (int i = 0; i < n; i++) {
            double sum = 0;
            for (int k = iptr[i]; k < iptr[i + 1]; k++) {
                sum += aelem[k] * vector[jptr[k]];
            }
            result[i] = sum;
        }

        System.out.println("multiply result: " + Arrays.toString(result));
        return result;
    }

    @Override
    public double[] transposeMultiply(double[] vector) {
        int n = iptr.length - 1;
        double[] result = new double[n];

        for (int i = 0; i < n; i++) {
            result[i] = vector[i] * aelem[iptr[i]];
        }

        for (int i = 0; i < n; i++) {
            for (int k = iptr[i] + 1; k < iptr[i + 1]; k++) {
                result[jptr[k]] += vector[i] * aelem[k];
                result[i] += vector[jptr[k]] * aelem[k];
            }
        }

        System.out.println("transposeMultiply result: " + Arrays.toString(result));
        return result;
    }

    @Override
    public double[] getAelem() {
        return aelem;
    }

    @Override
    public int[] getJptr() {
        return jptr;
    }

    @Override
    public int[] getIptr() {
        return iptr;
    }

    @Override
    public double[] getAdiag() {
        throw new UnsupportedOperationException("CSRMatrix does not support getAdiag()");
    }

    @Override
    public double[] getAltr() {
        throw new UnsupportedOperationException("CSRMatrix does not support getAltr()");
    }

    @Override
    public double[] getAutr() {
        throw new UnsupportedOperationException("CSRMatrix does not support getAutr()");
    }

    @Override
    public double get(int i, int j) {
        for (int k = iptr[i]; k < iptr[i + 1]; k++) {
            if (jptr[k] == j) {
                return aelem[k];
            }
        }
        return 0.0; // Якщо елемент відсутній, повертаємо 0
    }

    @Override
    public double getDiagonal(int i) {
        for (int k = iptr[i]; k < iptr[i + 1]; k++) {
            if (jptr[k] == i) {
                return aelem[k];
            }
        }
        return 0.0;
    }

}

class CSIRMatrix implements SparseMatrix {
    private double[] adiag;
    private double[] altr;
    private double[] autr;
    private int[] jptr;
    private int[] iptr;

    public CSIRMatrix(double[] adiag, double[] altr, double[] autr, int[] jptr, int[] iptr) {
        this.adiag = adiag;
        this.altr = altr;
        this.autr = autr;
        this.jptr = jptr;
        this.iptr = iptr;
    }

    @Override
    public double[] multiply(double[] vector) {
        int n = iptr.length - 1;
        double[] result = new double[n];

        for (int i = 0; i < n; i++) {
            result[i] = vector[i] * adiag[i];
        }

        for (int i = 0; i < n; i++) {
            for (int j = iptr[i]; j < iptr[i + 1]; j++) {
                result[i] += vector[jptr[j]] * altr[j];
                result[jptr[j]] += vector[i] * autr[j];
            }
        }

        System.out.println("multiply result: " + Arrays.toString(result));
        return result;
    }

    @Override
    public double[] transposeMultiply(double[] vector) {
        int n = iptr.length - 1;
        double[] result = new double[n];

        for (int i = 0; i < n; i++) {
            result[i] = vector[i] * adiag[i];
        }

        for (int i = 0; i < n; i++) {
            for (int j = iptr[i]; j < iptr[i + 1]; j++) {
                result[jptr[j]] += vector[i] * altr[j];
                result[i] += vector[jptr[j]] * autr[j];
            }
        }

        System.out.println("transposeMultiply result: " + Arrays.toString(result));
        return result;
    }



    @Override
    public double[] getAdiag() {
        return adiag;
    }

    @Override
    public double[] getAltr() {
        return altr;
    }

    @Override
    public double[] getAutr() {
        return autr;
    }

    @Override
    public int[] getJptr() {
        return jptr;
    }

    @Override
    public int[] getIptr() {
        return iptr;
    }

    @Override
    public double[] getAelem() {
        throw new UnsupportedOperationException("CSCMatrix does not support getAelem()");
    }

    @Override
    public double get(int i, int j) {
        if (i == j) {
            return adiag[i];
        }
        for (int k = iptr[i]; k < iptr[i + 1]; k++) {
            if (jptr[k] == j) {
                return altr[k];
            }
        }
        for (int k = iptr[j]; k < iptr[j + 1]; k++) {
            if (jptr[k] == i) {
                return autr[k];
            }
        }
        return 0.0; // Якщо елемент відсутній, повертаємо 0
    }

    @Override
    public double getDiagonal(int i) {
        return adiag[i];
    }

}
