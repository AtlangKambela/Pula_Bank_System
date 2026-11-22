package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.*;

public class GeneralUser {
    private final String userId;  //TODO ADD PARADIGM
    private final String username;
    private String passwordHash;
    private final Role role;
    private boolean locked;
    static final int MAX_FAILED_ATTEMPTS = 3;
    private int failedLoginAttempts;

    public GeneralUser(String userId, String username, String passwordHash, Role role, boolean locked) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash; //TODO ADD HASH
        switch (role){
            case TELLER -> this.role = Role.TELLER;
            case ADMINISTRATOR -> this.role = Role.ADMINISTRATOR;
            default -> this.role = Role.CUSTOMER;
        }
        this.locked = locked;
        this.failedLoginAttempts = 0;
    }

    public String getUserId() {
        return userId;
    }
    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;  //TODO ADD HASH
    }

    public Role getRole() {
        return role;
    }
    public boolean isLocked() {
        return locked;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        if(!this.locked) {
            if (!(this.failedLoginAttempts >= GeneralUser.MAX_FAILED_ATTEMPTS)) {
                failedLoginAttempts++;
                this.failedLoginAttempts = failedLoginAttempts;

                if (this.failedLoginAttempts >= GeneralUser.MAX_FAILED_ATTEMPTS) {
                    this.locked = true;
                }
            }
        }
    }

    public void resetFailedLogins(){
        this.failedLoginAttempts = 0;
    }

    //TODO ADD PERMISSION
    public void lock(){
        this.locked = true;
    }

    //TODO ADD PERMISSION
    public void unlock(){
        this.locked = false;
    }

}
