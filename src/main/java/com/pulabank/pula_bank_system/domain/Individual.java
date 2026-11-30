package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Role;

import java.time.LocalDate;

public class Individual extends Customer {
    private final String name;
    private String surname;
    private String employerName;
    private String employerAddress;
    private final String omangId;
    private final LocalDate dateOfBirth;


    public Individual(String username, String passwordHash, Role role, boolean locked, String address, String phoneNumber, String name, String surname, String omangId, LocalDate dateOfBirth, String employerName, String employerAddress){
        super(username, passwordHash, role, locked, address, phoneNumber);
        this.name = name;
        this.surname = surname;
        this.omangId = omangId;
        this.dateOfBirth = dateOfBirth;
        this.employerName = employerName;
        this.employerAddress = employerAddress;

    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getSurname() {
        return surname;
    }

    public boolean isEmployed() {
        return hasText(employerName) && hasText(employerAddress);
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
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

    public String getEmployerName() {
        return employerName;
    }

    public void setEmployerName(String customerEmployer) {
        this.employerName = customerEmployer;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }

    public void setEmployerAddress(String employerAddress) {
        this.employerAddress = employerAddress;
    }

    @Override
    public String getDisplayName() { return name + " " + surname; }

    @Override
    public boolean canOpenChequeAccount(){
        return isEmployed();
    }
}
