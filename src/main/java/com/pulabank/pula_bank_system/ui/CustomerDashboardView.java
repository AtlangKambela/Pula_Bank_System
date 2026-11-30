package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.CustomerDashboardController;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.util.List;

public class CustomerDashboardView {
    @FXML private DashboardCommonView commonController;     // fx:include fx:id="common" + "Controller"

    @FXML private RadioButton radioEmployed;
    @FXML private RadioButton radioUnemployed;
    @FXML private ToggleGroup employmentStatus;
    @FXML private TextField txtEmployerName;
    @FXML private TextField txtEmployeerAddress;
    @FXML private TextField txtPhone;
    @FXML private TextField txtOmang;
    @FXML private TextField txtAddress;
    @FXML private TextField txtName;
    @FXML private TextField txtSurname;
    @FXML private TextField txtCustomerid;
    @FXML private TextField txtUserId;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtUpdatePassword;
    @FXML private Label labelFormErrors;
    @FXML private DatePicker DPDates;
    @FXML private TextField txtOpeningDeposit;
    @FXML private ComboBox<Branch> branchDropdown;
    @FXML private ComboBox<AccountType> openAccDropdown;
    @FXML private Label accountOpeningErrorLabel;
    @FXML private ComboBox<Account> closingAccountDropdown;
    @FXML private Label accountClosingErrorLabel;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtCPassword;
    @FXML private Label userCloseErrorLabel;

    private final CustomerDashboardController controller = AppContext.customerController();

    @FXML
    private void initialize() {
        openAccDropdown.setItems(FXCollections.observableArrayList(AccountType.values()));
        branchDropdown.setItems(FXCollections.observableArrayList(Branch.values()));
        closingAccountDropdown.setConverter(ViewSupport.accountConverter());
        DPDates.setDisable(true);                                   // date of birth is never edited here

        employmentStatus.selectedToggleProperty().addListener(
                (obs, oldToggle, newToggle) -> setEmployerFieldsEnabled(newToggle == radioEmployed));
        setEmployerFieldsEnabled(false);

        txtOpeningDeposit.setEditable(false);                       // unlocked once an account type is chosen
        openAccDropdown.valueProperty().addListener((obs, oldType, newType) -> {
            txtOpeningDeposit.setEditable(newType != null);
            txtOpeningDeposit.setPromptText(newType == AccountType.INVESTMENT ? "Minimum P500.00" : "P0.00");
        });

        ViewSupport.clearMessage(labelFormErrors);
        ViewSupport.clearMessage(accountOpeningErrorLabel);
        ViewSupport.clearMessage(accountClosingErrorLabel);

        commonController.setController(controller);
        try {
            showProfile(controller.currentCustomer());
            refreshAccounts();
        } catch (RuntimeException e) {
            ViewSupport.error(ViewSupport.messageFor(e));
        }
    }





    //display

    private void showProfile(Customer customer) {
        txtCustomerid.setText(customer.getCustomerId());
        txtUserId.setText(customer.getUserId());
        txtUsername.setText(customer.getUsername());
        txtAddress.setText(customer.getAddress());
        txtPhone.setText(customer.getPhoneNumber());
        txtUpdatePassword.clear();

        if (customer instanceof Individual ind) {
            txtName.setText(ind.getName());
            txtSurname.setText(ind.getSurname());
            txtOmang.setText(ind.getOmangId());
            DPDates.setValue(ind.getDateOfBirth());
            (ind.isEmployed() ? radioEmployed : radioUnemployed).setSelected(true);
            if (ind.isEmployed()) {
                txtEmployerName.setText(ind.getEmployerName());
                txtEmployeerAddress.setText(ind.getEmployerAddress());
            }
        } else if (customer instanceof Organisation org) {
            txtName.setText(org.getBusinessName());
            txtOmang.setText(org.getBusinessId());                   // business id shown in the ID box
            DPDates.setValue(org.getDateOfInception());
            txtSurname.setDisable(true);
            radioEmployed.setDisable(true);
            radioUnemployed.setDisable(true);
        }
    }

    private void refreshAccounts() {
        List<Account> accounts = controller.getMyAccounts();
        closingAccountDropdown.getItems().setAll(accounts);
        commonController.showAccounts(accounts);
    }

    private void setEmployerFieldsEnabled(boolean enabled) {
        txtEmployerName.setDisable(!enabled);
        txtEmployeerAddress.setDisable(!enabled);
        if (!enabled) {
            txtEmployerName.clear();
            txtEmployeerAddress.clear();
        }
    }






    // handlers

    @FXML
    private void updateDetails(ActionEvent event) {
        ViewSupport.clearMessage(labelFormErrors);
        if (radioEmployed.isSelected() && (txtEmployerName.getText().isBlank() || txtEmployeerAddress.getText().isBlank())) {
            ViewSupport.showError(labelFormErrors, "Enter both the company name and the company address.");
            return;
        }
        try {
            controller.updateOwnDetails(txtAddress.getText(), txtPhone.getText(), txtSurname.getText(),
                    txtEmployerName.getText(), txtEmployeerAddress.getText(), txtUpdatePassword.getText());
            ViewSupport.showSuccess(labelFormErrors, "Details updated.");
            txtUpdatePassword.clear();
        } catch (RuntimeException e) {
            ViewSupport.showError(labelFormErrors, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void clearForm(ActionEvent event) {
        try {
            showProfile(controller.currentCustomer());              // puts the saved values back
            ViewSupport.clearMessage(labelFormErrors);
        } catch (RuntimeException e) {
            ViewSupport.error(ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void openAccount(ActionEvent event) {
        ViewSupport.clearMessage(accountOpeningErrorLabel);
        AccountType type = openAccDropdown.getValue();
        Branch branch = branchDropdown.getValue();
        if (type == null || branch == null) {
            ViewSupport.showError(accountOpeningErrorLabel, "Pick an account type and a branch.");
            return;
        }
        try {
            double deposit = txtOpeningDeposit.getText().isBlank() ? 0 : ViewSupport.parseAmount(txtOpeningDeposit.getText());
            Account account = controller.openMyAccount(type, branch, deposit);
            ViewSupport.showSuccess(accountOpeningErrorLabel, "Account " + account.getAccountNumber() + " opened.");
            txtOpeningDeposit.clear();
            openAccDropdown.setValue(null);
            branchDropdown.setValue(null);
            refreshAccounts();
        } catch (RuntimeException e) {
            ViewSupport.showError(accountOpeningErrorLabel, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void closeAccount(ActionEvent event) {
        ViewSupport.clearMessage(accountClosingErrorLabel);
        Account account = closingAccountDropdown.getValue();
        String password = txtPassword.getText();
        if (account == null) {
            ViewSupport.showError(accountClosingErrorLabel, "Choose the account to close.");
            return;
        }
        if (password.isEmpty() || !password.equals(txtCPassword.getText())) {
            ViewSupport.showError(accountClosingErrorLabel, "The passwords do not match.");
            return;
        }
        try {
            controller.closeMyAccount(account, password);
            ViewSupport.showSuccess(accountClosingErrorLabel, "Account closed.");
            refreshAccounts();
        } catch (RuntimeException e) {
            ViewSupport.showError(accountClosingErrorLabel, ViewSupport.messageFor(e));
        } finally {
            txtPassword.clear();
            txtCPassword.clear();
        }
    }

    @FXML
    private void terminateUser(ActionEvent event) {
        ViewSupport.clearMessage(userCloseErrorLabel);
        if (!ViewSupport.confirm("Your profile will be deleted permanently. Continue?")) {
            return;
        }
        ViewSupport.askPassword("Enter your password to delete your profile.").ifPresent(password -> {
            try {
                controller.terminateMyProfile(password);
                SceneNavigator.SwitchScene(ViewSupport.LOGIN_FXML, "Login");
            } catch (RuntimeException e) {
                ViewSupport.showError(userCloseErrorLabel, ViewSupport.messageFor(e));
            }
        });
    }


    @FXML
    private void logOut(ActionEvent event) {
        ViewSupport.logout(controller);
    }
}
