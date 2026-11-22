package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.InterestBearing;
import com.pulabank.pula_bank_system.interfaces.Withdrawable;

public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {
    private static final double MONTHLY_RATE = 0.05;
     static final double MIN_OPENING_DEPOSIT = 500;

    public InvestmentAccount(String customerId, double balance, Branch accountBranch){
        if(balance < MIN_OPENING_DEPOSIT){
            throw new IllegalArgumentException("Insufficient Amount, required balance is P" + MIN_OPENING_DEPOSIT + ", you're short P " + (MIN_OPENING_DEPOSIT - balance));
        }
        super(customerId, AccountType.INVESTMENT, balance, accountBranch);
    }

    @Override
    public Transaction applyInterest(){return creditInterest(0.05);}
    @Override
    public double getInterestRate(){return MONTHLY_RATE;}

    @Override
    public String getAccountType(){return AccountType.INVESTMENT.name();}

    @Override
    public Transaction withdraw(double amount, String reference){
        return performWithdrawal(amount, reference);
    }
}
