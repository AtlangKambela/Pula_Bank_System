package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Role;

import java.time.LocalDate;

public class Individual extends Customer {
    private final String name;
    private String surname;
    private boolean employed;
    private final String omangId;
    private final LocalDate dateOfBirth;

    public Individual(String userId, String username, String passwordHash, Role role, boolean locked, String customerId, String address, String phoneNumber, String name, String surname, String omangId, LocalDate dateOfBirth){
        super(userId, username, passwordHash, role, locked, customerId, address, phoneNumber);
        this.name = name;
        this.surname = surname;
        this.omangId = omangId;
        this.dateOfBirth = dateOfBirth;
    }

    public void updateSurname(String surname) {
        this.surname = surname;
    }

    public String getSurname() {
        return surname;
    }

    public boolean isEmployed() {
        return employed;
    }

    public void setEmployed(boolean employed) {
        this.employed = employed;
    }

    public String getOmangId() {
        return omangId;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getName() {
        return name;
    }

//    @Override
//    public boolean canOpenChequeAccount() {
//        return false;//TODO Implement
//    }
}
