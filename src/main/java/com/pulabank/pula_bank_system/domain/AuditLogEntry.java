package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.AuditAction;

import java.time.LocalDateTime;

public record AuditLogEntry(long logId, String userId, AuditAction action, String details, boolean success, LocalDateTime timestamp) {

    // compact constructor: validation runs on every construction
    public AuditLogEntry {
        if (action == null) throw new IllegalArgumentException("Action is required");
        if (timestamp == null) timestamp = LocalDateTime.now();
        if (details == null) details = "";
    }

    // convenience factory: id 0 until the database generates it
    public static AuditLogEntry of(String userId, AuditAction action, String details, boolean success) {
        return new AuditLogEntry(0, userId, action, details, success, LocalDateTime.now());
    }
}
