package com.pulabank.pula_bank_system.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//Singleton that owns the one JDBC connection (SQLite file database)
//so every DAO stays short. DAO's must NOT close the connection
public final class DatabaseConnection {

    @FunctionalInterface public interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }
    @FunctionalInterface public interface SqlWork<R> { R run() throws SQLException; }

    private static DatabaseConnection instance;

    private final String url;
    private Connection connection;
    private int depth = 0;// how many begin() calls are open

    private DatabaseConnection() {
        this.url = System.getProperty("pula.db.url", "jdbc:sqlite:pula_bank.db");
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(url);
                createSchema(connection);
            }
            return connection;
        } catch (ClassNotFoundException e) {
            throw new DataAccessException("SQLite driver not found. Add org.xerial:sqlite-jdbc to pom.xml.", e);
        } catch (SQLException e) {
            throw new DataAccessException("Could not open the database: " + e.getMessage(), e);
        }
    }






    //transactions

    public synchronized void begin() {
        try {
            if (depth == 0) {
                getConnection().setAutoCommit(false);
            }
            depth++;
        } catch (SQLException e) {
            throw new DataAccessException("Could not start a database transaction", e);
        }
    }

    public synchronized void commit() {
        if (depth == 0) return;
        try {
            depth--;
            if (depth == 0) {
                connection.commit();
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not commit: " + e.getMessage(), e);
        }
    }

    public synchronized void rollback() {
        if (depth == 0) return;
        try {
            depth = 0;
            connection.rollback();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new DataAccessException("Could not roll back: " + e.getMessage(), e);
        }
    }

    //All-or-nothing: runs the work, commits on success, rolls everything back on any failure
    public <R> R inTransaction(SqlWork<R> work) {
        begin();
        try {
            R result = work.run();
            commit();
            return result;
        } catch (SQLException e) {
            rollback();
            throw new DataAccessException("Database error: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            rollback();
            throw e;
        }
    }







    //query helpers

    public <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params) {
        try (PreparedStatement ps = prepare(sql, params); ResultSet rs = ps.executeQuery()) {
            List<T> out = new ArrayList<>();
            while (rs.next()) {
                out.add(mapper.map(rs));
            }
            return out;
        } catch (SQLException e) {
            throw new DataAccessException("Query failed: " + e.getMessage(), e);
        }
    }

    public <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = queryList(sql, mapper, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public int update(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Update failed: " + e.getMessage(), e);
        }
    }

    //Runs an INSERT and returns the generated id
    public long insert(String sql, Object... params) {
        update(sql, params);
        Long id = queryOne("SELECT last_insert_rowid()", rs -> rs.getLong(1));
        return id == null ? 0 : id;
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p == null) {
                ps.setNull(i + 1, Types.NULL);
            } else if (p instanceof Boolean b) {
                ps.setInt(i + 1, b ? 1 : 0);
            } else if (p instanceof Enum<?> e) {
                ps.setString(i + 1, e.name());
            } else if (p instanceof LocalDate || p instanceof LocalDateTime) {
                ps.setString(i + 1, p.toString());
            } else {
                ps.setObject(i + 1, p);
            }
        }
        return ps;
    }

    // ---------------------------------------------------------------- schema

    private void createSchema(Connection c) throws SQLException {
        String[] statements = {
            "PRAGMA foreign_keys = ON",
            """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE COLLATE NOCASE,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL,
                locked INTEGER NOT NULL DEFAULT 0,
                failed_attempts INTEGER NOT NULL DEFAULT 0)""",
            """
            CREATE TABLE IF NOT EXISTS customers (
                customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL UNIQUE REFERENCES users(user_id),
                customer_type TEXT NOT NULL,
                address TEXT, phone TEXT,
                name TEXT, surname TEXT, omang TEXT, date_of_birth TEXT,
                employer_name TEXT, employer_address TEXT,
                business_name TEXT, business_id TEXT, date_of_inception TEXT)""",
            """
            CREATE TABLE IF NOT EXISTS staff (
                employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL UNIQUE REFERENCES users(user_id),
                staff_name TEXT, staff_surname TEXT, branch TEXT)""",
            """
            CREATE TABLE IF NOT EXISTS accounts (
                account_number TEXT PRIMARY KEY,
                customer_id INTEGER NOT NULL REFERENCES customers(customer_id),
                account_type TEXT NOT NULL,
                status TEXT NOT NULL,
                balance REAL NOT NULL,
                date_opened TEXT NOT NULL,
                branch TEXT NOT NULL)""",
            """
            CREATE TABLE IF NOT EXISTS transactions (
                transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
                account_number TEXT NOT NULL REFERENCES accounts(account_number),
                type TEXT NOT NULL,
                amount REAL NOT NULL,
                balance_after REAL NOT NULL,
                timestamp TEXT NOT NULL,
                reference TEXT)""",
            """
            CREATE TABLE IF NOT EXISTS audit_log (
                log_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id TEXT,
                action TEXT NOT NULL,
                details TEXT,
                success INTEGER NOT NULL,
                timestamp TEXT NOT NULL)""",
            // Requirement: transaction and audit records are immutable
            "CREATE TRIGGER IF NOT EXISTS transactions_no_update BEFORE UPDATE ON transactions BEGIN SELECT RAISE(ABORT, 'Transactions are immutable'); END",
            "CREATE TRIGGER IF NOT EXISTS transactions_no_delete BEFORE DELETE ON transactions BEGIN SELECT RAISE(ABORT, 'Transactions are immutable'); END",
            "CREATE TRIGGER IF NOT EXISTS audit_no_update BEFORE UPDATE ON audit_log BEGIN SELECT RAISE(ABORT, 'Audit records are immutable'); END",
            "CREATE TRIGGER IF NOT EXISTS audit_no_delete BEFORE DELETE ON audit_log BEGIN SELECT RAISE(ABORT, 'Audit records are immutable'); END"
        };
        try (Statement st = c.createStatement()) {
            for (String sql : statements) {
                st.execute(sql);
            }
        }
    }
}
