package com.pulabank.pula_bank_system.domain;

import java.time.LocalDateTime;

public class SessionManager {
    private String sessionId;
    private GeneralUser currentUser;
    private boolean active = false;
    private LocalDateTime startTime;
    private static SessionManager instance;

    private SessionManager(){

    }

    public String startSession(GeneralUser user){

    }
    public GeneralUser getCurrentUser(){}

    public boolean validateSession(String sessionId){}

    public void endSession(){

    }

    public boolean isExpired(){

    }
}
