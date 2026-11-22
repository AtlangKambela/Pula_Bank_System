package com.pulabank.pula_bank_system.interfaces;

import com.pulabank.pula_bank_system.domain.Transaction;

public interface InterestBearing {
    Transaction applyInterest();
    double getInterestRate();
}
