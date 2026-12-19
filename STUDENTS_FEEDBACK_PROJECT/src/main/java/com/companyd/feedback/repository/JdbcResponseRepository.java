package com.companyd.feedback.repository;

import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.FeedbackResponse;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * ResponseRepository using JDBC. A response and its answers are saved together
 * in one transaction, so we never keep half a response.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcResponseRepository implements ResponseRepository {

    private final Database database;

    public JdbcResponseRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(FeedbackResponse response) {
        try (Connection con = database.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO responses (id, session_id, submitted_date) VALUES (?, ?, ?)")) {
                    ps.setString(1, response.getId());
                    ps.setLong(2, response.getSessionId());
                    ps.setDate(3, Date.valueOf(response.getSubmittedDate()));
                    ps.executeUpdate();
                }
                String sql = "INSERT INTO answers (response_id, question_id, rating_value, selected_option, text_value) "
                        + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    for (Answer answer : response.getAnswers()) {
                        ps.setString(1, response.getId());
                        ps.setLong(2, answer.getQuestionId());
                        if (answer.getRating() == null) {
                            ps.setNull(3, java.sql.Types.INTEGER);
                        } else {
                            ps.setInt(3, answer.getRating());
                        }
                        ps.setString(4, answer.getOption());
                        ps.setString(5, answer.getText());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save response", e);
        }
    }

    @Override
    public ArrayList<FeedbackResponse> findBySession(long sessionId) {
        // First read the responses, then all their answers with one query.
        LinkedHashMap<String, ArrayList<Answer>> answersById = new LinkedHashMap<String, ArrayList<Answer>>();
        LinkedHashMap<String, java.time.LocalDate> dates = new LinkedHashMap<String, java.time.LocalDate>();
        try (Connection con = database.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id, submitted_date FROM responses WHERE session_id = ?")) {
                ps.setLong(1, sessionId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String id = rs.getString("id");
                        answersById.put(id, new ArrayList<Answer>());
                        dates.put(id, rs.getDate("submitted_date").toLocalDate());
                    }
                }
            }
            String sql = "SELECT a.* FROM answers a JOIN responses r ON a.response_id = r.id WHERE r.session_id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, sessionId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int rating = rs.getInt("rating_value");
                        Integer ratingValue = rs.wasNull() ? null : Integer.valueOf(rating);
                        Answer answer = new Answer(rs.getLong("question_id"), ratingValue,
                                rs.getString("selected_option"), rs.getString("text_value"));
                        ArrayList<Answer> list = answersById.get(rs.getString("response_id"));
                        if (list != null) {
                            list.add(answer);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read responses", e);
        }
        ArrayList<FeedbackResponse> result = new ArrayList<FeedbackResponse>();
        for (String id : answersById.keySet()) {
            result.add(new FeedbackResponse(id, sessionId, dates.get(id), answersById.get(id)));
        }
        return result;
    }

    @Override
    public int countBySession(long sessionId) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM responses WHERE session_id = ?")) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not count responses", e);
        }
    }

    @Override
    public int countAll() {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM responses");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Could not count responses", e);
        }
    }
}
