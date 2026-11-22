package com.pulabank.pula_bank_system;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class BankApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader root = new FXMLLoader(BankApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(root.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    static void main(String[] args) {
            Application.launch(BankApplication.class, args);
        }
}
