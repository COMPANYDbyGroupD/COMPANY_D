package com.companyd.feedback.repository;

import com.companyd.feedback.model.AuditEntry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

/**
 * AuditRepository using JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcAuditRepository implements AuditRepository {

    private final Database database;

    public JdbcAuditRepository(Database database) {
        this.database = database;
    }

    @Override
    public void add(AuditEntry e) {
        String sql = "INSERT INTO audit_log (created_at, actor, entity_type, entity_id, action, old_value, new_value, "
                + "details) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(e.getTimestamp()));
            ps.setString(2, e.getActor());
            ps.setString(3, e.getEntityType());
            ps.setString(4, e.getEntityId());
            ps.setString(5, e.getAction());
            ps.setString(6, e.getOldValue());
            ps.setString(7, e.getNewValue());
            ps.setString(8, e.getDetails());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DatabaseException("Could not write the audit log", ex);
        }
    }

    @Override
    public ArrayList<AuditEntry> findRecent(int limit) {
        ArrayList<AuditEntry> list = new ArrayList<AuditEntry>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM audit_log ORDER BY id DESC")) {
            ps.setMaxRows(limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditEntry e = new AuditEntry(rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getString("actor"), rs.getString("entity_type"), rs.getString("entity_id"),
                            rs.getString("action"), rs.getString("old_value"), rs.getString("new_value"),
                            rs.getString("details"));
                    e.setId(rs.getLong("id"));
                    list.add(e);
                }
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Could not read the audit log", ex);
        }
        return list;
    }
}
