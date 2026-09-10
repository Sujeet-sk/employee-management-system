package com.sujeet.ems.dao;

import com.sujeet.ems.db.DataSourceProvider;
import com.sujeet.ems.model.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class DepartmentDAO {

    public List<Department> findAll() {
        String sql = "SELECT dept_id, dept_name FROM department ORDER BY dept_id";
        List<Department> result = new ArrayList<>();

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new Department(rs.getInt("dept_id"), rs.getString("dept_name")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load departments", e);
        }
        return result;
    }

    public Optional<Department> findById(int deptId) {
        String sql = "SELECT dept_id, dept_name FROM department WHERE dept_id = ?";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(
                            new Department(rs.getInt("dept_id"), rs.getString("dept_name")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load department " + deptId, e);
        }
        return Optional.empty();
    }
}
