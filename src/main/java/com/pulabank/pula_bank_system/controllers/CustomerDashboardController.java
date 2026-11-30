package com.pulabank.pula_bank_system.controllers;

import com.pulabank.pula_bank_system.dao.*;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.domain.PasswordHasher;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Action;
import com.pulabank.pula_bank_system.enums.AuditAction;
import com.pulabank.pula_bank_system.enums.Branch;

import java.util.List;

public class CustomerDashboardController extends DashboardController {
    private final CustomerDAO customerDAO;

    public CustomerDashboardController(SessionManager session, AccountDAO accountDAO, TransactionDAO transactionDAO,
                                       AuditLogDAO auditLogDAO, CustomerDAO customerDAO) {
        super(session, accountDAO, transactionDAO, auditLogDAO);
        this.customerDAO = customerDAO;
    }

    public Customer currentCustomer() {
        GeneralUser user = sessionManager.getCurrentUser();
        if (user instanceof Customer c) {
            return c;
        }
        throw new IllegalStateException("No customer is logged in.");
    }

    @Override
    protected boolean isAuthorised(Action action) {
        return switch (action) {
            case DEPOSIT, WITHDRAW, VIEW_BALANCE, VIEW_HISTORY, UPDATE_OWN_DETAILS, OPEN_ACCOUNT, CLOSE_ACCOUNT, DELETE_CUSTOMER -> true;
            default -> false;
        };
    }

    @Override
    protected void checkAccountAccess(Account account) {
        if (!account.getCustomerId().equals(currentCustomer().getCustomerId())) {
            throw new IllegalStateException("That account does not belong to you.");
        }
    }

    public List<Account> getMyAccounts() {
        return getAccountsOf(currentCustomer());
    }

    public Account openMyAccount(AccountType type, Branch branch, double initialDeposit) {
        return openAccount(currentCustomer(), type, branch, initialDeposit);
    }

    public void closeMyAccount(Account account, String password) {
        verifyPassword(password);
        closeAccount(account);
    }

    public void updateOwnDetails(String address, String phone, String surname,
                                 String employerName, String employerAddress, String newPassword) {
        require(Action.UPDATE_OWN_DETAILS);
        if (address == null || address.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Address and phone number are required.");
        }
        Customer c = currentCustomer();
        c.updateContactDetails(address.trim(), phone.trim());
        if (c instanceof Individual i) {
            if (surname == null || surname.isBlank()) {
                throw new IllegalArgumentException("Surname is required.");
            }
            i.setSurname(surname.trim());
            i.setEmployerName(employerName == null ? "" : employerName.trim());
            i.setEmployerAddress(employerAddress == null ? "" : employerAddress.trim());
        }
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < 6) {
                throw new IllegalArgumentException("A new password must be at least 6 characters.");
            }
            c.setPasswordHash(PasswordHasher.hash(newPassword));
        }
        customerDAO.update(c);
        audit(AuditAction.REGISTER_CUSTOMER, "Customer updated own details", true);
    }

    //Deletes the customer's own profile. Refused while the customer still has any account
    public void terminateMyProfile(String password) {
        require(Action.DELETE_CUSTOMER);
        verifyPassword(password);
        Customer c = currentCustomer();
        if (!accountDAO.findByCustomer(c.getCustomerId()).isEmpty()) {
            throw new IllegalStateException("Customers who hold accounts cannot be deleted.");
        }
        audit(AuditAction.DELETE_CUSTOMER, "Customer deleted own profile " + c.getCustomerId(), true);
        customerDAO.delete(c.getCustomerId());
        sessionManager.endSession();
    }

    private void verifyPassword(String password) {
        if (!sessionManager.getCurrentUser().checkPassword(password)) {
            throw new IllegalArgumentException("Incorrect password.");
        }
    }

    public String welcomeName() {
        Customer c = currentCustomer();
        return c instanceof Organisation o ? o.getBusinessName() : c.getDisplayName();
    }
}
