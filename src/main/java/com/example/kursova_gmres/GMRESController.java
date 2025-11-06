package com.example.kursova_gmres;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class GMRESController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}