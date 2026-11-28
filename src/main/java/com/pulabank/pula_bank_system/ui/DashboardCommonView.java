package com.pulabank.pula_bank_system.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class DashboardCommonView {



    private DashboardCommonView controller;

    public void setController(DashboardCommonView controller) {
        this.controller = controller;
    }



    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private ComboBox<?> accountSelector;

    @FXML
    private TextField amountField;

    @FXML
    private Label balanceLabel;

    @FXML
    private Label balanceLabel1;

    @FXML
    private Label balanceLabel11;

    @FXML
    private TextArea transactionHistoryArea;

    @FXML
    void clearAmountField(ActionEvent event) {

    }

    @FXML
    void showTransactionHistory(ActionEvent event) {

    }

    @FXML
    void submitDeposit(ActionEvent event) {

    }

    @FXML
    void submitWithdrawal(ActionEvent event) {

    }

    @FXML
    void initialize() {
    }
}
