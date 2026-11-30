package com.pulabank.pula_bank_system.dao;

import com.pulabank.pula_bank_system.db.DatabaseConnection;
import com.pulabank.pula_bank_system.domain.AuditLogEntry;
import com.pulabank.pula_bank_system.enums.AuditAction;
import com.pulabank.pula_bank_system.interfaces.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// Audit entries are immutable: insert and read only.
public class AuditLogDAO implements Repository<AuditLogEntry, Long> {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private static final String SELECT = "SELECT log_id, user_id, action, details, success, timestamp FROM audit_log ";

    private static AuditLogEntry map(ResultSet rs) throws SQLException {
        return new AuditLogEntry(rs.getLong("log_id"), rs.getString("user_id"), AuditAction.valueOf(rs.getString("action")),
                rs.getString("details"), rs.getInt("success") == 1, LocalDateTime.parse(rs.getString("timestamp")));
    }

    public AuditLogEntry log(AuditLogEntry entry) {
        return save(entry);
    }

    @Override
    public AuditLogEntry save(AuditLogEntry e) {
        long id = db.insert("INSERT INTO audit_log(user_id, action, details, success, timestamp) VALUES (?,?,?,?,?)",
                e.userId(), e.action(), e.details(), e.success(), e.timestamp());
        return new AuditLogEntry(id, e.userId(), e.action(), e.details(), e.success(), e.timestamp());
    }

    public List<AuditLogEntry> findByUser(String userId) {
        return db.queryList(SELECT + "WHERE user_id = ? ORDER BY log_id DESC", AuditLogDAO::map, userId);
    }

    @Override
    public AuditLogEntry findById(Long id) {
        return db.queryOne(SELECT + "WHERE log_id = ?", AuditLogDAO::map, id);
    }

    @Override
    public List<AuditLogEntry> findAll() {
        return db.queryList(SELECT + "ORDER BY log_id DESC", AuditLogDAO::map);
    }
}
