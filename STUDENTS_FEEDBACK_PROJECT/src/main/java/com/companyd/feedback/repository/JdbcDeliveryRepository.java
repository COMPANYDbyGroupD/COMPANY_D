package com.companyd.feedback.repository;

import com.companyd.feedback.model.DeliveryStatus;
import com.companyd.feedback.model.EmailDelivery;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

/**
 * DeliveryRepository using JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcDeliveryRepository implements DeliveryRepository {

    private final Database database;

    public JdbcDeliveryRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(EmailDelivery d) {
        try (Connection con = database.getConnection()) {
            if (d.getId() == 0) {
                String sql = "INSERT INTO email_deliveries (status, attempts, last_attempt_at, last_error, report_id, "
                        + "recipient) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    fill(ps, d);
                    ps.setLong(5, d.getReportId());
                    ps.setString(6, d.getRecipient());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        d.setId(keys.getLong(1));
                    }
                }
            } else {
                String sql = "UPDATE email_deliveries SET status = ?, attempts = ?, last_attempt_at = ?, "
                        + "last_error = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    fill(ps, d);
                    ps.setLong(5, d.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save email delivery", e);
        }
    }

    private void fill(PreparedStatement ps, EmailDelivery d) throws SQLException {
        ps.setString(1, d.getStatus().name());
        ps.setInt(2, d.getAttempts());
        ps.setTimestamp(3, d.getLastAttemptAt() == null ? null : Timestamp.valueOf(d.getLastAttemptAt()));
        String error = d.getLastError();
        if (error != null && error.length() > 500) {
            error = error.substring(0, 500);
        }
        ps.setString(4, error);
    }

    @Override
    public ArrayList<EmailDelivery> findAll() {
        ArrayList<EmailDelivery> list = new ArrayList<EmailDelivery>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM email_deliveries ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EmailDelivery d = new EmailDelivery(rs.getLong("report_id"), rs.getString("recipient"));
                d.setId(rs.getLong("id"));
                d.setStatus(DeliveryStatus.valueOf(rs.getString("status")));
                d.setAttempts(rs.getInt("attempts"));
                Timestamp last = rs.getTimestamp("last_attempt_at");
                d.setLastAttemptAt(last == null ? null : last.toLocalDateTime());
                d.setLastError(rs.getString("last_error"));
                list.add(d);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read email deliveries", e);
        }
        return list;
    }
}
