package com.companyd.feedback.repository;

import com.companyd.feedback.model.MultipleChoiceQuestion;
import com.companyd.feedback.model.Question;
import com.companyd.feedback.model.QuestionType;
import com.companyd.feedback.model.RatingQuestion;
import com.companyd.feedback.model.TextQuestion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * QuestionRepository using JDBC. Multiple choice options are stored in one column,
 * joined with the | character.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcQuestionRepository implements QuestionRepository {

    private final Database database;

    public JdbcQuestionRepository(Database database) {
        this.database = database;
    }

    @Override
    public ArrayList<Question> findAll() {
        ArrayList<Question> list = new ArrayList<Question>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM questions ORDER BY display_order, id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toQuestion(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read questions", e);
        }
        return list;
    }

    @Override
    public Question findById(long id) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM questions WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toQuestion(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read question " + id, e);
        }
    }

    @Override
    public void save(Question question) {
        String options = null;
        if (question instanceof MultipleChoiceQuestion) {
            options = String.join("|", ((MultipleChoiceQuestion) question).getOptions());
        }
        try (Connection con = database.getConnection()) {
            if (question.getId() == 0) {
                String sql = "INSERT INTO questions (prompt, section, mandatory, display_order, active, options, "
                        + "question_type) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    fill(ps, question, options);
                    ps.setString(7, question.getType().name());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        question.setId(keys.getLong(1));
                    }
                }
            } else {
                String sql = "UPDATE questions SET prompt = ?, section = ?, mandatory = ?, display_order = ?, "
                        + "active = ?, options = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    fill(ps, question, options);
                    ps.setLong(7, question.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save question", e);
        }
    }

    private void fill(PreparedStatement ps, Question q, String options) throws SQLException {
        ps.setString(1, q.getPrompt());
        ps.setString(2, q.getSection());
        ps.setBoolean(3, q.isMandatory());
        ps.setInt(4, q.getDisplayOrder());
        ps.setBoolean(5, q.isActive());
        ps.setString(6, options);
    }

    private Question toQuestion(ResultSet rs) throws SQLException {
        QuestionType type = QuestionType.valueOf(rs.getString("question_type"));
        String prompt = rs.getString("prompt");
        String section = rs.getString("section");
        boolean mandatory = rs.getBoolean("mandatory");
        int order = rs.getInt("display_order");
        Question question;
        if (type == QuestionType.RATING) {
            question = new RatingQuestion(prompt, section, mandatory, order);
        } else if (type == QuestionType.MULTIPLE_CHOICE) {
            ArrayList<String> options = new ArrayList<String>();
            String joined = rs.getString("options");
            if (joined != null) {
                for (String option : joined.split("\\|")) {
                    options.add(option);
                }
            }
            question = new MultipleChoiceQuestion(prompt, section, mandatory, order, options);
        } else {
            question = new TextQuestion(prompt, section, mandatory, order);
        }
        question.setId(rs.getLong("id"));
        question.setActive(rs.getBoolean("active"));
        return question;
    }
}
