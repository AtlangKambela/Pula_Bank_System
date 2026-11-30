package com.pulabank.pula_bank_system.controllers;

import com.pulabank.pula_bank_system.dao.AuditLogDAO;
import com.pulabank.pula_bank_system.dao.CustomerDAO;
import com.pulabank.pula_bank_system.dao.UserDAO;
import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.domain.PasswordHasher;
import com.pulabank.pula_bank_system.enums.AuditAction;
import com.pulabank.pula_bank_system.enums.Role;

import java.time.LocalDate;

public class RegistrationController {
    private final CustomerDAO customerDAO;
    private final UserDAO userDAO;
    private final AuditLogDAO auditLogDAO;

    public RegistrationController(CustomerDAO customerDAO, UserDAO userDAO, AuditLogDAO auditLogDAO) {
        this.customerDAO = customerDAO;
        this.userDAO = userDAO;
        this.auditLogDAO = auditLogDAO;
    }

    public Individual registerIndividual(String username, String password, String name, String surname, String omangId,
                                         String address, String phone, LocalDate dob, String employerName, String employerAddress) {
        checkLogin(username, password);
        require(name, "First name");
        require(surname, "Surname");
        require(omangId, "Omang / ID");
        require(address, "Address");
        require(phone, "Phone number");
        if (dob == null || !dob.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Enter a valid date of birth.");
        }
        Individual customer = new Individual(username.trim(), PasswordHasher.hash(password), Role.CUSTOMER, false,
                address.trim(), phone.trim(), name.trim(), surname.trim(), omangId.trim(), dob,
                employerName == null ? "" : employerName.trim(), employerAddress == null ? "" : employerAddress.trim());
        customerDAO.save(customer);
        audit(customer.getUserId(), "Registered individual customer " + customer.getCustomerId());
        return customer;
    }

    public Organisation registerOrganisation(String username, String password, String businessName, String businessId,
                                             LocalDate dateOfInception, String address, String phone) {
        checkLogin(username, password);
        require(businessName, "Business name");
        require(businessId, "Business ID");
        require(address, "Address");
        require(phone, "Phone number");
        if (dateOfInception == null || !dateOfInception.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Enter a valid date of inception.");
        }
        Organisation customer = new Organisation(username.trim(), PasswordHasher.hash(password), Role.CUSTOMER, false,
                address.trim(), phone.trim(), businessName.trim(), businessId.trim(), dateOfInception);
        customerDAO.save(customer);
        audit(customer.getUserId(), "Registered organisation customer " + customer.getCustomerId());
        return customer;
    }

    private void checkLogin(String username, String password) {
        require(username, "Username");
        if (username.trim().length() < 3) {
            throw new IllegalArgumentException("The username must be at least 3 characters.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("The password must be at least 6 characters.");
        }
        if (userDAO.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("That username is already taken.");
        }
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }

    private void audit(String userId, String details) {
        try {
            auditLogDAO.log(AuditLogEntry.of(userId, AuditAction.REGISTER_CUSTOMER, details, true));
        } catch (RuntimeException e) {
            System.err.println("Could not write audit log: " + e.getMessage());
        }
    }
}
