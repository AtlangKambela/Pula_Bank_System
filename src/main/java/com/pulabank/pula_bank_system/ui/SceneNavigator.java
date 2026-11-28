package com.pulabank.pula_bank_system.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneNavigator {
    private static Stage mainStage;

    SceneNavigator(){}

    public static Stage setStage(Stage stage){
        return mainStage = stage;
    }

    public static void SwitchScene(String FXMLPath, String SceneName){
        try{
            FXMLLoader loader = new FXMLLoader(SceneNavigator.class.getResource(FXMLPath));
            Parent root = loader.load();
            if (mainStage.getScene() == null) {
                mainStage.setScene(new Scene(root));
            } else {
                mainStage.getScene().setRoot(root);
            }
            mainStage.setTitle(SceneName);
            mainStage.show();

        } catch (IOException e) {
            throw new RuntimeException("Could not load " + FXMLPath, e);
        }

    }
}
