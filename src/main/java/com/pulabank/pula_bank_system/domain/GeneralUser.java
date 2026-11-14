package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.*;

public class GeneralUser {
    String userId;
    String username;
    String passwordHash;
    Role role;
    boolean locked;
    static final int MAX_FAILED_ATTEMPTS = 3;
    int failedLoginAttempts;

    public GeneralUser(String userId, String username, String passwordHash, Role role, boolean locked) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        switch (role){
            case TELLER -> this.role = Role.TELLER;
            case ADMINISTRATOR -> this.role = Role.ADMINISTRATOR;
            default -> this.role = Role.CUSTOMER;
        }
        this.locked = locked;
        this.failedLoginAttempts = 0;
    }
}
