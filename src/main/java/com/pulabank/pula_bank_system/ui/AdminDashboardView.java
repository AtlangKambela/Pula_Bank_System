package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.AdminDashboardController;
import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.domain.Transaction;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.Role;
import com.pulabank.pula_bank_system.enums.SearchFilters;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.util.StringConverter;

import java.util.List;
import java.util.function.Function;

public class AdminDashboardView {
    @FXML private ComboBox<GeneralUser> dropdownUserSelect;      // delete
    @FXML private ComboBox<GeneralUser> dropdownUserSelect1;     // unlock (locked users only)
    @FXML private ComboBox<GeneralUser> dropdownUserSelect2;     // audit log filter
    @FXML private TableView<AuditLogEntry> auditTable;
    @FXML private Label ErrorLabel;
    @FXML private TextField txtLoadCustomer1;
    @FXML private ToggleGroup TypeOfUser;
    @FXML private TextArea resultsView;
    @FXML private Label accountClosingErrorLabel;
    @FXML private ChoiceBox<AccountType> dropdownFilterAccountType;
    @FXML private TextField txtName;
    @FXML private TextField txtSurname;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label labelFormErrors;
    @FXML private ComboBox<Role> staffRole;
    @FXML private ComboBox<Branch> branch;
    @FXML private Label welcomeLabel1;

    private final AdminDashboardController controller = AppContext.adminController();

    @FXML
    private void initialize() {
        StringConverter<GeneralUser> userText = new StringConverter<>() {
            @Override public String toString(GeneralUser u) {
                return u == null ? "" : u.getUsername() + " (" + u.getRole() + (u.isLocked() ? ", locked" : "") + ")";
            }
            @Override public GeneralUser fromString(String s) { return null; }
        };
        dropdownUserSelect.setConverter(userText);
        dropdownUserSelect1.setConverter(userText);
        dropdownUserSelect2.setConverter(userText);

        // The staff form's name and username boxes are read-only in the FXML; they must be typeable here.
        txtName.setEditable(true);
        txtUsername.setEditable(true);
        txtLoadCustomer1.setEditable(true);
        staffRole.setItems(FXCollections.observableArrayList(Role.TELLER, Role.ADMINISTRATOR));
        branch.setItems(FXCollections.observableArrayList(Branch.values()));
        dropdownFilterAccountType.setItems(FXCollections.observableArrayList(AccountType.values()));

        setUpAuditColumns();
        dropdownUserSelect2.valueProperty().addListener((obs, oldUser, newUser) -> refreshAudit());
        ViewSupport.clearMessage(ErrorLabel);
        ViewSupport.clearMessage(accountClosingErrorLabel);
        ViewSupport.clearMessage(labelFormErrors);

        try {
            welcomeLabel1.setText("Welcome, " + controller.getCurrentUser().getDisplayName());
            refreshUsers();
            refreshAudit();
        } catch (RuntimeException e) {
            ViewSupport.error(ViewSupport.messageFor(e));
        }
    }







    // tables and lists

    private void setUpAuditColumns() {
        List<Function<AuditLogEntry, String>> getters = List.of(
                e -> String.valueOf(e.logId()),
                e -> e.userId() == null ? "-" : e.userId(),
                e -> e.action() + (e.success() ? "" : " (failed)"),
                AuditLogEntry::details,
                e -> e.timestamp().toString().replace('T', ' ').substring(0, 19));
        for (int i = 0; i < getters.size() && i < auditTable.getColumns().size(); i++) {
            Function<AuditLogEntry, String> getter = getters.get(i);
            @SuppressWarnings("unchecked")
            TableColumn<AuditLogEntry, String> column = (TableColumn<AuditLogEntry, String>) auditTable.getColumns().get(i);
            column.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        }
    }

    private void refreshUsers() {
        dropdownUserSelect.getItems().setAll(controller.getAllUsers());
        dropdownUserSelect1.getItems().setAll(controller.getLockedUsers());
        dropdownUserSelect2.getItems().setAll(controller.getAllUsers());
        dropdownUserSelect.setValue(null);
        dropdownUserSelect1.setValue(null);
    }

    private void refreshAudit() {
        try {
            GeneralUser filter = dropdownUserSelect2.getValue();
            auditTable.getItems().setAll(filter == null ? controller.getAuditLog() : controller.getAuditLogFor(filter.getUserId()));
        } catch (RuntimeException e) {
            ViewSupport.showError(ErrorLabel, ViewSupport.messageFor(e));
        }
    }





    //handlers

    @FXML
    private void unblockUser(ActionEvent event) {
        ViewSupport.clearMessage(ErrorLabel);
        GeneralUser user = dropdownUserSelect1.getValue();
        if (user == null) {
            ViewSupport.showError(ErrorLabel, "Choose a locked user to unlock.");
            return;
        }
        try {
            controller.unlockUser(user.getUserId());
            ViewSupport.showSuccess(ErrorLabel, user.getUsername() + " unlocked.");
            refreshUsers();
            refreshAudit();
        } catch (RuntimeException e) {
            ViewSupport.showError(ErrorLabel, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void deleteUser(ActionEvent event) {
        ViewSupport.clearMessage(ErrorLabel);
        GeneralUser user = dropdownUserSelect.getValue();
        if (user == null) {
            ViewSupport.showError(ErrorLabel, "Choose a user to delete.");
            return;
        }
        if (!ViewSupport.confirm("Delete " + user.getUsername() + "? This cannot be undone.")) {
            return;
        }
        try {
            controller.deleteUser(user);
            ViewSupport.showSuccess(ErrorLabel, user.getUsername() + " deleted.");
            refreshUsers();
            refreshAudit();
        } catch (RuntimeException e) {
            ViewSupport.showError(ErrorLabel, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void searchCustomer(ActionEvent event) {
        ViewSupport.clearMessage(ErrorLabel);
        try {
            List<Customer> found = controller.searchCustomers(null, txtLoadCustomer1.getText());
            StringBuilder sb = new StringBuilder();
            for (Customer c : found) {
                sb.append(String.format("#%s  %s  | %s | %s | user %s%s%n", c.getCustomerId(), c.getDisplayName(),
                        c.getPhoneNumber(), c.getAddress(), c.getUsername(), c.isLocked() ? " [LOCKED]" : ""));
            }
            resultsView.setText(found.isEmpty() ? "No customers found." : sb.toString());
        } catch (RuntimeException e) {
            ViewSupport.showError(ErrorLabel, ViewSupport.messageFor(e));
        }
    }



    @FXML
    private void closeAccount(ActionEvent event) {
        payInterest(event);
    }

    @FXML
    private void payInterest(ActionEvent event) {
        ViewSupport.clearMessage(accountClosingErrorLabel);
        if (!ViewSupport.confirm("Pay this month's interest to all active savings and investment accounts?")) {
            return;
        }
        try {
            List<Transaction> paid = controller.payInterest();
            double total = paid.stream().mapToDouble(Transaction::amount).sum();
            ViewSupport.showSuccess(accountClosingErrorLabel,
                    String.format("Interest paid to %d accounts (total P%.2f).", paid.size(), total));
            refreshAudit();
        } catch (RuntimeException e) {
            ViewSupport.showError(accountClosingErrorLabel, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void createStaff(ActionEvent event) {
        ViewSupport.clearMessage(labelFormErrors);
        try {
            controller.createStaffUser(txtUsername.getText(), txtPassword.getText(), staffRole.getValue(),
                    txtName.getText(), txtSurname.getText(), branch.getValue());
            clearForm(event);
            ViewSupport.showSuccess(labelFormErrors, "Staff user created.");
            refreshUsers();
            refreshAudit();
        } catch (RuntimeException e) {
            ViewSupport.showError(labelFormErrors, ViewSupport.messageFor(e));
        }
    }

    @FXML
    private void clearForm(ActionEvent event) {
        txtName.clear();
        txtSurname.clear();
        txtUsername.clear();
        txtPassword.clear();
        staffRole.setValue(null);
        branch.setValue(null);
        ViewSupport.clearMessage(labelFormErrors);
    }

    @FXML
    private void logOut(ActionEvent event) {
        ViewSupport.logout(controller);
    }
}
