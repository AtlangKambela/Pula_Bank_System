package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountStatus;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.TransactionType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class Account {
    private final String customerId;
    private String accountNumber;
    private final AccountType accountType;
    private AccountStatus status;
    private double balance;
    private LocalDate dateOpened;
    private final Branch accountBranch;
    private final List<Transaction> transactions = new ArrayList<>();

    public Account(String customerId, AccountType accountType, double balance, Branch accountBranch) {
        this.customerId = customerId;
        this.accountType = accountType;
        this.accountNumber = String.valueOf(ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L));
        this.status = AccountStatus.ACTIVE;
        this.balance = balance;
        this.dateOpened = LocalDate.now();
        this.accountBranch = accountBranch;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public AccountStatus getStatus() {
        return status;
    }

    //TODO --- 1. 6 MONTHS WITH ZERO ACTIVITY CHANGES STATE TO INACTIVE

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public LocalDate getDateOpened() {
        return dateOpened;
    }

    public Branch getAccountBranch() {
        return accountBranch;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    //only AccountFactory uses this to rebuild an account from the database
    void restoreState(String accountNumber, AccountStatus status, double balance, LocalDate dateOpened) {
        this.accountNumber = accountNumber;
        this.status = status;
        this.balance = balance;
        this.dateOpened = dateOpened;
    }

    // Records the opening deposit as the account's first transaction called once, right after creation
    public Transaction recordOpeningDeposit() {
        if (balance <= 0) {
            return null;
        }
        return recordTransaction(TransactionType.DEPOSIT, balance, balance, "Opening deposit");
    }

    public Transaction deposit(double amount) {
        return deposit(amount, "N/A");
    }

    public Transaction deposit(double amount, String reference) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        else if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account status must be ACTIVE.");
        }
        else {
            adjustBalance(amount);
            return recordTransaction(TransactionType.DEPOSIT, amount, this.balance, reference);
        }
    }

    protected void adjustBalance(double delta){
            balance += delta;
    }

    protected Transaction recordTransaction(TransactionType type, double amount, double balanceAfter, String reference) {
        //TODO ADD AUTO INCREMENT ON THE DB FOR THE ID
        Transaction transact = new Transaction(0, this.accountNumber, type, amount, balanceAfter, LocalDateTime.now(), reference);

        transactions.add(transact);

        return transact;
    }

    public String generateStatement(List<Transaction> history) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Statement for account %s (%s, %s)%n", accountNumber, getAccountType(), accountBranch));
        sb.append(String.format("%-6s %-20s %-10s %12s %14s  %s%n", "ID", "Date", "Type", "Amount", "Balance", "Reference"));
        for (Transaction t : history) {
            sb.append(String.format("%-6d %-20s %-10s %12.2f %14.2f  %s%n", t.transactionId(),
                    t.timestamp().toString().replace('T', ' ').substring(0, 19), t.type(), t.amount(), t.balanceAfter(),
                    t.reference() == null ? "" : t.reference()));
        }
        sb.append(String.format("%nClosing balance: BWP %.2f%n", balance));
        return sb.toString();
    }

    public boolean closeAccount(){
        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account already CLOSED.");
        }
        if (status == AccountStatus.BLOCKED) {
            throw new IllegalStateException("Account is currently BLOCKED.");
        }
        if (Math.abs(balance) > 0.005) {
            throw new IllegalStateException(String.format("An account can only be closed when its balance is zero (current balance: P%.2f).", balance));
        }
        status = AccountStatus.CLOSED;
        return true;
    }

    public boolean block(){
        if (status == AccountStatus.BLOCKED) {
            throw new IllegalStateException("This Account is already BLOCKED.");
        }
        else if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot BLOCK Account! Account is already set for CLOSURE.");
        }
        status = AccountStatus.BLOCKED;
        return true;
    }

    protected Transaction performWithdrawal(double amount) {
        return performWithdrawal(amount, "N/A");
    }

    protected Transaction performWithdrawal(double amount, String reference){
        return switch (status) {
            case ACTIVE ->{
                if(amount <= 0){
                    throw new IllegalArgumentException("Withdrawal Amount must be greater than 0.");
                }else if(amount > balance){
                    throw new IllegalArgumentException("Withdrawal Amount must not be greater than balance.");
                }
                adjustBalance(-amount);
                yield recordTransaction(TransactionType.WITHDRAW, amount, this.balance, reference);
            }
            default -> throw new IllegalStateException(String.format("This Account is %s.", status));
        };
    }

    protected Transaction creditInterest(double rate) {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account not ACTIVE.");
        }
        double interest = Math.round(balance * rate * 100) / 100.0;   // round to 2 decimals
        adjustBalance(interest);

        String message = String.format("Monthly interest of %.2f%% applied", rate * 100);

        return recordTransaction(TransactionType.INTEREST, interest, this.balance, message);
    }

    public abstract String getAccountType();
}
