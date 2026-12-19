package com.companyd.feedback.repository;

import com.companyd.feedback.model.AccessCode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * AccessCodeRepository using JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcAccessCodeRepository implements AccessCodeRepository {

    private final Database database;

    public JdbcAccessCodeRepository(Database database) {
        this.database = database;
    }

    @Override
    public void saveAll(ArrayList<AccessCode> codes) {
        String sql = "INSERT INTO access_codes (session_id, code_hash, used) VALUES (?, ?, ?)";
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (AccessCode code : codes) {
                ps.setLong(1, code.getSessionId());
                ps.setString(2, code.getCodeHash());
                ps.setBoolean(3, code.isUsed());
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save access codes", e);
        }
    }

    @Override
    public AccessCode find(long sessionId, String codeHash) {
        String sql = "SELECT * FROM access_codes WHERE session_id = ? AND code_hash = ?";
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            ps.setString(2, codeHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                AccessCode code = new AccessCode(rs.getLong("session_id"), rs.getString("code_hash"));
                code.setId(rs.getLong("id"));
                code.setUsed(rs.getBoolean("used"));
                return code;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read access code", e);
        }
    }

    /** "AND used = FALSE" makes this safe: if two students send the same code, only one update wins. */
    @Override
    public boolean markUsed(long codeId) {
        return setUsed(codeId, true, "UPDATE access_codes SET used = TRUE WHERE id = ? AND used = FALSE") == 1;
    }

    @Override
    public void markUnused(long codeId) {
        setUsed(codeId, false, "UPDATE access_codes SET used = FALSE WHERE id = ?");
    }

    private int setUsed(long codeId, boolean used, String sql) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, codeId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not update access code", e);
        }
    }

    @Override
    public int countIssued(long sessionId) {
        return count("SELECT COUNT(*) FROM access_codes WHERE session_id = ?", sessionId);
    }

    @Override
    public int countUsed(long sessionId) {
        return count("SELECT COUNT(*) FROM access_codes WHERE session_id = ? AND used = TRUE", sessionId);
    }

    private int count(String sql, long sessionId) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not count access codes", e);
        }
    }
}
