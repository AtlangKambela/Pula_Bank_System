package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountStatus;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.TransactionType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Account {
    private final String customerId;
    private final String accountNumber;
    private final AccountType accountType;
    private AccountStatus status;
    private double balance;
    private final LocalDate dateOpened;
    private final Branch accountBranch;
    private final List<Transaction> transactions = new ArrayList<>();

    public Account(String customerId, AccountType accountType, double balance, Branch accountBranch) {
        this.customerId = customerId;
        this.accountType = accountType;
        this.accountNumber = "12345678910";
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
    //TODO --- 2. ADMIN TO EITHER CLOSE OR BLOCK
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

    public String generateStatement(ArrayList<Transaction> transactions) {
        StringBuilder statement = new StringBuilder();

        //HEADER
        statement.append(String.format("%-15s %-18s %-18s %-12s %-15s %-20s %-15s, %n", "TransactionId", "Account Number", "Transaction Type", "Amount",
                "Balance After", "Timestamp", "Reference"));

        statement.append(String.format("%n%n"));

        //CONTENTS
        for (Transaction transaction : transactions) {
            statement.append(String.format("%-15s %-18s %-18s %-12.2f %-15.2f %-20s %-15s, %n", transaction.transactionId(), transaction.accountNumber(),
                    transaction.type(), transaction.amount(), transaction.balanceAfter(),transaction.timestamp(), transaction.reference()));
        }

        return statement.toString();
    }

    public boolean closeAccount(){
        if (status == AccountStatus.BLOCKED) {
            throw new IllegalStateException("Account is currently BLOCKED.");
        }

        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account already CLOSED.");
        }
        AccountStatus status = AccountStatus.CLOSED;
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
