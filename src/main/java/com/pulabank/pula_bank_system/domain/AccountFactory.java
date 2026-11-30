package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountStatus;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;

import java.time.LocalDate;

public final class AccountFactory {
    private AccountFactory() { }

    //Opens a NEW account. Enforces the opening rules (investment minimum, cheque eligibility)
    public static Account create(AccountType type, Customer customer, double initialDeposit, Branch branch) {
        if (type == null || customer == null || branch == null) {
            throw new IllegalArgumentException("Account type, customer and branch are required.");
        }
        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Opening deposit cannot be negative.");
        }
        return switch (type) {
            case SAVINGS -> new SavingsAccount(customer.getCustomerId(), initialDeposit, branch);
            case INVESTMENT -> new InvestmentAccount(customer.getCustomerId(), initialDeposit, branch);
            case CHEQUE -> new ChequeAccount(customer, initialDeposit, branch);
        };
    }

    // Rebuilds an EXISTING account from a database row (no opening rules are re-checked)
    public static Account restore(AccountType type, String customerId, String accountNumber, AccountStatus status,
                                  double balance, LocalDate dateOpened, Branch branch) {
        Account account = switch (type) {
            case SAVINGS -> new SavingsAccount(customerId, 0, branch);
            case INVESTMENT -> new InvestmentAccount(customerId, InvestmentAccount.MIN_OPENING_DEPOSIT, branch);
            case CHEQUE -> new ChequeAccount(customerId, branch);
        };
        account.restoreState(accountNumber, status, balance, dateOpened);
        return account;
    }
}
