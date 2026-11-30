package com.pulabank.pula_bank_system.dao;

import com.pulabank.pula_bank_system.db.DatabaseConnection;
import com.pulabank.pula_bank_system.domain.Customer;
import com.pulabank.pula_bank_system.domain.GeneralUser;
import com.pulabank.pula_bank_system.domain.Staff;
import com.pulabank.pula_bank_system.interfaces.ModifiableRepository;

import java.util.List;

public class UserDAO implements ModifiableRepository<GeneralUser, String> {
    private final DatabaseConnection db = DatabaseConnection.getInstance();

    // Returns the user (as an Individual, Organisation or Staff where applicable), or null
    public GeneralUser findByUsername(String username) {
        return db.queryOne(UserRows.SELECT + "WHERE u.username = ?", UserRows::map, username);
    }

    public List<GeneralUser> findLocked() {
        return db.queryList(UserRows.SELECT + "WHERE u.locked = 1 ORDER BY u.user_id", UserRows::map);
    }

    public List<GeneralUser> findStaff() {
        return db.queryList(UserRows.SELECT + "WHERE s.employee_id IS NOT NULL ORDER BY u.user_id", UserRows::map);
    }

    //Saves the lock flag and the failed-attempt counter after a login attempt
    public void updateLoginState(GeneralUser user) {
        db.update("UPDATE users SET locked = ?, failed_attempts = ? WHERE user_id = ?",
                user.isLocked(), user.getFailedLoginAttempts(), Long.parseLong(user.getUserId()));
    }

    @Override
    public GeneralUser save(GeneralUser user) {
        return db.inTransaction(() -> {
            UserRows.insertUser(db, user);
            if (user instanceof Customer c) {
                UserRows.insertCustomer(db, c);
            } else if (user instanceof Staff s) {
                UserRows.insertStaff(db, s);
            }
            return user;
        });
    }

    @Override
    public void update(GeneralUser user) {
        db.inTransaction(() -> {
            db.update("UPDATE users SET password_hash = ?, locked = ?, failed_attempts = ? WHERE user_id = ?",
                    user.getPasswordHash(), user.isLocked(), user.getFailedLoginAttempts(), Long.parseLong(user.getUserId()));
            if (user instanceof Staff s) {
                db.update("UPDATE staff SET staff_name = ?, staff_surname = ?, branch = ? WHERE user_id = ?",
                        s.getStaffName(), s.getStaffSurname(), s.getBranch(), Long.parseLong(s.getUserId()));
            }
            return null;
        });
    }

    @Override
    public void delete(String userId) {
        long id = Long.parseLong(userId);
        db.inTransaction(() -> {
            db.update("DELETE FROM customers WHERE user_id = ?", id);   // fails (foreign key) if the customer holds accounts
            db.update("DELETE FROM staff WHERE user_id = ?", id);
            db.update("DELETE FROM users WHERE user_id = ?", id);
            return null;
        });
    }

    @Override
    public GeneralUser findById(String userId) {
        return db.queryOne(UserRows.SELECT + "WHERE u.user_id = ?", UserRows::map, Long.parseLong(userId));
    }

    @Override
    public List<GeneralUser> findAll() {
        return db.queryList(UserRows.SELECT + "ORDER BY u.user_id", UserRows::map);
    }
}
