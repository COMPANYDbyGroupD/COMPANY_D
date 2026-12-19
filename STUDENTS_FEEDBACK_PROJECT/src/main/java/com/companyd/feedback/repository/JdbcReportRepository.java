package com.companyd.feedback.repository;

import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;

/**
 * ReportRepository using JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcReportRepository implements ReportRepository {

    private final Database database;

    public JdbcReportRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(Report r) {
        try (Connection con = database.getConnection()) {
            if (r.getId() == 0) {
                String sql = "INSERT INTO reports (status, response_count, overall_score, pdf_path, html_path, "
                        + "decided_by, decision_date, dean_comment, created_at, session_id) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    fill(ps, r);
                    ps.setTimestamp(9, Timestamp.valueOf(r.getCreatedAt()));
                    ps.setLong(10, r.getSessionId());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        r.setId(keys.getLong(1));
                    }
                }
            } else {
                String sql = "UPDATE reports SET status = ?, response_count = ?, overall_score = ?, pdf_path = ?, "
                        + "html_path = ?, decided_by = ?, decision_date = ?, dean_comment = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    fill(ps, r);
                    ps.setLong(9, r.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save report", e);
        }
    }

    private void fill(PreparedStatement ps, Report r) throws SQLException {
        ps.setString(1, r.getStatus().name());
        ps.setInt(2, r.getResponseCount());
        ps.setDouble(3, r.getOverallScore());
        ps.setString(4, r.getPdfPath());
        ps.setString(5, r.getHtmlPath());
        ps.setString(6, r.getDecidedBy());
        ps.setTimestamp(7, r.getDecisionDate() == null ? null : Timestamp.valueOf(r.getDecisionDate()));
        ps.setString(8, r.getDeanComment());
    }

    @Override
    public Report findById(long id) {
        ArrayList<Report> list = query("SELECT * FROM reports WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public Report findBySession(long sessionId) {
        ArrayList<Report> list = query("SELECT * FROM reports WHERE session_id = ? ORDER BY id DESC", sessionId);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public ArrayList<Report> findAll() {
        return query("SELECT * FROM reports WHERE id > ? ORDER BY id DESC", 0);
    }

    private ArrayList<Report> query(String sql, long value) {
        ArrayList<Report> list = new ArrayList<Report>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toReport(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read reports", e);
        }
        return list;
    }

    private Report toReport(ResultSet rs) throws SQLException {
        Report r = new Report(rs.getLong("session_id"));
        r.setId(rs.getLong("id"));
        r.setStatus(ReportStatus.valueOf(rs.getString("status")));
        r.setResponseCount(rs.getInt("response_count"));
        r.setOverallScore(rs.getDouble("overall_score"));
        r.setPdfPath(rs.getString("pdf_path"));
        r.setHtmlPath(rs.getString("html_path"));
        r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        r.setDecidedBy(rs.getString("decided_by"));
        Timestamp decided = rs.getTimestamp("decision_date");
        r.setDecisionDate(decided == null ? null : decided.toLocalDateTime());
        r.setDeanComment(rs.getString("dean_comment"));
        return r;
    }
}
