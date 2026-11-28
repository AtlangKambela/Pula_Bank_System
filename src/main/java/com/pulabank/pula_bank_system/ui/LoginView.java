package com.pulabank.pula_bank_system.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;


public class LoginView {
    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private TextField LabelLoginPassword;

    @FXML
    private TextField LabelLoginUsername;

    @FXML
    private Button btnLogin;

    @FXML
    private Label btnLoginPassword;

    @FXML
    private Button btnToRegister;

    @FXML
    private Label loginUsernameLabel;

    @FXML
    void toRegister(ActionEvent event) {

    }

    @FXML
    void initialize() {
        assert LabelLoginPassword != null : "fx:id=\"LabelLoginPassword\" was not injected: check your FXML file 'LoginView.fxml'.";
        assert LabelLoginUsername != null : "fx:id=\"LabelLoginUsername\" was not injected: check your FXML file 'LoginView.fxml'.";
        assert btnLogin != null : "fx:id=\"btnLogin\" was not injected: check your FXML file 'LoginView.fxml'.";
        assert btnLoginPassword != null : "fx:id=\"btnLoginPassword\" was not injected: check your FXML file 'LoginView.fxml'.";
        assert btnToRegister != null : "fx:id=\"btnToRegister\" was not injected: check your FXML file 'LoginView.fxml'.";
        assert loginUsernameLabel != null : "fx:id=\"loginUsernameLabel\" was not injected: check your FXML file 'LoginView.fxml'.";


    }
}