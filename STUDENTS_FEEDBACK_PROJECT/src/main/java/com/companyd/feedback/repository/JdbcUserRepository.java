package com.companyd.feedback.repository;

import com.companyd.feedback.model.Administrator;
import com.companyd.feedback.model.Dean;
import com.companyd.feedback.model.LecturerInCharge;
import com.companyd.feedback.model.Role;
import com.companyd.feedback.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * UserRepository using JDBC. One "users" table holds all three kinds of user;
 * the role column says which Java class to create.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcUserRepository implements UserRepository {

    private final Database database;

    public JdbcUserRepository(Database database) {
        this.database = database;
    }

    @Override
    public User findById(long id) {
        return findOne("SELECT * FROM users WHERE id = ?", String.valueOf(id));
    }

    @Override
    public User findByUsername(String username) {
        return findOne("SELECT * FROM users WHERE username = ?", username);
    }

    private User findOne(String sql, String value) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toUser(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read user", e);
        }
    }

    @Override
    public ArrayList<LecturerInCharge> findAllLecturers() {
        ArrayList<LecturerInCharge> list = new ArrayList<LecturerInCharge>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE role = 'LIC' ORDER BY full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add((LecturerInCharge) toUser(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read lecturers", e);
        }
        return list;
    }

    @Override
    public void save(User user) {
        String department = null;
        if (user instanceof LecturerInCharge) {
            department = ((LecturerInCharge) user).getDepartment();
        }
        try (Connection con = database.getConnection()) {
            if (user.getId() == 0) {
                String sql = "INSERT INTO users (role, username, password_hash, full_name, email, department, active) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, user.getRole().name());
                    ps.setString(2, user.getUsername());
                    ps.setString(3, user.getPasswordHash());
                    ps.setString(4, user.getFullName());
                    ps.setString(5, user.getEmail());
                    ps.setString(6, department);
                    ps.setBoolean(7, user.isActive());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        user.setId(keys.getLong(1));
                    }
                }
            } else {
                String sql = "UPDATE users SET password_hash = ?, full_name = ?, email = ?, department = ?, active = ? "
                        + "WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, user.getPasswordHash());
                    ps.setString(2, user.getFullName());
                    ps.setString(3, user.getEmail());
                    ps.setString(4, department);
                    ps.setBoolean(5, user.isActive());
                    ps.setLong(6, user.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save user " + user.getUsername(), e);
        }
    }

    /** Creates the right subclass for the role (a small factory). */
    private User toUser(ResultSet rs) throws SQLException {
        Role role = Role.valueOf(rs.getString("role"));
        String username = rs.getString("username");
        String name = rs.getString("full_name");
        String email = rs.getString("email");
        User user;
        if (role == Role.ADMIN) {
            user = new Administrator(username, name, email);
        } else if (role == Role.DEAN) {
            user = new Dean(username, name, email);
        } else {
            user = new LecturerInCharge(username, name, email, rs.getString("department"));
        }
        user.setId(rs.getLong("id"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setActive(rs.getBoolean("active"));
        return user;
    }
}
