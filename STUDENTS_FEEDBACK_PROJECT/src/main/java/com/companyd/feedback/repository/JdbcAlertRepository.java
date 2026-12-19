package com.companyd.feedback.repository;

import com.companyd.feedback.model.AdminAlert;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

/**
 * AlertRepository using JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcAlertRepository implements AlertRepository {

    private final Database database;

    public JdbcAlertRepository(Database database) {
        this.database = database;
    }

    @Override
    public void add(AdminAlert alert) {
        String sql = "INSERT INTO admin_alerts (category, message, created_at, acknowledged) VALUES (?, ?, ?, ?)";
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, alert.getCategory());
            String message = alert.getMessage();
            ps.setString(2, message.length() > 500 ? message.substring(0, 500) : message);
            ps.setTimestamp(3, Timestamp.valueOf(alert.getCreatedAt()));
            ps.setBoolean(4, alert.isAcknowledged());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save alert", e);
        }
    }

    @Override
    public ArrayList<AdminAlert> findOpen() {
        ArrayList<AdminAlert> list = new ArrayList<AdminAlert>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM admin_alerts WHERE acknowledged = FALSE ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AdminAlert alert = new AdminAlert(rs.getString("category"), rs.getString("message"),
                        rs.getTimestamp("created_at").toLocalDateTime());
                alert.setId(rs.getLong("id"));
                list.add(alert);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read alerts", e);
        }
        return list;
    }

    @Override
    public void acknowledge(long id) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE admin_alerts SET acknowledged = TRUE WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not update alert", e);
        }
    }
}
