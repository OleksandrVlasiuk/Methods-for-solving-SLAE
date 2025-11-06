package com.example.kursova_gmres;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class MainTestApplication extends Application {

    private double[] vectorB;
    private SparseMatrix matrix;
    private boolean useCSR = true; // Вибір між CSR та CSC

    private String currentMethod = "GMRES"; // Поточний метод


    @Override
    public void start(Stage primaryStage) {

        primaryStage.setTitle("GMRES");

        // Встановлення іконки
        primaryStage.getIcons().add(new Image("file:src/icons/icon_main.png"));

        VBox mainLayout = new VBox();

        // Створення меню вибору методу
        ComboBox<String> methodComboBox = new ComboBox<>();
        methodComboBox.getItems().addAll("GMRES", "FOM", "BiCG", "SOR");
        methodComboBox.setValue(currentMethod);


        methodComboBox.setOnAction(e -> {
            currentMethod = methodComboBox.getValue();
            primaryStage.setTitle(currentMethod);
            mainLayout.getScene().getStylesheets().clear();
            mainLayout.getScene().getStylesheets().add(getStylesheet(currentMethod));
        });

        MenuBar methodMenuBar = new MenuBar();
        Menu methodMenu = new Menu("Метод");
        MenuItem gmresMenuItem = new MenuItem("GMRES");
        MenuItem fomMenuItem = new MenuItem("FOM");
        MenuItem bicgMenuItem = new MenuItem("BiCG");
        MenuItem sorMenuItem = new MenuItem("SOR");

        methodMenu.getItems().addAll(gmresMenuItem, fomMenuItem, bicgMenuItem, sorMenuItem);
        methodMenuBar.getMenus().add(methodMenu);


        gmresMenuItem.setOnAction(e -> {
            currentMethod = "GMRES";
            primaryStage.setTitle(currentMethod);
            mainLayout.getScene().getStylesheets().clear();
            mainLayout.getScene().getStylesheets().add(getStylesheet(currentMethod));
        });

        fomMenuItem.setOnAction(e -> {
            currentMethod = "FOM";
            primaryStage.setTitle(currentMethod);
            mainLayout.getScene().getStylesheets().clear();
            mainLayout.getScene().getStylesheets().add(getStylesheet(currentMethod));
        });

        bicgMenuItem.setOnAction(e -> {
            currentMethod = "BiCG";
            primaryStage.setTitle(currentMethod);
            mainLayout.getScene().getStylesheets().clear();
            mainLayout.getScene().getStylesheets().add(getStylesheet(currentMethod));
        });

        sorMenuItem.setOnAction(e -> {
            currentMethod = "SOR";
            primaryStage.setTitle(currentMethod);
            mainLayout.getScene().getStylesheets().clear();
            mainLayout.getScene().getStylesheets().add(getStylesheet(currentMethod));
        });

        TabPane tabPane = new TabPane();
        Tab manualInputTab = new Tab("Ручне введення");
        Tab generateMatrixTab = new Tab("Генерація матриці");
        tabPane.getStyleClass().add("tab-pane");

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

                resultOutput1.setVisible(true);
                resultOutput1.setEditable(true);
                resultOutput1.setText("");

                double[][] matrixData = parseMatrix(matrixText);
                double[] vector = parseVector(vectorText);
                int maxIterations = Integer.parseInt(maxIterText);
                double tol = Double.parseDouble(tolText);

                if (useCSR) {
                    matrix = matrixToCSR(matrixData);
                } else {
                    matrix = matrixToCSIR(matrixData);
                }

                double[] solution = new double[0];
                switch (currentMethod) {
                    case "GMRES":
                        solution = GMRES.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "FOM":
                        solution = FOM.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "BiCG":
                        solution = BiCG.solve(matrix, vector, maxIterations, tol);
                        break;
                    case "SOR":
                        solution = SOR.solve(matrix, vector, maxIterations, tol);
                        break;
                }

                resultOutput1.setText(formatSolution(solution));
            } catch (Exception ex) {
                ex.printStackTrace();
                resultLabel.setText("Помилка: " + ex.getMessage());
            }
        });

        manualInputLayout.getChildren().addAll(matrixInput, vectorInput, maxIterationsInput, toleranceInput, calculateButton, resultOutput1, resultLabel);
        manualInputTab.setContent(manualInputLayout);

        // Layout for generate matrix tab
        VBox generateMatrixLayout = new VBox(10);
        generateMatrixLayout.setPadding(new Insets(10));
        generateMatrixLayout.setAlignment(Pos.CENTER);

        TextField matrixSizeInput = new TextField();
        matrixSizeInput.setPromptText("Розмір матриці");
        matrixSizeInput.getStyleClass().add("input-field");

        TextField sparsityInput = new TextField();
        sparsityInput.setPromptText("Ступінь розрідженості");
        sparsityInput.getStyleClass().add("input-field");

        Button generateMatrixButton = new Button("Згенер. матрицю");
        generateMatrixButton.getStyleClass().add("button");


        RadioButton generateCsrOption = new RadioButton("CSR");
        RadioButton generateCscOption = new RadioButton("CSIR");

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

        HBox radioButtonsBox = new HBox(10); // Горизонтальний контейнер для радіокнопок
        radioButtonsBox.getChildren().addAll(generateCsrOption, generateCscOption);
        radioButtonsBox.getStyleClass().add("radio-button-box");


        TextArea matrixOutput = createResizableTextArea("", 350, 700);
        matrixOutput.getStyleClass().add("text-area");

        TextArea vectorOutput = createResizableTextArea("", 80, 100);
        vectorOutput.getStyleClass().add("text-area");

        TextField generatedMaxIterationsInput = new TextField();
        generatedMaxIterationsInput.setPromptText("Максимальна кількість ітерацій");
        generatedMaxIterationsInput.getStyleClass().add("input-field");

        TextField generatedToleranceInput = new TextField();
        generatedToleranceInput.setPromptText("Допустима похибка");
        generatedToleranceInput.getStyleClass().add("input-field");

        Button generateVectorButton = new Button("Згенер. вектор b");
        generateVectorButton.getStyleClass().add("button");

        Button calculateGeneratedButton = new Button("Обчислити");
        calculateGeneratedButton.getStyleClass().add("button");

        Label generatedResultLabel = new Label("");
        generatedResultLabel.setMaxWidth(600);
        generatedResultLabel.setWrapText(true);
        generatedResultLabel.getStyleClass().add("label");
        generatedResultLabel.getStyleClass().add("error-label");

        TextArea resultOutput2 = new TextArea();
        resultOutput2.setEditable(false);
        resultOutput2.setWrapText(true);
        resultOutput2.setVisible(false);
        resultOutput2.getStyleClass().add("text-area");

        generateMatrixButton.setOnAction(e -> {
            int size = Integer.parseInt(matrixSizeInput.getText());
            double sparsity = Double.parseDouble(sparsityInput.getText());
            MatrixGenerator.generateSparseMatrixCSR(size, sparsity);

            if (size <= 40) {
                try (BufferedReader reader = new BufferedReader(new FileReader("src/full_matrix.txt"))) {
                    StringBuilder matrixStringBuilder = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        String[] rowElements = line.split("\\s+");
                        for (String element : rowElements) {
                            matrixStringBuilder.append(String.format("%-5s", element)).append(" | ");
                        }
                        matrixStringBuilder.append("\n");
                    }

                    matrixOutput.setFont(new Font("Courier New", 12));
                    matrixOutput.setText(matrixStringBuilder.toString());
                } catch (IOException ex) {
                    ex.printStackTrace();
                    matrixOutput.setText("Помилка читання з файлу: " + ex.getMessage());
                }
            }

            try {
                if (useCSR) {
                    matrix = SparseMatrixReader.readSparseMatrixCSR("src/aelem.txt", "src/jptr.txt", "src/iptr.txt");
                } else {
                    matrix = SparseMatrixReader.readSparseMatrixCSIR("src/adiag.txt", "src/altr.txt", "src/autr.txt", "src/jptr.txt", "src/iptr.txt");
                }

                StringBuilder matrixStringBuilder = new StringBuilder();

                if (useCSR) {
                    matrixStringBuilder.append("\n\naelem:\n");
                    matrixStringBuilder.append(formatArray(matrix.getAelem())).append("\n");
                } else {
                    matrixStringBuilder.append("\n\nadiag:\n");
                    matrixStringBuilder.append(formatArray(matrix.getAdiag())).append("\n");

                    matrixStringBuilder.append("\n\naltr:\n");
                    matrixStringBuilder.append(formatArray(matrix.getAltr())).append("\n");

                    matrixStringBuilder.append("\n\nautr:\n");
                    matrixStringBuilder.append(formatArray(matrix.getAutr())).append("\n");
                }

                matrixStringBuilder.append("\n\njptr:\n");
                matrixStringBuilder.append(formatArray(matrix.getJptr())).append("\n");

                matrixStringBuilder.append("\n\niptr:\n");
                matrixStringBuilder.append(formatArray(matrix.getIptr())).append("\n");

                matrixOutput.appendText(matrixStringBuilder.toString());
            } catch (IOException ex) {
                ex.printStackTrace();
                matrixOutput.setText("Помилка читання з файлу: " + ex.getMessage());
            }
        });

        generateVectorButton.setOnAction(e -> {
            int size = Integer.parseInt(matrixSizeInput.getText());
            vectorB = MatrixGenerator.generateVector(size);
            vectorOutput.setText(formatArray(vectorB));
        });

        calculateGeneratedButton.setOnAction(e -> {
            try {
                String maxIterText = generatedMaxIterationsInput.getText().trim();
                String tolText = generatedToleranceInput.getText().trim();

                if (maxIterText.isEmpty() || tolText.isEmpty()) {
                    generatedResultLabel.setText("Помилка: Усі поля повинні бути заповнені.");
                    return;
                }
                generatedResultLabel.setText("");
                resultOutput2.setVisible(true);
                resultOutput2.setEditable(true);
                resultOutput2.setText("");

                int maxIterations = Integer.parseInt(maxIterText);
                double tol = Double.parseDouble(tolText);
                double[] solution = new double[0];

                switch (currentMethod) {
                    case "GMRES":
                        solution = GMRES.solve(matrix, vectorB, maxIterations, tol);
                        break;
                    case "FOM":
                        solution = FOM.solve(matrix, vectorB, maxIterations, tol);
                        break;
                    case "BiCG":
                        solution = BiCG.solve(matrix, vectorB, maxIterations, tol);
                        break;
                    case "SOR":
                        solution = SOR.solve(matrix, vectorB, maxIterations, tol);
                        break;
                }

                resultOutput2.setText(formatSolution(solution));
            } catch (Exception ex) {
                ex.printStackTrace();
                generatedResultLabel.setText("Помилка: " + ex.getMessage());
            }
        });

        HBox generateControlsLayout = new HBox(10);
        generateControlsLayout.getChildren().addAll(matrixSizeInput, sparsityInput, generateMatrixButton, generateVectorButton, calculateGeneratedButton , radioButtonsBox);
        generateMatrixLayout.getChildren().addAll(generateControlsLayout, matrixOutput, vectorOutput, generatedMaxIterationsInput, generatedToleranceInput, resultOutput2, generatedResultLabel);
        generateMatrixTab.setContent(generateMatrixLayout);

        tabPane.getTabs().addAll(manualInputTab, generateMatrixTab);

        mainLayout.getChildren().addAll(methodMenuBar,tabPane);
        Scene scene = new Scene(mainLayout, 800, 600);
        scene.getStylesheets().add("file:src/styles/styles_gmres.css");
        primaryStage.setScene(scene);
        manualInputTab.setClosable(false);
        tabPane.getStyleClass().add("tab-content");
        generateMatrixTab.setClosable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }


    private String getStylesheet(String method) {
        switch (method) {
            case "GMRES":
                return "file:src/styles/styles_gmres.css";
            case "FOM":
                return "file:src/styles/styles_fom.css";
            case "BiCG":
                return "file:src/styles/styles_bicg.css";
            case "SOR":
                return "file:src/styles/styles_sor.css";
            default:
                return "file:src/styles/default.css";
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

    private TextArea createResizableTextArea(String promptText, double minHeight, double maxHeight) {
        TextArea textArea = new TextArea();
        textArea.setPromptText(promptText);
        textArea.setMinHeight(minHeight);
        textArea.setMaxHeight(maxHeight);
        textArea.setWrapText(false);

        textArea.textProperty().addListener((obs, oldText, newText) -> {
            textArea.setPrefHeight(0); // Reset the preferred height
            textArea.setPrefHeight(Math.min(textArea.getHeight() + textArea.getFont().getSize() * 1.8, maxHeight));
        });

        return textArea;
    }
}
