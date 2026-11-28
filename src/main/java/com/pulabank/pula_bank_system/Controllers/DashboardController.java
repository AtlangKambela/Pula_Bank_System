package com.pulabank.pula_bank_system.Controllers;

import com.pulabank.pula_bank_system.DAO.*;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.SessionManager;
import com.pulabank.pula_bank_system.domain.Transaction;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Action;

import java.util.List;

public abstract class DashboardController {
    protected SessionManager sessionManager;
    protected AccountDAO accountDAO;
    protected TransactionDAO transactionDAO;
    protected AuditLogDAO auditLogDAO;

    public boolean deposit(Account account, double amount) {

    }
    public boolean withdraw(Account account, double amount) {

    }
    public boolean openAccount(Customer customer, AccountType type, double initialDeposit){

    }
    public String closeAccount(Account account){

    }
    public List<Transaction> getTransactionHistory(Account account){

    }
    public boolean validateSession(){

    }
    public void navigateToLogIn(){

    }
    protected boolean isAuthorised(Action action){

    }
}
