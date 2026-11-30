package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.InterestBearing;
import com.pulabank.pula_bank_system.interfaces.Withdrawable;

public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {
    private static final double MONTHLY_RATE = 0.05;
    public static final double MIN_OPENING_DEPOSIT = 500;

    public InvestmentAccount(String customerId, double balance, Branch accountBranch){
        super(customerId, AccountType.INVESTMENT, requireMinimum(balance), accountBranch);
    }

    private static double requireMinimum(double balance) {
        if (balance < MIN_OPENING_DEPOSIT) {
            throw new IllegalArgumentException(String.format("An investment account needs an opening deposit of at least P%.2f (you are short P%.2f).",
                    MIN_OPENING_DEPOSIT, MIN_OPENING_DEPOSIT - balance));
        }
        return balance;
    }

    @Override
    public Transaction applyInterest(){return creditInterest(MONTHLY_RATE);}
    @Override
    public double getInterestRate(){return MONTHLY_RATE;}

    @Override
    public String getAccountType(){return AccountType.INVESTMENT.name();}

    @Override
    public Transaction withdraw(double amount, String reference){
        return performWithdrawal(amount, reference);
    }
}
