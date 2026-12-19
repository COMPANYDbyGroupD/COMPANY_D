package com.companyd.feedback.repository;

import com.companyd.feedback.model.CourseModule;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * ModuleRepository using JDBC.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public class JdbcModuleRepository implements ModuleRepository {

    private final Database database;

    public JdbcModuleRepository(Database database) {
        this.database = database;
    }

    @Override
    public ArrayList<CourseModule> findAll() {
        ArrayList<CourseModule> list = new ArrayList<CourseModule>();
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM modules ORDER BY code");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toModule(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read modules", e);
        }
        return list;
    }

    @Override
    public CourseModule findByCode(String code) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM modules WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toModule(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read module " + code, e);
        }
    }

    @Override
    public void insert(CourseModule module) {
        write("INSERT INTO modules (name, module_level, code) VALUES (?, ?, ?)", module);
    }

    @Override
    public void update(CourseModule module) {
        write("UPDATE modules SET name = ?, module_level = ? WHERE code = ?", module);
    }

    private void write(String sql, CourseModule module) {
        try (Connection con = database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, module.getName());
            ps.setInt(2, module.getLevel());
            ps.setString(3, module.getCode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not save module " + module.getCode(), e);
        }
    }

    private CourseModule toModule(ResultSet rs) throws SQLException {
        return new CourseModule(rs.getString("code"), rs.getString("name"), rs.getInt("module_level"));
    }
}
