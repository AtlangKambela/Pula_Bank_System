package com.pulabank.pula_bank_system.dao;

import com.pulabank.pula_bank_system.db.DatabaseConnection;
import com.pulabank.pula_bank_system.domain.Account;
import com.pulabank.pula_bank_system.domain.AccountFactory;
import com.pulabank.pula_bank_system.enums.AccountStatus;
import com.pulabank.pula_bank_system.enums.AccountType;
import com.pulabank.pula_bank_system.enums.Branch;
import com.pulabank.pula_bank_system.interfaces.ModifiableRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AccountDAO implements ModifiableRepository<Account, String> {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private static final String SELECT =
            "SELECT account_number, customer_id, account_type, status, balance, date_opened, branch FROM accounts ";

    private static Account map(ResultSet rs) throws SQLException {
        return AccountFactory.restore(AccountType.valueOf(rs.getString("account_type")),
                String.valueOf(rs.getLong("customer_id")), rs.getString("account_number"),
                AccountStatus.valueOf(rs.getString("status")), rs.getDouble("balance"),
                LocalDate.parse(rs.getString("date_opened")), Branch.valueOf(rs.getString("branch")));
    }

    public List<Account> findByCustomer(String customerId) {
        return db.queryList(SELECT + "WHERE customer_id = ? ORDER BY date_opened, account_number", AccountDAO::map,
                Long.parseLong(customerId));
    }

    public Account findByAccountNumber(String number) {
        return db.queryOne(SELECT + "WHERE account_number = ?", AccountDAO::map, number);
    }

    public List<Account> getAllAccounts() {
        return findAll();
    }

    @Override
    public Account save(Account a) {
        db.update("INSERT INTO accounts(account_number, customer_id, account_type, status, balance, date_opened, branch) "
                + "VALUES (?,?,?,?,?,?,?)", a.getAccountNumber(), Long.parseLong(a.getCustomerId()), a.getAccountType(),
                a.getStatus(), a.getBalance(), a.getDateOpened(), a.getAccountBranch());
        return a;
    }

    // Writes the new balance and status of ONE account row.
    @Override
    public void update(Account a) {
        db.update("UPDATE accounts SET balance = ?, status = ? WHERE account_number = ?",
                a.getBalance(), a.getStatus(), a.getAccountNumber());
    }

    @Override
    public void delete(String accountNumber) {
        db.update("DELETE FROM accounts WHERE account_number = ?", accountNumber);
    }

    @Override
    public Account findById(String accountNumber) {
        return findByAccountNumber(accountNumber);
    }

    @Override
    public List<Account> findAll() {
        return db.queryList(SELECT + "ORDER BY customer_id, account_number", AccountDAO::map);
    }
}
