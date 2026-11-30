package com.pulabank.pula_bank_system.controllers;

import com.pulabank.pula_bank_system.dao.*;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.domain.InterestService;
import com.pulabank.pula_bank_system.domain.PasswordHasher;
import com.pulabank.pula_bank_system.domain.Staff;
import com.pulabank.pula_bank_system.domain.Transaction;
import com.pulabank.pula_bank_system.enums.Action;
import com.pulabank.pula_bank_system.enums.AuditAction;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.Role;
import com.pulabank.pula_bank_system.enums.SearchFilters;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboardController extends DashboardController {
    private final UserDAO userDAO;
    private final CustomerDAO customerDAO;
    private final InterestService interestService;

    public AdminDashboardController(SessionManager session, AccountDAO accountDAO, TransactionDAO transactionDAO,
                                    AuditLogDAO auditLogDAO, UserDAO userDAO, CustomerDAO customerDAO,
                                    InterestService interestService) {
        super(session, accountDAO, transactionDAO, auditLogDAO);
        this.userDAO = userDAO;
        this.customerDAO = customerDAO;
        this.interestService = interestService;
    }

    @Override
    protected boolean isAuthorised(Action action) {
        return true;                       // the administrator may do everything
    }

    public List<GeneralUser> getLockedUsers() {
        require(Action.UNLOCK_USER);
        return userDAO.findLocked();
    }

    public List<GeneralUser> getAllUsers() {
        require(Action.UNLOCK_USER);
        return userDAO.findAll();
    }

    public void unlockUser(String userId) {
        require(Action.UNLOCK_USER);
        GeneralUser user = userDAO.findById(userId);
        if (user == null) throw new IllegalArgumentException("User not found.");
        user.unlock();
        userDAO.updateLoginState(user);
        audit(AuditAction.ACCOUNT_UNLOCKED, "Unlocked user " + user.getUsername(), true);
    }

    // Refused while the customer holds any account (requirement)
    public boolean deleteCustomer(Customer customer) {
        require(Action.DELETE_CUSTOMER);
        if (!accountDAO.findByCustomer(customer.getCustomerId()).isEmpty()) {
            throw new IllegalStateException("Customers who hold accounts cannot be deleted.");
        }
        customerDAO.delete(customer.getCustomerId());
        audit(AuditAction.DELETE_CUSTOMER, "Deleted customer " + customer.getCustomerId(), true);
        return true;
    }

    // Deletes a customer (only when they hold no accounts) or a staff login. An admin cannot delete themself
    public void deleteUser(GeneralUser user) {
        require(Action.DELETE_CUSTOMER);
        if (user.getUserId().equals(sessionManager.getCurrentUser().getUserId())) {
            throw new IllegalStateException("You cannot delete the account you are logged in with.");
        }
        if (user instanceof Customer c) {
            deleteCustomer(c);
            return;
        }
        userDAO.delete(user.getUserId());
        audit(AuditAction.DELETE_CUSTOMER, "Deleted user " + user.getUsername(), true);
    }

    public List<AuditLogEntry> getAuditLog() {
        require(Action.VIEW_HISTORY);
        return auditLogDAO.findAll();
    }

    public List<AuditLogEntry> getAuditLogFor(String userId) {
        require(Action.VIEW_HISTORY);
        return auditLogDAO.findByUser(userId);
    }

    public List<Customer> searchCustomers(SearchFilters filter, String value) {
        require(Action.SEARCH_CUSTOMER);
        return customerDAO.search(filter, value);
    }

    public Staff createStaffUser(String username, String password, Role role, String name, String surname, Branch branch) {
        require(Action.CREATE_STAFF);
        if (role != Role.TELLER && role != Role.ADMINISTRATOR) {
            throw new IllegalArgumentException("Staff must be a Teller or an Administrator.");
        }
        if (username == null || username.isBlank() || name == null || name.isBlank() || surname == null || surname.isBlank() || branch == null) {
            throw new IllegalArgumentException("Name, surname, username, role and branch are required.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("The password must be at least 6 characters.");
        }
        if (userDAO.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        Staff staff = new Staff(username.trim(), PasswordHasher.hash(password), role, false, name.trim(), surname.trim(), branch);
        userDAO.save(staff);
        audit(AuditAction.CREATE_STAFF, "Created " + role + " " + staff.getUsername(), true);
        return staff;
    }

    // Pays this month's interest to every active savings and investment account, all or nothing
    public List<Transaction> payInterest() {
        require(Action.PAY_INTEREST);
        List<Account> accounts = accountDAO.findAll();
        Map<String, Account> byNumber = new HashMap<>();
        for (Account a : accounts) {
            byNumber.put(a.getAccountNumber(), a);
        }
        List<Transaction> interest = interestService.payMonthlyInterest(accounts);   // changes balances in memory
        List<Transaction> saved = db.inTransaction(() -> {
            List<Transaction> out = new java.util.ArrayList<>();
            for (Transaction t : interest) {
                accountDAO.update(byNumber.get(t.accountNumber()));
                out.add(transactionDAO.save(t));
            }
            return out;
        });
        audit(AuditAction.INTEREST_PAID, "Paid monthly interest to " + saved.size() + " accounts", true);
        return saved;
    }
}
