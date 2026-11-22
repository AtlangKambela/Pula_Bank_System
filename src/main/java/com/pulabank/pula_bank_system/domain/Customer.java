package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Role;

import java.util.ArrayList;
import java.util.List;

abstract class Customer extends GeneralUser {
    private final String customerId;
    private String address;
    private String phoneNumber;
    private List<Account> accounts = new ArrayList<Account>();

    protected Customer(String userId, String username, String passwordHash, Role role, boolean locked, String customerId, String address, String phoneNumber) {
        super(userId, username, passwordHash, role, locked);
        this.customerId = customerId;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    public ArrayList<Account> getOwnedAccounts() {
        return null;//TODO Implement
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

//    public boolean canOpenChequeAccount() {
//        return false;//TODO Implement
//    }
}
