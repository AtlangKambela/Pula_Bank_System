package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.Withdrawable;

public class ChequeAccount extends Account implements Withdrawable {

    ChequeAccount(Customer customer, double balance, Branch accountBranch){
        super(requireEligible(customer).getCustomerId(), AccountType.CHEQUE, balance, accountBranch);
    }

    //Used only when rebuilding an existing account from the database
    ChequeAccount(String customerId, Branch accountBranch) {
        super(customerId, AccountType.CHEQUE, 0, accountBranch);
    }

    private static Customer requireEligible(Customer customer) {
        if (!customer.canOpenChequeAccount()) {
            throw new IllegalStateException("Only employed individuals can open a cheque account. Update your employer details in the Profile tab first.");
        }
        return customer;
    }

    @Override
    public String getAccountType(){return AccountType.CHEQUE.name();}

    @Override
    public Transaction withdraw(double amount, String reference){
        return performWithdrawal(amount, reference);
    }
}
