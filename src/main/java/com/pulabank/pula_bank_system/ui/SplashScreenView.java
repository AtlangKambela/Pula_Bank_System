package com.pulabank.pula_bank_system.ui;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;

public class SplashScreenView {

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;                 // no value: JavaFX fills this in

    @FXML
    private StackPane conSplashScreen;

    @FXML
    private ImageView imgSplash;

    @FXML
    private WebView spinnerCDN;

    @FXML
    void initialize() {
        assert conSplashScreen != null : "fx:id=\"conSplashScreen\" was not injected: check your FXML file 'SplashScreen.fxml'.";
        assert imgSplash != null : "fx:id=\"imgSplash\" was not injected: check your FXML file 'SplashScreen.fxml'.";
        assert spinnerCDN != null : "fx:id=\"spinnerCDN\" was not injected: check your FXML file 'SplashScreen.fxml'.";
        spinnerCDN.setPageFill(Color.TRANSPARENT);

        URL spinner = getClass().getResource("/com/pulabank/pula_bank_system/ui/images/12-dots-scale-rotate.svg");
        assert spinner != null;
        spinnerCDN.getEngine().load(spinner.toExternalForm());
    }
}