package com.example.kursova_gmres;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class SparseMatrixReader {

    public static CSRMatrix readSparseMatrixCSR(String aelemFile, String jptrFile, String iptrFile) throws IOException {
        double[] aelem = readDoubleArray(aelemFile);
        int[] jptr = readIntArray(jptrFile);
        int[] iptr = readIntArray(iptrFile);

        return new CSRMatrix(aelem, jptr, iptr);
    }

    public static CSIRMatrix readSparseMatrixCSIR(String adiagFile, String altrFile, String autrFile, String jptrFile, String iptrFile) throws IOException {
        double[] adiag = readDoubleArray(adiagFile);
        double[] altr = readDoubleArray(altrFile);
        double[] autr = readDoubleArray(autrFile);
        int[] jptr = readIntArray(jptrFile);
        int[] iptr = readIntArray(iptrFile);

        return new CSIRMatrix(adiag, altr, autr, jptr, iptr);
    }

    private static double[] readDoubleArray(String filename) throws IOException {
        ArrayList<Double> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(Double.parseDouble(line.trim()));
            }
        }
        double[] array = new double[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }

    private static int[] readIntArray(String filename) throws IOException {
        ArrayList<Integer> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(Integer.parseInt(line.trim()));
            }
        }
        int[] array = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }
}
