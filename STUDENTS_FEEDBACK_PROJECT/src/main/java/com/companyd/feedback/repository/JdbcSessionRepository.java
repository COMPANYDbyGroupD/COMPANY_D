package com.companyd.feedback.repository;

import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.SessionStatus;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * SessionRepository using JDBC. The question ids are kept in one column as "1001,1002,1003".
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcSessionRepository implements SessionRepository {

    private final Database database;

    public JdbcSessionRepository(Database database) {
        this.database = database;
    }

    @Override
    public ArrayList<FeedbackSession> findAll() {
        ArrayList<FeedbackSession> list = new ArrayList<FeedbackSession>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM feedback_sessions ORDER BY id DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toSession(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read sessions", e);
        }
        return list;
    }

    @Override
    public FeedbackSession findById(long id) {
        return findOne("SELECT * FROM feedback_sessions WHERE id = ?", String.valueOf(id));
    }

    @Override
    public FeedbackSession findByToken(String publicToken) {
        return findOne("SELECT * FROM feedback_sessions WHERE public_token = ?", publicToken);
    }

    private FeedbackSession findOne(String sql, String value) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toSession(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read session", e);
        }
    }

    @Override
    public void save(FeedbackSession s) {
        StringBuilder ids = new StringBuilder();
        for (Long id : s.getQuestionIds()) {
            if (ids.length() > 0) {
                ids.append(',');
            }
            ids.append(id);
        }
        try (Connection con = database.getConnection()) {
            if (s.getId() == 0) {
                String sql = "INSERT INTO feedback_sessions (public_token, module_code, lecturer_id, semester_id, "
                        + "open_date, close_date, enrolment, status, question_ids) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, s.getPublicToken());
                    ps.setString(2, s.getModuleCode());
                    ps.setLong(3, s.getLecturerId());
                    ps.setLong(4, s.getSemesterId());
                    ps.setDate(5, Date.valueOf(s.getOpenDate()));
                    ps.setDate(6, Date.valueOf(s.getCloseDate()));
                    ps.setInt(7, s.getEnrolment());
                    ps.setString(8, s.getStatus().name());
                    ps.setString(9, ids.toString());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        s.setId(keys.getLong(1));
                    }
                }
            } else {
                String sql = "UPDATE feedback_sessions SET status = ?, question_ids = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, s.getStatus().name());
                    ps.setString(2, ids.toString());
                    ps.setLong(3, s.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save session", e);
        }
    }

    private FeedbackSession toSession(ResultSet rs) throws SQLException {
        FeedbackSession s = new FeedbackSession(rs.getString("module_code"), rs.getLong("lecturer_id"),
                rs.getLong("semester_id"), rs.getDate("open_date").toLocalDate(),
                rs.getDate("close_date").toLocalDate(), rs.getInt("enrolment"));
        s.setId(rs.getLong("id"));
        s.setPublicToken(rs.getString("public_token"));
        s.setStatus(SessionStatus.valueOf(rs.getString("status")));
        ArrayList<Long> ids = new ArrayList<Long>();
        String joined = rs.getString("question_ids");
        if (joined != null && !joined.isEmpty()) {
            for (String part : joined.split(",")) {
                ids.add(Long.parseLong(part.trim()));
            }
        }
        s.setQuestionIds(ids);
        return s;
    }
}
