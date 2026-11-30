package com.pulabank.pula_bank_system.domain;

import com.pulabank.pula_bank_system.enums.Role;

public class GeneralUser {
    private String userId = "0";                  // "0" until the database assigns the real id
    private final String username;
    private String passwordHash;
    private final Role role;
    private boolean locked;
    public static final int MAX_FAILED_ATTEMPTS = 3;
    private int failedLoginAttempts;

    public GeneralUser(String username, String passwordHash, Role role, boolean locked) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role == null ? Role.CUSTOMER : role;
        this.locked = locked;
        this.failedLoginAttempts = 0;
    }

    public String getUserId() { return userId; }

    // Called once by the DAO after INSERT or when loading a row
    public void assignUserId(String id) {
        if (!"0".equals(this.userId)) {
            throw new IllegalStateException("User id already assigned.");
        }
        this.userId = id;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }   // pass an already-hashed value
    public Role getRole() { return role; }
    public boolean isLocked() { return locked; }
    public int getFailedLoginAttempts() { return failedLoginAttempts; }

    public boolean checkPassword(String plain) {
        return PasswordHasher.matches(plain, passwordHash);
    }

    // Counts a failed login and locks the user on the third one
    public void registerFailedLogin() {
        if (locked) return;
        failedLoginAttempts++;
        if (failedLoginAttempts >= MAX_FAILED_ATTEMPTS) {
            locked = true;
        }
    }

    public void resetFailedLogins() { this.failedLoginAttempts = 0; }

    //Used by the DAO when rebuilding a user from a database row
    public void restoreLoginState(int attempts, boolean locked) {
        this.failedLoginAttempts = attempts;
        this.locked = locked;
    }

    public void lock() { this.locked = true; }

    public void unlock() {
        this.locked = false;
        this.failedLoginAttempts = 0;
    }

    public String getDisplayName() { return username; }
}
