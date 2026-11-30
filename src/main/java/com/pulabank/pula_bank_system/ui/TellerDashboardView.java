package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.TellerDashboardController;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.SearchFilters;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TellerDashboardView {
    @FXML private DashboardCommonView commonController;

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
    @FXML private Label welcomeLabel;
    @FXML private Label welcomeLabel1;

    // The four search boxes (one per tab) and their filter dropdowns
    @FXML private TextField txtLoadCustomer1;
    @FXML private ChoiceBox<SearchFilters> dropdownFilterCustomer2;
    @FXML private TextField txtLoadCustomer;
    @FXML private ChoiceBox<SearchFilters> dropdownFilterCustomer1;
    @FXML private TextField txtLoadCustomerInApplication1;
    @FXML private ChoiceBox<SearchFilters> dropdownFilterCustomer3;
    @FXML private TextField txtLoadCustomerInApplication;
    @FXML private ChoiceBox<SearchFilters> dropdownFilterCustomer;

    private final TellerDashboardController controller = AppContext.tellerController();
    private Customer selectedCustomer;

    @FXML
    private void initialize() {
        for (ChoiceBox<SearchFilters> box : List.of(dropdownFilterCustomer, dropdownFilterCustomer1,
                dropdownFilterCustomer2, dropdownFilterCustomer3)) {
            box.setItems(FXCollections.observableArrayList(SearchFilters.values()));
            box.setValue(SearchFilters.NAME);
        }
        openAccDropdown.setItems(FXCollections.observableArrayList(AccountType.values()));
        branchDropdown.setItems(FXCollections.observableArrayList(Branch.values()));
        closingAccountDropdown.setConverter(ViewSupport.accountConverter());
        DPDates.setDisable(true);

        employmentStatus.selectedToggleProperty().addListener(
                (obs, oldToggle, newToggle) -> setEmployerFieldsEnabled(newToggle == radioEmployed));
        setEmployerFieldsEnabled(false);

        txtOpeningDeposit.setEditable(false);
        openAccDropdown.valueProperty().addListener((obs, oldType, newType) -> {
            txtOpeningDeposit.setEditable(newType != null);
            txtOpeningDeposit.setPromptText(newType == AccountType.INVESTMENT ? "Minimum P500.00" : "P0.00");
        });

        ViewSupport.clearMessage(labelFormErrors);
        ViewSupport.clearMessage(accountOpeningErrorLabel);
        ViewSupport.clearMessage(accountClosingErrorLabel);

        commonController.setController(controller);
        String welcome = "Welcome, " + controller.welcomeName();
        welcomeLabel.setText(welcome);
        welcomeLabel1.setText(welcome);
    }

    // ------------------------------------------------------------------ search

    // All four SEARCH buttons call this: it uses whichever search box has text in it.
    @FXML
    private void searchCustomer(ActionEvent event) {
        String text;
        SearchFilters filter;
        if (!txtLoadCustomer1.getText().isBlank()) {
            text = txtLoadCustomer1.getText(); filter = dropdownFilterCustomer2.getValue();
        } else if (!txtLoadCustomer.getText().isBlank()) {
            text = txtLoadCustomer.getText(); filter = dropdownFilterCustomer1.getValue();
        } else if (!txtLoadCustomerInApplication1.getText().isBlank()) {
            text = txtLoadCustomerInApplication1.getText(); filter = dropdownFilterCustomer3.getValue();
        } else if (!txtLoadCustomerInApplication.getText().isBlank()) {
            text = txtLoadCustomerInApplication.getText(); filter = dropdownFilterCustomer.getValue();
        } else {
            ViewSupport.error("Type something to search for.");
            return;
        }
        try {
            List<Customer> found = controller.searchCustomers(filter, text);
            if (found.isEmpty()) {
                ViewSupport.error("No customers found.");
                return;
            }
            Customer chosen = found.size() == 1 ? found.get(0) : pick(found);
            if (chosen != null) {
                loadCustomer(chosen);
            }
        } catch (RuntimeException e) {
            ViewSupport.error(ViewSupport.messageFor(e));
        }
    }

    private Customer pick(List<Customer> customers) {
        Map<String, Customer> options = new LinkedHashMap<>();
        for (Customer c : customers) {
            options.put("#" + c.getCustomerId() + "  " + c.getDisplayName() + "  (" + c.getPhoneNumber() + ")", c);
        }
        ChoiceDialog<String> dialog = new ChoiceDialog<>(options.keySet().iterator().next(), options.keySet());
        dialog.setTitle("Several customers found");
        dialog.setHeaderText("Choose the customer");
        return dialog.showAndWait().map(options::get).orElse(null);
    }

    private void loadCustomer(Customer customer) {
        selectedCustomer = customer;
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
            txtSurname.clear();
            txtOmang.setText(org.getBusinessId());
            DPDates.setValue(org.getDateOfInception());
        }
        refreshAccounts();
    }

    private void refreshAccounts() {
        if (selectedCustomer == null) return;
        List<Account> accounts = controller.getAccountsOf(selectedCustomer);
        closingAccountDropdown.getItems().setAll(accounts);
        commonController.showAccounts(accounts);
    }

    private boolean hasCustomer(Label messageLabel) {
        if (selectedCustomer == null) {
            ViewSupport.showError(messageLabel, "Search for and load a customer first.");
            return false;
        }
        return true;
    }

    private void setEmployerFieldsEnabled(boolean enabled) {
        txtEmployerName.setDisable(!enabled);
        txtEmployeerAddress.setDisable(!enabled);
        if (!enabled) {
            txtEmployerName.clear();
            txtEmployeerAddress.clear();
        }
    }





    //handlers

    @FXML
    private void updateDetails(ActionEvent event) {
        ViewSupport.clearMessage(labelFormErrors);
        if (!hasCustomer(labelFormErrors)) return;
        if (radioEmployed.isSelected() && (txtEmployerName.getText().isBlank() || txtEmployeerAddress.getText().isBlank())) {
            ViewSupport.showError(labelFormErrors, "Enter both the company name and the company address.");
            return;
        }
        try {
            controller.updateCustomerDetails(selectedCustomer, txtAddress.getText(), txtPhone.getText(), txtSurname.getText(),
                    txtEmployerName.getText(), txtEmployeerAddress.getText(), txtUpdatePassword.getText());
            ViewSupport.showSuccess(labelFormErrors, "Customer details updated.");
            txtUpdatePassword.clear();
        } catch (RuntimeException e) {
            ViewSupport.showError(labelFormErrors, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void clearForm(ActionEvent event) {
        if (selectedCustomer != null) {
            loadCustomer(selectedCustomer);
        }
        ViewSupport.clearMessage(labelFormErrors);
    }

    @FXML
    private void openAccount(ActionEvent event) {
        ViewSupport.clearMessage(accountOpeningErrorLabel);
        if (!hasCustomer(accountOpeningErrorLabel)) return;
        AccountType type = openAccDropdown.getValue();
        Branch branch = branchDropdown.getValue();
        if (type == null || branch == null) {
            ViewSupport.showError(accountOpeningErrorLabel, "Pick an account type and a branch.");
            return;
        }
        try {
            double deposit = txtOpeningDeposit.getText().isBlank() ? 0 : ViewSupport.parseAmount(txtOpeningDeposit.getText());
            Account account = controller.openAccount(selectedCustomer, type, branch, deposit);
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
        if (!hasCustomer(accountClosingErrorLabel)) return;
        Account account = closingAccountDropdown.getValue();
        if (account == null) {
            ViewSupport.showError(accountClosingErrorLabel, "Choose the account to close.");
            return;
        }
        try {
            controller.closeAccount(account);
            ViewSupport.showSuccess(accountClosingErrorLabel, "Account closed.");
            refreshAccounts();
        } catch (RuntimeException e) {
            ViewSupport.showError(accountClosingErrorLabel, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void logOut(ActionEvent event) {
        ViewSupport.logout(controller);
    }
}
