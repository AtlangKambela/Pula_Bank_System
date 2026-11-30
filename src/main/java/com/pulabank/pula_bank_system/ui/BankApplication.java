package com.pulabank.pula_bank_system.ui;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.IOException;

public class BankApplication extends Application {
    @Override
    public void start(Stage splashStage) throws IOException {
        FXMLLoader root = new FXMLLoader(BankApplication.class.getResource("SplashScreen.fxml"));
        Scene scene = new Scene(root.load());
        splashStage.initStyle(StageStyle.UNDECORATED);
        splashStage.setScene(scene);
        splashStage.show();

        PauseTransition delay = new PauseTransition(Duration.seconds(5));
        delay.setOnFinished(event -> {
            splashStage.close();
            Stage mainStage = new Stage();
            try {
                AppContext.start();                       // opens the database, seeds demo data, builds the controllers
            } catch (RuntimeException e) {
                e.printStackTrace();
                ViewSupport.error("The application could not start: " + e.getMessage());
                javafx.application.Platform.exit();
                return;
            }
            SceneNavigator.setStage(mainStage);
            SceneNavigator.SwitchScene("/com/pulabank/pula_bank_system/ui/LoginView.fxml", "Login Screen");
        });
        delay.play();
    }


    static void main(String[] args) {
            Application.launch(BankApplication.class, args);
    }
}
