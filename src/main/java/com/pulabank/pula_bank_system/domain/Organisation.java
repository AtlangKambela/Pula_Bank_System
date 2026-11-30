package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Role;

import java.time.LocalDate;

public class Organisation extends Customer{
    private String businessName;
    private final String businessId;
    private final LocalDate dateOfInception;

    public Organisation(String username, String passwordHash, Role role, boolean locked, String address, String phoneNumber, String businessName, String businessId, LocalDate dateOfInception) {
        super(username, passwordHash, role, locked, address, phoneNumber);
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

    @Override
    public boolean canOpenChequeAccount(){
        return false;   // requirement: cheque accounts are limited to employed individuals
    }

    @Override
    public String getDisplayName() { return businessName; }
}
