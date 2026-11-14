package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Role;

import java.time.LocalDate;

public class Organisation extends Customer{
    private String businessName;
    private final String businessId;
    private final LocalDate dateOfInception;

    public Organisation(String userId, String username, String passwordHash, Role role, boolean locked, String customerId, String address, String phoneNumber, String businessName, String businessId, LocalDate dateOfInception) {
        super(userId, username, passwordHash, role, locked, customerId, address, phoneNumber);
        this.businessName = businessName;
        this.businessId = businessId;
        this.dateOfInception = dateOfInception;
    }

    public String getBusinessName() {
        return businessName;
    }
    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }
    public String getBusinessId() {
        return businessId;
    }

    public LocalDate getDateOfInception() {
        return dateOfInception;
    }
}
