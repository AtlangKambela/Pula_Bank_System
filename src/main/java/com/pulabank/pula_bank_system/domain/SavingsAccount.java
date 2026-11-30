package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.InterestBearing;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double MONTHLY_RATE = 0.0005;

    SavingsAccount(String customerId, double balance, Branch accountBranch){
        super(customerId, AccountType.SAVINGS, balance, accountBranch);
    }

    @Override
    public Transaction applyInterest(){
        return creditInterest(MONTHLY_RATE);
    }

    @Override
    public double getInterestRate(){return MONTHLY_RATE;}

    @Override
    public String getAccountType(){
        return String.valueOf(AccountType.SAVINGS.name());
    }
}
