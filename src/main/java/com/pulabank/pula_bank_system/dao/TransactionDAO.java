package com.pulabank.pula_bank_system.dao;

import com.pulabank.pula_bank_system.db.DatabaseConnection;
import com.pulabank.pula_bank_system.domain.Transaction;
import com.pulabank.pula_bank_system.enums.TransactionType;
import com.pulabank.pula_bank_system.interfaces.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// Transactions are immutable: this DAO only inserts and reads (the database also blocks UPDATE and DELETE)
public class TransactionDAO implements Repository<Transaction, Long> {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private static final String SELECT =
            "SELECT transaction_id, account_number, type, amount, balance_after, timestamp, reference FROM transactions ";

    private static Transaction map(ResultSet rs) throws SQLException {
        return new Transaction(rs.getLong("transaction_id"), rs.getString("account_number"),
                TransactionType.valueOf(rs.getString("type")), rs.getDouble("amount"), rs.getDouble("balance_after"),
                LocalDateTime.parse(rs.getString("timestamp")), rs.getString("reference"));
    }

    public List<Transaction> findByAccount(String accountNumber) {
        return db.queryList(SELECT + "WHERE account_number = ? ORDER BY transaction_id", TransactionDAO::map, accountNumber);
    }

    //Returns a copy of the transaction that carries the database generated id
    @Override
    public Transaction save(Transaction t) {
        long id = db.insert("INSERT INTO transactions(account_number, type, amount, balance_after, timestamp, reference) "
                + "VALUES (?,?,?,?,?,?)", t.accountNumber(), t.type(), t.amount(), t.balanceAfter(), t.timestamp(), t.reference());
        return new Transaction(id, t.accountNumber(), t.type(), t.amount(), t.balanceAfter(), t.timestamp(), t.reference());
    }

    @Override
    public Transaction findById(Long id) {
        return db.queryOne(SELECT + "WHERE transaction_id = ?", TransactionDAO::map, id);
    }

    @Override
    public List<Transaction> findAll() {
        return db.queryList(SELECT + "ORDER BY transaction_id", TransactionDAO::map);
    }
}
