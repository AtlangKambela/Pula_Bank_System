package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.LoginController;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.util.ResourceBundle;


public class LoginView {

    private final LoginController loginController = AppContext.loginController();

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button btnToRegister;

    @FXML
    public TextField txtLoginUsername;

    @FXML
    public Label loginUsernameLabel;

    @FXML
    public Label LabelLoginPassword;

    @FXML
    public PasswordField txtLoginPassword;

    @FXML
    public Label LabelError;

    @FXML
    public Button btnLogin;

    @FXML
    void initialize() {
        LabelError.setText("");

        btnToRegister.setOnAction(event -> {
            SceneNavigator.SwitchScene("/com/pulabank/pula_bank_system/ui/RegisterView.fxml", "Register");
        });

        btnLogin.setOnAction(event -> login());
        btnLogin.setDefaultButton(true);

    }

    public void login() {
        LabelError.setText("");

        String username = txtLoginUsername.getText().trim();
        String password = txtLoginPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            LabelError.setText("Enter your username and password.");
            return;
        }

        try {
            GeneralUser user = loginController.authenticateUser(username, password);
            openDashboardFor(user);
        } catch (IllegalArgumentException | IllegalStateException e) {
            LabelError.setText(e.getMessage());
        } catch (RuntimeException e) {
            LabelError.setText("Something went wrong. Please try again.");
        } finally {
            txtLoginPassword.clear();
        }
    }

    private void openDashboardFor(GeneralUser user) {
        switch (user.getRole()) {
            case CUSTOMER      -> SceneNavigator.SwitchScene("/com/pulabank/pula_bank_system/ui/CustomerDashboard.fxml", "Pula Bank - Customer");
            case TELLER        -> SceneNavigator.SwitchScene("/com/pulabank/pula_bank_system/ui/TellerDashboard.fxml", "Pula Bank - Teller");   // TODO: build this screen
            case ADMINISTRATOR -> SceneNavigator.SwitchScene("/com/pulabank/pula_bank_system/ui/AdminDashboard.fxml", "Pula Bank - Admin");
        }
    }


}