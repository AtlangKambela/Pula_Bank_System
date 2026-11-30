package com.pulabank.pula_bank_system.dao;

import com.pulabank.pula_bank_system.db.DatabaseConnection;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.enums.SearchFilters;
import com.pulabank.pula_bank_system.interfaces.ModifiableRepository;

import java.util.List;

public class CustomerDAO implements ModifiableRepository<Customer, String> {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private static final String CUSTOMERS_ONLY = "WHERE c.customer_id IS NOT NULL ";

    private static Customer mapCustomer(java.sql.ResultSet rs) throws java.sql.SQLException {
        return (Customer) UserRows.map(rs);
    }

    // Creates the login (users row) and the customer row together, all or nothing
    @Override
    public Customer save(Customer customer) {
        return db.inTransaction(() -> {
            UserRows.insertUser(db, customer);
            UserRows.insertCustomer(db, customer);
            return customer;
        });
    }

    @Override
    public void update(Customer c) {
        long customerId = Long.parseLong(c.getCustomerId());
        db.inTransaction(() -> {
            db.update("UPDATE users SET password_hash = ?, locked = ?, failed_attempts = ? WHERE user_id = ?",
                    c.getPasswordHash(), c.isLocked(), c.getFailedLoginAttempts(), Long.parseLong(c.getUserId()));
            if (c instanceof Individual i) {
                db.update("UPDATE customers SET address = ?, phone = ?, surname = ?, employer_name = ?, employer_address = ? "
                        + "WHERE customer_id = ?", i.getAddress(), i.getPhoneNumber(), i.getSurname(),
                        i.getEmployerName(), i.getEmployerAddress(), customerId);
            } else if (c instanceof Organisation o) {
                db.update("UPDATE customers SET address = ?, phone = ?, business_name = ? WHERE customer_id = ?",
                        o.getAddress(), o.getPhoneNumber(), o.getBusinessName(), customerId);
            }
            return null;
        });
    }

    // Deletes the customer and their login. Refused by the database while any account exists
    @Override
    public void delete(String customerId) {
        Customer c = findById(customerId);
        if (c == null) return;
        db.inTransaction(() -> {
            db.update("DELETE FROM customers WHERE customer_id = ?", Long.parseLong(customerId));
            db.update("DELETE FROM users WHERE user_id = ?", Long.parseLong(c.getUserId()));
            return null;
        });
    }

    @Override
    public Customer findById(String customerId) {
        return db.queryOne(UserRows.SELECT + "WHERE c.customer_id = ?", CustomerDAO::mapCustomer, Long.parseLong(customerId));
    }

    @Override
    public List<Customer> findAll() {
        return db.queryList(UserRows.SELECT + CUSTOMERS_ONLY + "ORDER BY c.customer_id", CustomerDAO::mapCustomer);
    }

    // Free text search across the main identifying fields
    public List<Customer> search(String text) {
        String like = "%" + (text == null ? "" : text.trim()) + "%";
        return db.queryList(UserRows.SELECT + CUSTOMERS_ONLY
                + "AND (c.name LIKE ? OR c.surname LIKE ? OR c.omang LIKE ? OR c.business_name LIKE ? OR c.phone LIKE ? "
                + "OR u.username LIKE ? OR CAST(c.customer_id AS TEXT) = ?) ORDER BY c.customer_id",
                CustomerDAO::mapCustomer, like, like, like, like, like, like, text == null ? "" : text.trim());
    }

    // Search by one chosen field=
    public List<Customer> search(SearchFilters filter, String value) {
        if (filter == null) return search(value);
        String v = value == null ? "" : value.trim();
        String like = "%" + v + "%";
        String base = UserRows.SELECT + CUSTOMERS_ONLY + "AND ";
        String order = " ORDER BY c.customer_id";
        return switch (filter) {
            case NAME -> db.queryList(base + "c.name LIKE ?" + order, CustomerDAO::mapCustomer, like);
            case SURNAME -> db.queryList(base + "c.surname LIKE ?" + order, CustomerDAO::mapCustomer, like);
            case OMANG -> db.queryList(base + "c.omang LIKE ?" + order, CustomerDAO::mapCustomer, like);
            case BUSINESS_NAME -> db.queryList(base + "c.business_name LIKE ?" + order, CustomerDAO::mapCustomer, like);
            case PHONE -> db.queryList(base + "c.phone LIKE ?" + order, CustomerDAO::mapCustomer, like);
            case LOCKED -> db.queryList(base + "u.locked = ?" + order, CustomerDAO::mapCustomer,
                    v.equalsIgnoreCase("true") || v.equals("1") || v.equalsIgnoreCase("yes") ? 1 : 0);
            case AGE -> {
                int age;
                try {
                    age = Integer.parseInt(v);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Enter the age as a whole number.");
                }
                yield db.queryList(base + "c.date_of_birth IS NOT NULL AND "
                        + "CAST((julianday('now') - julianday(c.date_of_birth)) / 365.25 AS INTEGER) = ?" + order,
                        CustomerDAO::mapCustomer, age);
            }
        };
    }
}
