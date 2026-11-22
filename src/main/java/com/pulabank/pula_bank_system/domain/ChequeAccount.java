package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.Withdrawable;

public class ChequeAccount extends Account implements Withdrawable {
    private String employerName;
    private String employerAddress;

    ChequeAccount(String customerId, double balance, Branch accountBranch, String employerName, String employerAddress){
        super(customerId, AccountType.CHEQUE, balance, accountBranch);
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    public String getEmployerName() {
        return employerName;
    }

    public void setEmployerName(String employerName) {
        this.employerName = employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }

    public void setEmployerAddress(String employerAddress) {
        this.employerAddress = employerAddress;
    }

    @Override
    public String getAccountType(){return AccountType.CHEQUE.name();}

    @Override
    public Transaction withdraw(double amount, String reference){
        return performWithdrawal(amount, reference);
    }
}
