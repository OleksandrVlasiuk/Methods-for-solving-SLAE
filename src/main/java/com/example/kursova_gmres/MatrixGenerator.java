package com.example.kursova_gmres;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class MatrixGenerator {

    public static void generateSparseMatrixCSR(int size, double sparsity) {
        double[][] matrix = new double[size][size];
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (random.nextDouble() < sparsity) {
                    matrix[i][j] = random.nextDouble();
                } else {
                    matrix[i][j] = 0.0;
                }
            }
        }

        double[] aelem = new double[size * size];
        int[] jptr = new int[size * size];
        int[] iptr = new int[size + 1];

        int k = 0;
        iptr[0] = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (matrix[i][j] != 0.0) {
                    aelem[k] = matrix[i][j];
                    jptr[k] = j;
                    k++;
                }
            }
            iptr[i + 1] = k;
        }

        try (FileWriter writer = new FileWriter("src/aelem.txt")) {
            for (double elem : aelem) {
                writer.write(Double.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter writer = new FileWriter("src/jptr.txt")) {
            for (int elem : jptr) {
                writer.write(Integer.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter writer = new FileWriter("src/iptr.txt")) {
            for (int elem : iptr) {
                writer.write(Integer.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (size <= 40) {
            String filename2 = "src/full_matrix.txt";
            try (FileWriter writer = new FileWriter(filename2)) {
                for (int i = 0; i < matrix.length; i++) {
                    for (int j = 0; j < matrix[i].length; j++) {
                        writer.write(matrix[i][j] + " ");
                    }
                    writer.write("\n");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static double[] generateVector(int size) {
        double[] vector = new double[size];
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            vector[i] = random.nextDouble();
        }

        String filename = "src/vector_b.txt";
        try (FileWriter writer = new FileWriter(filename)) {
            for (double value : vector) {
                writer.write(Double.toString(value) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return vector;
    }

    public static void generateSparseMatrixCSIR(int size, double sparsity) {
        double[][] matrix = new double[size][size];
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (random.nextDouble() < sparsity) {
                    matrix[i][j] = random.nextDouble();
                } else {
                    matrix[i][j] = 0.0;
                }
            }
        }

        double[] adiag = new double[size];
        double[] altr = new double[size * (size - 1) / 2];
        double[] autr = new double[size * (size - 1) / 2];

        int[] jptr = new int[size * size];
        int[] iptr = new int[size + 1];

        int k = 0;
        iptr[0] = 0;
        for (int j = 0; j < size; j++) {
            for (int i = 0; i < size; i++) {
                if (matrix[i][j] != 0.0) {
                    if (i == j) {
                        adiag[j] = matrix[i][j];
                    } else if (i > j) {
                        altr[k] = matrix[i][j];
                        autr[k] = matrix[j][i];
                        jptr[k] = i;
                        k++;
                    }
                }
            }
            iptr[j + 1] = k;
        }

        try (FileWriter writer = new FileWriter("src/adiag.txt")) {
            for (double elem : adiag) {
                writer.write(Double.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter writer = new FileWriter("src/altr.txt")) {
            for (double elem : altr) {
                writer.write(Double.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter writer = new FileWriter("src/autr.txt")) {
            for (double elem : autr) {
                writer.write(Double.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter writer = new FileWriter("src/jptr.txt")) {
            for (int elem : jptr) {
                writer.write(Integer.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (FileWriter writer = new FileWriter("src/iptr.txt")) {
            for (int elem : iptr) {
                writer.write(Integer.toString(elem) + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (size <= 40) {
            String filename2 = "src/full_matrix.txt";
            try (FileWriter writer = new FileWriter(filename2)) {
                for (int i = 0; i < matrix.length; i++) {
                    for (int j = 0; j < matrix[i].length; j++) {
                        writer.write(matrix[i][j] + " ");
                    }
                    writer.write("\n");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }



    public static void main(String[] args) {
        int size = 10;
        double sparsity = 0.8;

        //generateSparseMatrixCSR(size, sparsity);
        //System.out.println("Розріджена матриця збережена у файлах src/aelem.txt, src/jptr.txt, src/iptr.txt");


        generateSparseMatrixCSIR(size, sparsity);
        System.out.println("Розріджена матриця збережена у файлах src/adiag.txt, src/altr.txt, src/autr.txt, src/jptr.txt, src/iptr.txt");
    }
}
