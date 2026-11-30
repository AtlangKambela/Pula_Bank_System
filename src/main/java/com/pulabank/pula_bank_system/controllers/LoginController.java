package com.pulabank.pula_bank_system.controllers;

import com.pulabank.pula_bank_system.dao.AuditLogDAO;
import com.pulabank.pula_bank_system.dao.UserDAO;
import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.enums.AuditAction;

public class LoginController {
    private final SessionManager sessionManager;
    private final UserDAO userDAO;
    private final AuditLogDAO auditLogDAO;

    public LoginController(UserDAO userDAO, AuditLogDAO auditLogDAO, SessionManager session) {
        this.userDAO = userDAO;
        this.auditLogDAO = auditLogDAO;
        this.sessionManager = session;
    }


// Returns the logged-in user. Throws IllegalArgumentException for bad details (same message for an unknown
// user and a wrong password) and IllegalStateException for a locked account.

    public GeneralUser authenticateUser(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Enter your username and password.");
        }
        GeneralUser user = userDAO.findByUsername(username.trim());

        if (user == null) {
            audit(null, AuditAction.LOGIN_FAILED, "Unknown username: " + username.trim(), false);
            throw new IllegalArgumentException("Invalid username or password.");
        }
        if (user.isLocked()) {
            audit(user, AuditAction.LOGIN_FAILED, "Login refused: account locked", false);
            throw new IllegalStateException("This account is locked. Please contact an administrator.");
        }
        if (!user.checkPassword(password)) {
            user.registerFailedLogin();                       // the user object counts and locks itself
            userDAO.updateLoginState(user);
            audit(user, AuditAction.LOGIN_FAILED, "Wrong password (attempt " + user.getFailedLoginAttempts() + ")", false);
            if (user.isLocked()) {
                audit(user, AuditAction.ACCOUNT_LOCKED, "Locked after " + GeneralUser.MAX_FAILED_ATTEMPTS + " failed logins", false);
                throw new IllegalStateException("Too many failed attempts. This account is now locked.");
            }
            throw new IllegalArgumentException("Invalid username or password.");
        }

        user.resetFailedLogins();
        userDAO.updateLoginState(user);
        sessionManager.startSession(user);
        audit(user, AuditAction.LOGIN_SUCCESS, "Logged in", true);
        return user;
    }

    private void audit(GeneralUser user, AuditAction action, String details, boolean success) {
        try {
            auditLogDAO.log(AuditLogEntry.of(user == null ? null : user.getUserId(), action, details, success));
        } catch (RuntimeException e) {
            System.err.println("Could not write audit log: " + e.getMessage());
        }
    }
}
