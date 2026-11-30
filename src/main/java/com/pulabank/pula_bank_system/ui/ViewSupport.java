package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.DashboardController;
import com.pulabank.pula_bank_system.domain.Account;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;

import java.util.Optional;

//Screen only helpers shared by the views (dialogs, messages, amount parsing)

final class ViewSupport {
    static final String BASE = "/com/pulabank/pula_bank_system/ui/";
    static final String LOGIN_FXML = BASE + "LoginView.fxml";

    private ViewSupport() { }

    static void error(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message);
        a.setHeaderText(null);
        a.showAndWait();
    }

    static void info(String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message);
        a.setHeaderText(null);
        a.showAndWait();
    }

    static boolean confirm(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    static Optional<String> askPassword(String prompt) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Confirm your password");
        dialog.setHeaderText(prompt);
        PasswordField field = new PasswordField();
        dialog.getDialogPane().setContent(field);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == ButtonType.OK ? field.getText() : null);
        return dialog.showAndWait();
    }

    // Turns typed text into a number or throw a message the user can read.
    static double parseAmount(String text) {
        try {
            return Double.parseDouble(text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid amount, for example 500.00");
        }
    }

    static void showError(Label label, String message) {
        label.setTextFill(Color.RED);
        label.setText("◈ " + message);
    }

    static void showSuccess(Label label, String message) {
        label.setTextFill(Color.GREEN);
        label.setText("✔ " + message);
    }

    static void clearMessage(Label label) {
        label.setTextFill(Color.RED);
        label.setText("◈");
    }

    //Rule failures show their own message; anything else shows a generic one .never raw database text
    static String messageFor(RuntimeException e) {
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            return e.getMessage();
        }
        e.printStackTrace();
        return "Something went wrong. Please try again.";
    }

    static StringConverter<Account> accountConverter() {
        return new StringConverter<>() {
            @Override public String toString(Account a) {
                if (a == null) return "";
                String status = a.getStatus().name().equals("ACTIVE") ? "" : " [" + a.getStatus() + "]";
                return a.getAccountNumber() + " - " + a.getAccountType() + " - P" + String.format("%.2f", a.getBalance()) + status;
            }
            @Override public Account fromString(String s) { return null; }
        };
    }

    static void logout(DashboardController controller) {
        try {
            controller.logout();
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
        SceneNavigator.SwitchScene(LOGIN_FXML, "Login");
    }
}
