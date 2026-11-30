package com.pulabank.pula_bank_system.controllers;

import com.pulabank.pula_bank_system.dao.AccountDAO;
import com.pulabank.pula_bank_system.dao.AuditLogDAO;
import com.pulabank.pula_bank_system.dao.TransactionDAO;
import com.pulabank.pula_bank_system.db.DatabaseConnection;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.AccountFactory;
import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.domain.Transaction;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Action;
import com.pulabank.pula_bank_system.enums.AuditAction;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.Withdrawable;

import java.util.List;


//Shared flow for every logged-in role. Each action: check session + permission, let the DOMAIN apply
//the rule, save through the DAOs in ONE database transaction, write the audit log.
//Child controllers only decide WHO may do WHAT (isAuthorised).

public abstract class DashboardController {
    protected final SessionManager sessionManager;
    protected final AccountDAO accountDAO;
    protected final TransactionDAO transactionDAO;
    protected final AuditLogDAO auditLogDAO;
    protected final DatabaseConnection db = DatabaseConnection.getInstance();

    protected DashboardController(SessionManager sessionManager, AccountDAO accountDAO,
                                  TransactionDAO transactionDAO, AuditLogDAO auditLogDAO) {
        this.sessionManager = sessionManager;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.auditLogDAO = auditLogDAO;
    }

    protected abstract boolean isAuthorised(Action action);

    // Customers may only touch their own accounts
    // staff controllers leave this empty
    protected void checkAccountAccess(Account account) { }

    protected void require(Action action) {
        if (!sessionManager.validateSession(sessionManager.getSessionId())) {
            throw new IllegalStateException("Your session has expired. Please log in again.");
        }
        if (!isAuthorised(action)) {
            throw new IllegalStateException("You are not allowed to do this.");
        }
    }

    protected void audit(AuditAction action, String details, boolean success) {
        GeneralUser user = sessionManager.getCurrentUser();
        try {
            auditLogDAO.log(AuditLogEntry.of(user == null ? null : user.getUserId(), action, details, success));
        } catch (RuntimeException e) {
            System.err.println("Could not write audit log: " + e.getMessage());
        }
    }

    public GeneralUser getCurrentUser() {
        return sessionManager.getCurrentUser();
    }



    // money

    public Transaction deposit(Account account, double amount, String reference) {
        require(Action.DEPOSIT);
        checkAccountAccess(account);
        Transaction saved = persist(account, account.deposit(amount, reference));
        audit(AuditAction.DEPOSIT, String.format("Deposit of P%.2f into %s", amount, account.getAccountNumber()), true);
        return saved;
    }

    public Transaction deposit(Account account, double amount) {
        return deposit(account, amount, "Deposit");
    }

    public Transaction withdraw(Account account, double amount, String reference) {
        require(Action.WITHDRAW);
        checkAccountAccess(account);
        if (!(account instanceof Withdrawable w)) {
            throw new IllegalStateException(account.getAccountType() + " accounts do not allow withdrawals.");
        }
        Transaction saved = persist(account, w.withdraw(amount, reference));
        audit(AuditAction.WITHDRAWAL, String.format("Withdrawal of P%.2f from %s", amount, account.getAccountNumber()), true);
        return saved;
    }

    public Transaction withdraw(Account account, double amount) {
        return withdraw(account, amount, "Withdrawal");
    }

    //Both writes succeed or neither does (atomic)
    protected Transaction persist(Account account, Transaction transaction) {
        return db.inTransaction(() -> {
            accountDAO.update(account);
            return transactionDAO.save(transaction);
        });
    }

    // ------------------------------------------------------------------ accounts

    public Account openAccount(Customer customer, AccountType type, Branch branch, double initialDeposit) {
        require(Action.OPEN_ACCOUNT);
        Account account = AccountFactory.create(type, customer, initialDeposit, branch);   // enforces the opening rules
        account.recordOpeningDeposit();
        db.inTransaction(() -> {
            accountDAO.save(account);
            for (Transaction t : account.getTransactions()) {
                transactionDAO.save(t);
            }
            return null;
        });
        audit(AuditAction.OPEN_ACCOUNT, String.format("Opened %s account %s with P%.2f", type, account.getAccountNumber(), initialDeposit), true);
        return account;
    }

    public void closeAccount(Account account) {
        require(Action.CLOSE_ACCOUNT);
        checkAccountAccess(account);
        account.closeAccount();                    // domain rule: balance must be zero
        accountDAO.update(account);
        audit(AuditAction.CLOSE_ACCOUNT, "Closed account " + account.getAccountNumber(), true);
    }

    public List<Account> getAccountsOf(Customer customer) {
        require(Action.VIEW_BALANCE);
        return accountDAO.findByCustomer(customer.getCustomerId());
    }

    public List<Transaction> getTransactionHistory(Account account) {
        require(Action.VIEW_HISTORY);
        checkAccountAccess(account);
        return transactionDAO.findByAccount(account.getAccountNumber());
    }

    public String generateStatement(Account account) {
        return account.generateStatement(getTransactionHistory(account));
    }



    // session
    public void logout() {
        audit(AuditAction.LOGOUT, "Logged out", true);
        sessionManager.endSession();
    }
}
