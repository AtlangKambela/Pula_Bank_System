package com.pulabank.pula_bank_system.interfaces;

import com.pulabank.pula_bank_system.domain.Transaction;

public interface Withdrawable {
    Transaction withdraw(double amount, String reference);
}
