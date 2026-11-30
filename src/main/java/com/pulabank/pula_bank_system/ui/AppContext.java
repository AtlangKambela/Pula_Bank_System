package com.pulabank.pula_bank_system.ui;

import com.pulabank.pula_bank_system.controllers.*;
import com.pulabank.pula_bank_system.dao.*;
import com.pulabank.pula_bank_system.db.DataSeeder;
import com.pulabank.pula_bank_system.domain.InterestService;

public final class AppContext {

    private static LoginController loginController;
    private static RegistrationController registrationController;
    private static CustomerDashboardController customerController;
    private static TellerDashboardController tellerController;
    private static AdminDashboardController adminController;

    private AppContext() { }

    // Called once from BankApplication before showing the first screen
    public static void start() {
        // 1. shared helpers, each created exactly once
        UserDAO userDAO = new UserDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO transactionDAO = new TransactionDAO();
        AuditLogDAO auditLogDAO = new AuditLogDAO();
        SessionManager session = SessionManager.getInstance();
        InterestService interestService = new InterestService();

        DataSeeder.seedIfEmpty(userDAO, customerDAO, accountDAO, transactionDAO);   // demo data on first run

        // 2. controllers, each given what it needs
        loginController = new LoginController(userDAO, auditLogDAO, session);
        registrationController = new RegistrationController(customerDAO, userDAO, auditLogDAO);
        customerController = new CustomerDashboardController(session, accountDAO, transactionDAO, auditLogDAO, customerDAO);
        tellerController = new TellerDashboardController(session, accountDAO, transactionDAO, auditLogDAO, customerDAO);
        adminController = new AdminDashboardController(session, accountDAO, transactionDAO, auditLogDAO,
                userDAO, customerDAO, interestService);
    }

    public static LoginController loginController() { return loginController; }
    public static RegistrationController registrationController() { return registrationController; }
    public static CustomerDashboardController customerController() { return customerController; }
    public static TellerDashboardController tellerController() { return tellerController; }
    public static AdminDashboardController adminController() { return adminController; }
}