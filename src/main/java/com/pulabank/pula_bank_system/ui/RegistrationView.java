package com.pulabank.pula_bank_system.ui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.net.URL;
import java.util.ResourceBundle;

public class RegistrationView {
    //TODO -- ADD CHECKS TO SEE IF IN THE VIEW BOTH TABS WERE ENTERED IF SO THROW TO REMOVE FIELDS OF ONE TAB

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private DatePicker DPDateOfBirth;

    @FXML
    private DatePicker DPDateOfInception;

    @FXML
    private Label LDPDateOfBirth;

    @FXML
    private Label LDPDateOfInception;

    @FXML
    private Label LtxtFAddress;

    @FXML
    private Label LtxtFBusinessID;

    @FXML
    private Label LtxtFBusinessName;

    @FXML
    private Label LtxtFEmployerAddress;

    @FXML
    private Label LtxtFEmployerName;

    @FXML
    private Label LtxtFName;

    @FXML
    private Label LtxtFOmang;

    @FXML
    private Label LtxtFPasswordCR;

    @FXML
    private Label LtxtFPasswordR;

    @FXML
    private Label LtxtFPhone;

    @FXML
    private Label LtxtFSurname;

    @FXML
    private Label LtxtFUsername;

    @FXML
    private Button btnRegister;

    @FXML
    private Button btnToLogin;

    @FXML
    private TextField txtFAddress;

    @FXML
    private TextField txtFBusinessID;

    @FXML
    private TextField txtFBusinessName;

    @FXML
    private TextField txtFEmployerAddress;

    @FXML
    private TextField txtFEmployerName;

    @FXML
    private TextField txtFName;

    @FXML
    private TextField txtFOmang;

    @FXML
    private PasswordField txtFPasswordCR;

    @FXML
    private PasswordField txtFPasswordR;

    @FXML
    private TextField txtFPhone;

    @FXML
    private TextField txtFSurname;

    @FXML
    private TextField txtFUsername;

    @FXML
    void initialize() {
        assert DPDateOfBirth != null : "fx:id=\"DPDateOfBirth\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert DPDateOfInception != null : "fx:id=\"DPDateOfInception\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LDPDateOfBirth != null : "fx:id=\"LDPDateOfBirth\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LDPDateOfInception != null : "fx:id=\"LDPDateOfInception\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFAddress != null : "fx:id=\"LtxtFAddress\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFBusinessID != null : "fx:id=\"LtxtFBusinessID\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFBusinessName != null : "fx:id=\"LtxtFBusinessName\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFEmployerAddress != null : "fx:id=\"LtxtFEmployerAddress\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFEmployerName != null : "fx:id=\"LtxtFEmployerName\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFName != null : "fx:id=\"LtxtFName\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFOmang != null : "fx:id=\"LtxtFOmang\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFPasswordCR != null : "fx:id=\"LtxtFPasswordCR\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFPasswordR != null : "fx:id=\"LtxtFPasswordR\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFPhone != null : "fx:id=\"LtxtFPhone\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFSurname != null : "fx:id=\"LtxtFSurname\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert LtxtFUsername != null : "fx:id=\"LtxtFUsername\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert btnRegister != null : "fx:id=\"btnRegister\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert btnToLogin != null : "fx:id=\"btnToLogin\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFAddress != null : "fx:id=\"txtFAddress\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFBusinessID != null : "fx:id=\"txtFBusinessID\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFBusinessName != null : "fx:id=\"txtFBusinessName\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFEmployerAddress != null : "fx:id=\"txtFEmployerAddress\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFEmployerName != null : "fx:id=\"txtFEmployerName\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFName != null : "fx:id=\"txtFName\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFOmang != null : "fx:id=\"txtFOmang\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFPasswordCR != null : "fx:id=\"txtFPasswordCR\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFPasswordR != null : "fx:id=\"txtFPasswordR\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFPhone != null : "fx:id=\"txtFPhone\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFSurname != null : "fx:id=\"txtFSurname\" was not injected: check your FXML file 'RegisterView.fxml'.";
        assert txtFUsername != null : "fx:id=\"txtFUsername\" was not injected: check your FXML file 'RegisterView.fxml'.";

    }

}
