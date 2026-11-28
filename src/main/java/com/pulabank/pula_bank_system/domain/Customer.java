package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Role;

import java.util.ArrayList;
import java.util.List;

public abstract class Customer extends GeneralUser {
    private final String customerId;
    private String address;
    private String phoneNumber;
    private List<Account> accounts = new ArrayList<Account>();

    protected Customer(String username, String passwordHash, Role role, boolean locked, String address, String phoneNumber) {
        super(username, passwordHash, role, locked);
        this.customerId = "0";
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    public ArrayList<Account> getOwnedAccounts() {
        return (ArrayList<Account>) this.accounts;
    }

    public void updateContactDetails(String address, String phone) {
        this.address = address;
        this.phoneNumber = phone;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getAddress() {
        return address;
    }
    public void setAddress(String address) {
        this.address = address;
    }
    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean canBeDeleted() {
        return false; //TODO Implement
    }

    abstract boolean canOpenChequeAccount();
}
