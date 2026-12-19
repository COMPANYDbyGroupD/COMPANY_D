package com.companyd.feedback.repository;

import com.companyd.feedback.model.Semester;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * SemesterRepository using JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcSemesterRepository implements SemesterRepository {

    private final Database database;

    public JdbcSemesterRepository(Database database) {
        this.database = database;
    }

    @Override
    public ArrayList<Semester> findAll() {
        ArrayList<Semester> list = new ArrayList<Semester>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM semesters ORDER BY start_date DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toSemester(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read semesters", e);
        }
        return list;
    }

    @Override
    public Semester findById(long id) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM semesters WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toSemester(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read semester " + id, e);
        }
    }

    @Override
    public void insert(Semester semester) {
        String sql = "INSERT INTO semesters (name, start_date, end_date) VALUES (?, ?, ?)";
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, semester.getName());
            ps.setDate(2, Date.valueOf(semester.getStartDate()));
            ps.setDate(3, Date.valueOf(semester.getEndDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                semester.setId(keys.getLong(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save semester", e);
        }
    }

    private Semester toSemester(ResultSet rs) throws SQLException {
        Semester semester = new Semester(rs.getString("name"),
                rs.getDate("start_date").toLocalDate(), rs.getDate("end_date").toLocalDate());
        semester.setId(rs.getLong("id"));
        return semester;
    }
}
