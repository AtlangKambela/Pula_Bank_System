package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AccountStatus;
import com.pulabank.pula_bank_system.interfaces.InterestBearing;

import java.util.ArrayList;
import java.util.List;

public class InterestService {
    public List<Transaction> payMonthlyInterest(List<Account> accounts){
        List<Transaction> transactions = new ArrayList<>();
        for (Account account : accounts){
            if (!account.getStatus().equals(AccountStatus.ACTIVE)){
                continue;
            }
            if (account instanceof InterestBearing ib && account.getBalance() > 0){
                transactions.add(ib.applyInterest());
            }
        }
        return transactions;
    }
}
