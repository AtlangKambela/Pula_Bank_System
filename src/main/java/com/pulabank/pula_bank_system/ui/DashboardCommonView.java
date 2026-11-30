package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.DashboardController;
import com.pulabank.pula_bank_system.domain.Account;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.List;

// Shared block (account selector, balance, history, deposit/withdraw) used by the customer and teller screens.
public class DashboardCommonView {
    @FXML private ComboBox<Account> accountSelector;
    @FXML private TextField amountField;
    @FXML private Label balanceLabel;
    @FXML private TextArea transactionHistoryArea;

    private DashboardController controller;      // the host screen hands us its role's control class

    public void setController(DashboardController controller) {
        this.controller = controller;
    }

    @FXML
    private void initialize() {
        accountSelector.setConverter(ViewSupport.accountConverter());
        accountSelector.valueProperty().addListener((obs, oldAccount, newAccount) -> {
            refreshBalance();
            transactionHistoryArea.clear();
        });
        refreshBalance();
    }

    //Fills the dropdown, keeping the same account selected if it is still in the list.
    public void showAccounts(List<Account> accounts) {
        String keep = accountSelector.getValue() == null ? null : accountSelector.getValue().getAccountNumber();
        accountSelector.getItems().setAll(accounts);
        Account toSelect = null;
        for (Account a : accounts) {
            if (a.getAccountNumber().equals(keep)) toSelect = a;
        }
        if (toSelect == null && !accounts.isEmpty()) toSelect = accounts.get(0);
        accountSelector.setValue(toSelect);
        refreshBalance();
    }

    public void clear() {
        accountSelector.getItems().clear();
        accountSelector.setValue(null);
        transactionHistoryArea.clear();
        amountField.clear();
        refreshBalance();
    }

    @FXML
    private void submitDeposit(ActionEvent event) {
        transact(true);
    }

    @FXML
    private void submitWithdrawal(ActionEvent event) {
        transact(false);
    }

    @FXML
    private void clearAmountField(ActionEvent event) {
        amountField.clear();
    }

    @FXML
    private void showTransactionHistory(ActionEvent event) {
        Account account = accountSelector.getValue();
        if (account == null) {
            ViewSupport.error("Select an account first.");
            return;
        }
        showHistory(account);
    }

    private void transact(boolean deposit) {
        Account account = accountSelector.getValue();
        if (account == null) {
            ViewSupport.error("Select an account first.");
            return;
        }
        try {
            double amount = ViewSupport.parseAmount(amountField.getText());
            if (deposit) {
                controller.deposit(account, amount);
            } else {
                controller.withdraw(account, amount);
            }
            amountField.clear();
            refreshBalance();
            showHistory(account);
        } catch (RuntimeException e) {
            ViewSupport.error(ViewSupport.messageFor(e));
        }
    }

    private void showHistory(Account account) {
        try {
            transactionHistoryArea.setText(controller.generateStatement(account));
        } catch (RuntimeException e) {
            ViewSupport.error(ViewSupport.messageFor(e));
        }
    }

    private void refreshBalance() {
        Account a = accountSelector.getValue();
        balanceLabel.setText(a == null ? "Remaining Balance: BWP 0.00" : String.format("Remaining Balance: BWP %.2f", a.getBalance()));
    }
}
