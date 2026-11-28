package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.Withdrawable;

public class ChequeAccount extends Account implements Withdrawable {

    ChequeAccount(Customer customer, double balance, Branch accountBranch){
        if(!customer.canOpenChequeAccount()){
            throw new IllegalArgumentException("Must be employed to be able to open cheque account. UPDATE your details under the Profile Tab." );
        }

        super(customer.getCustomerId(), AccountType.CHEQUE, balance, accountBranch);

    }

    @Override
    public String getAccountType(){return AccountType.CHEQUE.name();}

    @Override
    public Transaction withdraw(double amount, String reference){
        return performWithdrawal(amount, reference);
    }
}
