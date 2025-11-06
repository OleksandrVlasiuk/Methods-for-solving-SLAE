package com.example.kursova_gmres;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class TestApplication extends Application {

    private boolean useCSR = true; // Вибір між CSR та CSC
    private String currentMethod = "GMRES"; // Поточний метод

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle(currentMethod);

        // Встановлення іконки
        primaryStage.getIcons().add(new Image("file:src/icons/icon_main.png"));

        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(10));
        mainLayout.setAlignment(Pos.CENTER);

        // Створення меню вибору методу
        ComboBox<String> methodComboBox = new ComboBox<>();
        methodComboBox.getItems().addAll("GMRES", "FOM", "BCG", "TFQMR");
        methodComboBox.setValue(currentMethod);

        methodComboBox.setOnAction(e -> {
            currentMethod = methodComboBox.getValue();
            primaryStage.setTitle(currentMethod);
            mainLayout.getScene().getStylesheets().clear();
            mainLayout.getScene().getStylesheets().add(getStylesheet(currentMethod));
        });

        // Додавання вкладок для ручного введення та генерації матриць
        TabPane tabPane = new TabPane();
        Tab manualInputTab = new Tab("Ручне введення");
        Tab generateMatrixTab = new Tab("Генерація матриці");


        // Layout for manual input tab
        VBox manualInputLayout = new VBox(10);
        manualInputLayout.setPadding(new Insets(10));
        manualInputLayout.setAlignment(Pos.CENTER);


        TextArea matrixInput = createResizableTextArea("", 200, 500);
        matrixInput.setPromptText("Матриця A");
        matrixInput.getStyleClass().add("text-area");

        TextArea vectorInput = createResizableTextArea("", 80, 100);
        vectorInput.setPromptText("Вектор b");
        vectorInput.getStyleClass().add("text-area");

        TextField maxIterationsInput = new TextField();
        maxIterationsInput.setPromptText("Максимальна кількість ітерацій");
        maxIterationsInput.getStyleClass().add("input-field");

        TextField toleranceInput = new TextField();
        toleranceInput.setPromptText("Допустима похибка");
        toleranceInput.getStyleClass().add("input-field");



        Button calculateButton = new Button("Обчислити");
        calculateButton.getStyleClass().add("button");

        Label resultLabel = new Label("");
        resultLabel.setMaxWidth(600);
        resultLabel.setWrapText(true);
        resultLabel.getStyleClass().add("label");
        resultLabel.getStyleClass().add("error-label");

        TextArea resultOutput1 = new TextArea();
        resultOutput1.setEditable(false);
        resultOutput1.setWrapText(true);
        resultOutput1.setVisible(false);
        resultOutput1.getStyleClass().add("text-area");

        Scene scene = new Scene(mainLayout, 800, 600);
        scene.getStylesheets().add(getStylesheet(currentMethod));
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private VBox createManualInputLayout() {
        VBox manualInputLayout = new VBox(10);
        manualInputLayout.setPadding(new Insets(10));
        manualInputLayout.setAlignment(Pos.CENTER);

        TextArea matrixInput = createResizableTextArea("", 200, 500);
        matrixInput.setPromptText("Матриця A");
        matrixInput.getStyleClass().add("text-area");

        TextArea vectorInput = createResizableTextArea("", 80, 100);
        vectorInput.setPromptText("Вектор b");
        vectorInput.getStyleClass().add("text-area");

        TextField maxIterationsInput = new TextField();
        maxIterationsInput.setPromptText("Максимальна кількість ітерацій");
        maxIterationsInput.getStyleClass().add("input-field");

        TextField toleranceInput = new TextField();
        toleranceInput.setPromptText("Допустима похибка");
        toleranceInput.getStyleClass().add("input-field");

        Button calculateButton = new Button("Обчислити");
        calculateButton.getStyleClass().add("button");

        Label resultLabel = new Label("");
        resultLabel.setMaxWidth(600);
        resultLabel.setWrapText(true);
        resultLabel.getStyleClass().add("label");
        resultLabel.getStyleClass().add("error-label");

        TextArea resultOutput = new TextArea();
        resultOutput.setEditable(false);
        resultOutput.setWrapText(true);
        resultOutput.setVisible(false);
        resultOutput.getStyleClass().add("text-area");

        calculateButton.setOnAction(e -> {
            try {
                String matrixText = matrixInput.getText().trim();
                String vectorText = vectorInput.getText().trim();
                String maxIterText = maxIterationsInput.getText().trim();
                String tolText = toleranceInput.getText().trim();

                if (matrixText.isEmpty() || vectorText.isEmpty() || maxIterText.isEmpty() || tolText.isEmpty()) {
                    resultLabel.setText("Помилка: Усі поля повинні бути заповнені.");
                    return;
                }

                resultOutput.setVisible(true);
                resultOutput.setEditable(true);
                resultOutput.setText("");

                double[][] matrixData = parseMatrix(matrixText);
                double[] vector = parseVector(vectorText);
                int maxIterations = Integer.parseInt(maxIterText);
                double tol = Double.parseDouble(tolText);

                SparseMatrix matrix = useCSR ? matrixToCSIR(matrixData) : matrixToCSIR(matrixData);

                double[] solution = new double[0];
                switch (currentMethod) {
                    case "GMRES":
                        solution = GMRES.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "FOM":
                        solution = FOM.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "BCG":
                        solution = BiCG.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "TFQMR":
                        solution = TFQMR.solve(matrix, vector, maxIterations, tol);
                        break;
                }

                resultOutput.setText(formatSolution(solution));
            } catch (Exception ex) {
                ex.printStackTrace();
                resultLabel.setText("Помилка: " + ex.getMessage());
            }
        });

        manualInputLayout.getChildren().addAll(matrixInput, vectorInput, maxIterationsInput, toleranceInput, calculateButton, resultOutput, resultLabel);
        return manualInputLayout;
    }

    private VBox createGenerateMatrixLayout() {
        VBox generateMatrixLayout = new VBox(10);
        generateMatrixLayout.setPadding(new Insets(10));
        generateMatrixLayout.setAlignment(Pos.CENTER);

        TextField matrixSizeInput = new TextField();
        matrixSizeInput.setPromptText("Розмір матриці");
        matrixSizeInput.getStyleClass().add("input-field");

        TextField sparsityInput = new TextField();
        sparsityInput.setPromptText("Ступінь розрідженості");
        sparsityInput.getStyleClass().add("input-field");

        Button generateMatrixButton = new Button("Згенерувати матрицю");
        generateMatrixButton.getStyleClass().add("button");

        RadioButton generateCsrOption = new RadioButton("CSR");
        RadioButton generateCscOption = new RadioButton("CSC");

        generateCsrOption.getStyleClass().add("radio-button");
        generateCscOption.getStyleClass().add("radio-button");

        ToggleGroup generateFormatGroup = new ToggleGroup();
        generateCsrOption.setToggleGroup(generateFormatGroup);
        generateCscOption.setToggleGroup(generateFormatGroup);

        generateCsrOption.setSelected(true);

        generateFormatGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == generateCsrOption) {
                useCSR = true;
            } else {
                useCSR = false;
            }
        });

        HBox radioButtonsBox = new HBox(10);
        radioButtonsBox.getChildren().addAll(generateCsrOption, generateCscOption);
        radioButtonsBox.getStyleClass().add("radio-button-box");

        TextArea matrixOutput = createResizableTextArea("", 200, 500);
        matrixOutput.getStyleClass().add("text-area");

        TextArea vectorOutput = createResizableTextArea("", 80, 100);
        vectorOutput.getStyleClass().add("text-area");

        TextField generatedMaxIterationsInput = new TextField();
        generatedMaxIterationsInput.setPromptText("Максимальна кількість ітерацій");
        generatedMaxIterationsInput.getStyleClass().add("input-field");

        TextField generatedToleranceInput = new TextField();
        generatedToleranceInput.setPromptText("Допустима похибка");
        generatedToleranceInput.getStyleClass().add("input-field");

        Button generateVectorButton = new Button("Згенерувати вектор b");
        generateVectorButton.getStyleClass().add("button");

        Button calculateGeneratedButton = new Button("Обчислити");
        calculateGeneratedButton.getStyleClass().add("button");

        Label generatedResultLabel = new Label("");
        generatedResultLabel.setMaxWidth(600);
        generatedResultLabel.setWrapText(true);
        generatedResultLabel.getStyleClass().add("label");
        generatedResultLabel.getStyleClass().add("error-label");

        TextArea generatedResultOutput = new TextArea();
        generatedResultOutput.setEditable(false);
        generatedResultOutput.setWrapText(true);
        generatedResultOutput.setVisible(false);
        generatedResultOutput.getStyleClass().add("text-area");

        generateMatrixButton.setOnAction(e -> {
            try {
                int size = Integer.parseInt(matrixSizeInput.getText().trim());
                double sparsity = Double.parseDouble(sparsityInput.getText().trim());

                //SparseMatrix generatedMatrix = generateSparseMatrix(size, sparsity, useCSR);
                //double[] generatedVector = generateVector(size);

                //matrixOutput.setText(formatMatrix(generatedMatrix));
                //vectorOutput.setText(formatVector(generatedVector));
            } catch (Exception ex) {
                ex.printStackTrace();
                generatedResultLabel.setText("Помилка: " + ex.getMessage());
            }
        });

        generateVectorButton.setOnAction(e -> {
            try {
                int size = Integer.parseInt(matrixSizeInput.getText().trim());
                //double[] generatedVector = generateVector(size);
                //vectorOutput.setText(formatVector(generatedVector));
            } catch (Exception ex) {
                ex.printStackTrace();
                generatedResultLabel.setText("Помилка: " + ex.getMessage());
            }
        });

        calculateGeneratedButton.setOnAction(e -> {
            try {
                String matrixText = matrixOutput.getText().trim();
                String vectorText = vectorOutput.getText().trim();
                String maxIterText = generatedMaxIterationsInput.getText().trim();
                String tolText = generatedToleranceInput.getText().trim();

                if (matrixText.isEmpty() || vectorText.isEmpty() || maxIterText.isEmpty() || tolText.isEmpty()) {
                    generatedResultLabel.setText("Помилка: Усі поля повинні бути заповнені.");
                    return;
                }

                generatedResultOutput.setVisible(true);
                generatedResultOutput.setEditable(true);
                generatedResultOutput.setText("");

                double[][] matrixData = parseMatrix(matrixText);
                double[] vector = parseVector(vectorText);
                int maxIterations = Integer.parseInt(maxIterText);
                double tol = Double.parseDouble(tolText);

                SparseMatrix matrix = useCSR ? matrixToCSR(matrixData) : matrixToCSIR(matrixData);

                double[] solution = new double[0];
                switch (currentMethod) {
                    case "GMRES":
                        solution = GMRES.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "FOM":
                        solution = FOM.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "BCG":
                        solution = BiCG.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "TFQMR":
                        solution = TFQMR.solve(matrix, vector, maxIterations, tol);
                        break;
                }

                generatedResultOutput.setText(formatSolution(solution));
            } catch (Exception ex) {
                ex.printStackTrace();
                generatedResultLabel.setText("Помилка: " + ex.getMessage());
            }
        });

        generateMatrixLayout.getChildren().addAll(matrixSizeInput, sparsityInput, generateMatrixButton, radioButtonsBox, matrixOutput, vectorOutput, generatedMaxIterationsInput, generatedToleranceInput, generateVectorButton, calculateGeneratedButton, generatedResultOutput, generatedResultLabel);
        return generateMatrixLayout;
    }

    private TextArea createResizableTextArea(String text, double height, double width) {
        TextArea textArea = new TextArea(text);
        textArea.setPrefHeight(height);
        textArea.setPrefWidth(width);
        return textArea;
    }

    private String getStylesheet(String method) {
        switch (method) {
            case "GMRES":
                return "styles/gmres.css";
            case "FOM":
                return "styles/fom.css";
            case "BCG":
                return "styles/bcg.css";
            case "TFQMR":
                return "styles/tfqmr.css";
            default:
                return "styles/default.css";
        }
    }

    private double[][] parseMatrix(String input) {
        String[] rows = input.replaceAll("[^\\d.\\s-]", "").trim().split("\\s*\\n\\s*");
        double[][] matrix = new double[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            String[] elements = rows[i].trim().split("\\s+");
            matrix[i] = new double[elements.length];
            for (int j = 0; j < elements.length; j++) {
                matrix[i][j] = Double.parseDouble(elements[j]);
            }
        }
        return matrix;
    }

    private double[] parseVector(String input) {
        String[] elements = input.replaceAll("[^\\d.\\s-]", "").trim().split("\\s+");
        double[] vector = new double[elements.length];
        for (int i = 0; i < elements.length; i++) {
            vector[i] = Double.parseDouble(elements[i]);
        }
        return vector;
    }

    private CSRMatrix matrixToCSR(double[][] matrix) {
        ArrayList<Double> aelemList = new ArrayList<>();
        ArrayList<Integer> jptrList = new ArrayList<>();
        ArrayList<Integer> iptrList = new ArrayList<>();

        int n = matrix.length;
        iptrList.add(0);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] != 0) {
                    aelemList.add(matrix[i][j]);
                    jptrList.add(j);
                }
            }
            iptrList.add(aelemList.size());
        }

        double[] aelem = new double[aelemList.size()];
        int[] jptr = new int[jptrList.size()];
        int[] iptr = new int[iptrList.size()];

        for (int i = 0; i < aelemList.size(); i++) {
            aelem[i] = aelemList.get(i);
        }
        for (int i = 0; i < jptrList.size(); i++) {
            jptr[i] = jptrList.get(i);
        }
        for (int i = 0; i < iptrList.size(); i++) {
            iptr[i] = iptrList.get(i);
        }

        return new CSRMatrix(aelem, jptr, iptr);
    }

    private CSIRMatrix matrixToCSIR(double[][] matrix) {
        ArrayList<Double> adiagList = new ArrayList<>();
        ArrayList<Double> altrList = new ArrayList<>();
        ArrayList<Double> autrList = new ArrayList<>();
        ArrayList<Integer> jptrList = new ArrayList<>();
        ArrayList<Integer> iptrList = new ArrayList<>();

        int n = matrix.length;
        iptrList.add(0);

        for (int j = 0; j < n; j++) {
            for (int i = 0; i < matrix.length; i++) {
                if (matrix[i][j] != 0) {
                    if (i == j) {
                        adiagList.add(matrix[i][j]);
                    } else if (i < j) {
                        autrList.add(matrix[i][j]);
                    } else {
                        altrList.add(matrix[i][j]);
                    }
                    jptrList.add(i);
                }
            }
            iptrList.add(adiagList.size());
        }

        double[] adiag = new double[adiagList.size()];
        double[] altr = new double[altrList.size()];
        double[] autr = new double[autrList.size()];
        int[] jptr = new int[jptrList.size()];
        int[] iptr = new int[iptrList.size()];

        for (int i = 0; i < adiagList.size(); i++) {
            adiag[i] = adiagList.get(i);
        }
        for (int i = 0; i < altrList.size(); i++) {
            altr[i] = altrList.get(i);
        }
        for (int i = 0; i < autrList.size(); i++) {
            autr[i] = autrList.get(i);
        }
        for (int i = 0; i < jptrList.size(); i++) {
            jptr[i] = jptrList.get(i);
        }
        for (int i = 0; i < iptrList.size(); i++) {
            iptr[i] = iptrList.get(i);
        }

        return new CSIRMatrix(adiag, altr, autr, jptr, iptr);
    }

    private String formatArray(double[] array) {
        return Arrays.stream(array)
                .mapToObj(Double::toString)
                .collect(Collectors.joining(", ", "[ ", " ]"));
    }

    private String formatArray(int[] array) {
        return Arrays.stream(array)
                .mapToObj(Integer::toString)
                .collect(Collectors.joining(", ", "[ ", " ]"));
    }

    private String formatSolution(double[] solution) {
        StringBuilder formattedSolution = new StringBuilder();
        for (int i = 0; i < solution.length; i++) {
            formattedSolution.append("x").append(i + 1).append(" = ").append(solution[i]);
            if (i < solution.length - 1) {
                formattedSolution.append(", ");
            }
            if ((i + 1) % 3 == 0) {
                formattedSolution.append("\n");
            }
        }
        return formattedSolution.toString();
    }
}
