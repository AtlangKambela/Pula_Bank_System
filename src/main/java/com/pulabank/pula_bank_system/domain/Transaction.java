package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.TransactionType;

import java.time.LocalDateTime;

public record Transaction(long transactionId, String accountNumber, TransactionType type, double amount,
                          double balanceAfter, LocalDateTime timestamp, String reference) {
}
