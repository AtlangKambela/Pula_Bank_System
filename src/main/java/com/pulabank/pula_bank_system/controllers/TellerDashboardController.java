package com.pulabank.pula_bank_system.controllers;

import com.pulabank.pula_bank_system.dao.*;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.domain.PasswordHasher;
import com.pulabank.pula_bank_system.enums.Action;
import com.pulabank.pula_bank_system.enums.AuditAction;
import com.pulabank.pula_bank_system.enums.SearchFilters;

import java.util.List;

public class TellerDashboardController extends DashboardController {
    private final CustomerDAO customerDAO;

    public TellerDashboardController(SessionManager session, AccountDAO accountDAO, TransactionDAO transactionDAO,
                                     AuditLogDAO auditLogDAO, CustomerDAO customerDAO) {
        super(session, accountDAO, transactionDAO, auditLogDAO);
        this.customerDAO = customerDAO;
    }

    @Override
    protected boolean isAuthorised(Action action) {
        return switch (action) {
            case DEPOSIT, WITHDRAW, VIEW_BALANCE, VIEW_HISTORY, SEARCH_CUSTOMER, REGISTER_CUSTOMER,
                 OPEN_ACCOUNT, CLOSE_ACCOUNT, UPDATE_CUSTOMER -> true;
            default -> false;
        };
    }

    public List<Customer> searchCustomers(String criteria) {
        require(Action.SEARCH_CUSTOMER);
        return customerDAO.search(criteria);
    }

    public List<Customer> searchCustomers(SearchFilters filter, String value) {
        require(Action.SEARCH_CUSTOMER);
        return customerDAO.search(filter, value);
    }

    public boolean registerCustomer(Customer customer) {
        require(Action.REGISTER_CUSTOMER);
        customerDAO.save(customer);
        audit(AuditAction.REGISTER_CUSTOMER, "Teller registered customer " + customer.getCustomerId(), true);
        return true;
    }

    public void updateCustomerDetails(Customer customer, String address, String phone, String surname,
                                      String employerName, String employerAddress, String newPassword) {
        require(Action.UPDATE_CUSTOMER);
        if (address == null || address.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Address and phone number are required.");
        }
        customer.updateContactDetails(address.trim(), phone.trim());
        if (customer instanceof Individual i) {
            if (surname != null && !surname.isBlank()) i.setSurname(surname.trim());
            i.setEmployerName(employerName == null ? "" : employerName.trim());
            i.setEmployerAddress(employerAddress == null ? "" : employerAddress.trim());
        }
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < 6) throw new IllegalArgumentException("A new password must be at least 6 characters.");
            customer.setPasswordHash(PasswordHasher.hash(newPassword));
        }
        customerDAO.update(customer);
        audit(AuditAction.REGISTER_CUSTOMER, "Teller updated customer " + customer.getCustomerId(), true);
    }

    public String welcomeName() {
        return sessionManager.getCurrentUser().getDisplayName();
    }
}
