package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.RegistrationController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;

public class RegistrationView {
    @FXML private TabPane tabCustomerType;          // fx:id added to the TabPane in RegisterView.fxml
    @FXML private DatePicker DPDateOfBirth;
    @FXML private DatePicker DPDateOfInception;
    @FXML private Button btnRegister;
    @FXML private Button btnToLogin;
    @FXML private TextField txtFAddress;
    @FXML private TextField txtFBusinessID;
    @FXML private TextField txtFBusinessName;
    @FXML private TextField txtFEmployerAddress;
    @FXML private TextField txtFEmployerName;
    @FXML private TextField txtFName;
    @FXML private TextField txtFOmang;
    @FXML private PasswordField txtFPasswordCR;
    @FXML private PasswordField txtFPasswordR;
    @FXML private TextField txtFPhone;
    @FXML private TextField txtFSurname;
    @FXML private TextField txtFUsername;

    private final RegistrationController controller = AppContext.registrationController();

    @FXML
    private void initialize() {
        btnRegister.setOnAction(event -> register());
        btnToLogin.setOnAction(event -> SceneNavigator.SwitchScene(ViewSupport.LOGIN_FXML, "Login"));
    }

    private void register() {
        String password = txtFPasswordR.getText();
        if (!password.equals(txtFPasswordCR.getText())) {
            ViewSupport.error("The passwords do not match.");
            return;
        }
        // Only the selected tab is read; the other tab's fields are ignored.
        boolean individual = "Individual".equals(tabCustomerType.getSelectionModel().getSelectedItem().getText());
        try {
            if (individual) {
                controller.registerIndividual(txtFUsername.getText(), password, txtFName.getText(), txtFSurname.getText(),
                        txtFOmang.getText(), txtFAddress.getText(), txtFPhone.getText(), DPDateOfBirth.getValue(),
                        txtFEmployerName.getText(), txtFEmployerAddress.getText());
            } else {
                controller.registerOrganisation(txtFUsername.getText(), password, txtFBusinessName.getText(),
                        txtFBusinessID.getText(), DPDateOfInception.getValue(), txtFAddress.getText(), txtFPhone.getText());
            }
            ViewSupport.info("Registration successful. You can now log in.");
            SceneNavigator.SwitchScene(ViewSupport.LOGIN_FXML, "Login");
        } catch (RuntimeException e) {
            ViewSupport.error(ViewSupport.messageFor(e));
        } finally {
            txtFPasswordR.clear();
            txtFPasswordCR.clear();
        }
    }
}
