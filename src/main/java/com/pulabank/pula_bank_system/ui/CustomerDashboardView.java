package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class CustomerDashboardView {

    @FXML
    public VBox common;

    @FXML
    public DashboardCommonView commonController;

    @FXML
    public RadioButton radioEmployed;

    @FXML
    public RadioButton radioUnemployed;

    @FXML
    public ToggleGroup employmentStatus;

    @FXML
    public TextField txtEmployerName;

    @FXML
    public TextField txtEmployeerAddress;

    @FXML
    public TextField txtPhone;

    @FXML
    public TextField txtOmang;

    @FXML
    public TextField txtAddress;

    @FXML
    public TextField txtName;

    @FXML
    public TextField txtSurname;

    @FXML
    public TextField txtCustomerid;

    @FXML
    public TextField txtUserId;

    @FXML
    public TextField txtUsername;

    @FXML
    public PasswordField txtUpdatePassword;

    @FXML
    public Label labelFormErrors;

    @FXML
    public DatePicker DPDates;

    @FXML
    public TextField txtOpeningDeposit;

    @FXML
    public ComboBox<Branch> branchDropdown;

    @FXML
    public ComboBox<AccountType> openAccDropdown;

    @FXML
    public Label accountOpeningErrorLabel;

    @FXML
    public ComboBox<Account> closingAccountDropdown;

    @FXML
    public Label accountClosingErrorLabel;

    @FXML
    public PasswordField txtPassword;

    @FXML
    public PasswordField txtCPassword;

    @FXML
    public Label userCloseErrorLabel;

    @FXML
    public void updateDetails(ActionEvent actionEvent) {
    }

    @FXML
    public void clearForm(ActionEvent actionEvent) {
    }

    @FXML
    public void openAccount(ActionEvent actionEvent) {
    }

    @FXML
    public void closeAccount(ActionEvent actionEvent) {
    }

    @FXML
    public void terminateUser(ActionEvent actionEvent) {
    }
}