package com.pulabank.pula_bank_system.dao;

import com.pulabank.pula_bank_system.db.DatabaseConnection;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.domain.Individual;
import com.pulabank.pula_bank_system.domain.Organisation;
import com.pulabank.pula_bank_system.domain.Staff;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.enums.Role;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

//Shared SQL and row mapping for users, customers and staff (they live in three joined tables)
final class UserRows {
    private UserRows() { }

    static final String SELECT =
            "SELECT u.user_id, u.username, u.password_hash, u.role, u.locked, u.failed_attempts, "
          + "c.customer_id, c.customer_type, c.address, c.phone, c.name, c.surname, c.omang, c.date_of_birth, "
          + "c.employer_name, c.employer_address, c.business_name, c.business_id, c.date_of_inception, "
          + "s.employee_id, s.staff_name, s.staff_surname, s.branch "
          + "FROM users u LEFT JOIN customers c ON c.user_id = u.user_id LEFT JOIN staff s ON s.user_id = u.user_id ";

    static GeneralUser map(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        String username = rs.getString("username");
        String hash = rs.getString("password_hash");
        boolean locked = rs.getInt("locked") == 1;
        GeneralUser user;

        String type = rs.getString("customer_type");
        if ("INDIVIDUAL".equals(type)) {
            user = new Individual(username, hash, role, locked, rs.getString("address"), rs.getString("phone"),
                    rs.getString("name"), rs.getString("surname"), rs.getString("omang"),
                    date(rs.getString("date_of_birth")), rs.getString("employer_name"), rs.getString("employer_address"));
            ((Customer) user).assignCustomerId(String.valueOf(rs.getLong("customer_id")));
        } else if ("ORGANISATION".equals(type)) {
            user = new Organisation(username, hash, role, locked, rs.getString("address"), rs.getString("phone"),
                    rs.getString("business_name"), rs.getString("business_id"), date(rs.getString("date_of_inception")));
            ((Customer) user).assignCustomerId(String.valueOf(rs.getLong("customer_id")));
        } else if (rs.getString("staff_name") != null) {
            user = new Staff(username, hash, role, locked, String.valueOf(rs.getLong("employee_id")),
                    rs.getString("staff_name"), rs.getString("staff_surname"), Branch.valueOf(rs.getString("branch")));
        } else {
            user = new GeneralUser(username, hash, role, locked);
        }
        user.assignUserId(String.valueOf(rs.getLong("user_id")));
        user.restoreLoginState(rs.getInt("failed_attempts"), locked);
        return user;
    }

    private static LocalDate date(String s) {
        return s == null ? null : LocalDate.parse(s);
    }

    // ------------------------------------------------------------------ inserts

    static void insertUser(DatabaseConnection db, GeneralUser u) {
        long id = db.insert("INSERT INTO users(username, password_hash, role, locked, failed_attempts) VALUES (?,?,?,?,?)",
                u.getUsername(), u.getPasswordHash(), u.getRole(), u.isLocked(), u.getFailedLoginAttempts());
        u.assignUserId(String.valueOf(id));
    }

    static void insertCustomer(DatabaseConnection db, Customer c) {
        long userId = Long.parseLong(c.getUserId());
        long id;
        if (c instanceof Individual i) {
            id = db.insert("INSERT INTO customers(user_id, customer_type, address, phone, name, surname, omang, date_of_birth, "
                    + "employer_name, employer_address) VALUES (?,?,?,?,?,?,?,?,?,?)",
                    userId, "INDIVIDUAL", i.getAddress(), i.getPhoneNumber(), i.getName(), i.getSurname(), i.getOmangId(),
                    i.getDateOfBirth(), i.getEmployerName(), i.getEmployerAddress());
        } else if (c instanceof Organisation o) {
            id = db.insert("INSERT INTO customers(user_id, customer_type, address, phone, business_name, business_id, "
                    + "date_of_inception) VALUES (?,?,?,?,?,?,?)",
                    userId, "ORGANISATION", o.getAddress(), o.getPhoneNumber(), o.getBusinessName(), o.getBusinessId(),
                    o.getDateOfInception());
        } else {
            throw new IllegalArgumentException("Unknown customer type.");
        }
        c.assignCustomerId(String.valueOf(id));
    }

    static void insertStaff(DatabaseConnection db, Staff s) {
        db.insert("INSERT INTO staff(user_id, staff_name, staff_surname, branch) VALUES (?,?,?,?)",
                Long.parseLong(s.getUserId()), s.getStaffName(), s.getStaffSurname(), s.getBranch());
    }
}
