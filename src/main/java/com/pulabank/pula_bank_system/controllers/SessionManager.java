package com.pulabank.pula_bank_system.controllers;

import com.pulabank.pula_bank_system.domain.GeneralUser;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

public class SessionManager {

    private static final long TIMEOUT_MINUTES = 30;

    private static SessionManager instance;//  one shared object

    private String sessionId;
    private GeneralUser currentUser;
    private boolean active;
    private LocalDateTime startTime;

    private SessionManager() { }// made it private so only getInstance() can create it

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();// created once, on first request
        }
        return instance;
    }

    //Called by LoginController after a successful login. Returns the new session id
    public String startSession(GeneralUser user) {
        if (user == null) {
            throw new IllegalArgumentException("Unable to create session. no user found.");
        }
        this.currentUser = user;
        this.sessionId = UUID.randomUUID().toString();
        this.startTime = LocalDateTime.now();
        this.active = true;
        return sessionId;
    }

    public GeneralUser getCurrentUser() {
        return currentUser;
    }

    public String getSessionId() {
        return sessionId;
    }

    //True only if this id belongs to the current, unexpired session
    public boolean validateSession(String id) {
        if (sessionId == null || !sessionId.equals(id)) {
            return false;
        }
        if (isExpired()) {
            endSession();// time ran out: log the user out
            return false;
        }
        return true;
    }

    //Clears the session but keeps the singleton itself alive.
    public void endSession() {
        sessionId = null;
        currentUser = null;
        active = false;
        startTime = null;
    }

    // No session at all counts as expired
    public boolean isExpired() {
        if (!active || startTime == null) {
            return true;
        }
        return Duration.between(startTime, LocalDateTime.now()).toMinutes() >= TIMEOUT_MINUTES;
    }
}
