package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.Role;
import javafx.event.ActionEvent;
import javafx.scene.control.*;

public class AdminDashboardView {
    public ComboBox<GeneralUser> dropdownUserSelect;

    public ComboBox<GeneralUser> dropdownUserSelect1;

    public ComboBox<GeneralUser> dropdownUserSelect2;

    public TableView<AuditLogEntry> auditTable;

    public Label ErrorLabel;

    public TextField txtLoadCustomer1;

    public ToggleGroup TypeOfUser;

    public TextArea resultsView;

    public Label accountClosingErrorLabel;

    public ChoiceBox<AccountType> dropdownFilterAccountType;

    public TextField txtName;

    public TextField txtSurname;

    public TextField txtUsername;

    public PasswordField txtPassword;

    public Label labelFormErrors;

    public ComboBox<Role> staffRole;

    public ComboBox<Branch> branch;

    public Label welcomeLabel1;

    public void deleteUser(ActionEvent actionEvent) {
    }

    public void unblockUser(ActionEvent actionEvent) {
    }

    public void searchCustomer(ActionEvent actionEvent) {
    }

    public void closeAccount(ActionEvent actionEvent) {
    }

    public void createStaff(ActionEvent actionEvent) {
    }

    public void clearForm(ActionEvent actionEvent) {

    }

    public void logOut(ActionEvent actionEvent) {
    }
}
