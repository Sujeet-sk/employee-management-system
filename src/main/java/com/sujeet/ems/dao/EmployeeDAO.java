package com.sujeet.ems.dao;

import com.sujeet.ems.db.DataSourceProvider;
import com.sujeet.ems.model.Employee;
import com.sujeet.ems.report.DepartmentReport;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class EmployeeDAO {

    private static final String SELECT_BASE =
            "SELECT e.emp_id, e.first_name, e.last_name, e.email, e.phone, " +
            "e.salary, e.dept_id, e.hire_date, d.dept_name " +
            "FROM employee e LEFT JOIN department d ON e.dept_id = d.dept_id ";


    public Employee insert(Employee emp) {
        String sql = "INSERT INTO employee " +
                "(first_name, last_name, email, phone, salary, dept_id, hire_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindInsertOrUpdate(ps, emp);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    emp.setEmpId(keys.getInt(1));
                }
            }
            return emp;

        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new DuplicateEmailException(
                    "An employee with email '" + emp.getEmail() + "' already exists.", dup);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to insert employee", e);
        }
    }

    //READ -------------------------------------------------------------------
    public List<Employee> findAll() {
        String sql = SELECT_BASE + "ORDER BY e.emp_id";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Employee> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch employees", e);
        }
    }

    public Optional<Employee> findById(int empId) {
        String sql = SELECT_BASE + "WHERE e.emp_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch employee " + empId, e);
        }
        return Optional.empty();
    }

    public List<Employee> findByDepartment(int deptId) {
        String sql = SELECT_BASE + "WHERE e.dept_id = ? ORDER BY e.salary DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Employee> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to filter by department " + deptId, e);
        }
    }

    //UPDATE ----------------------------------------------------------------- 
    public boolean update(Employee emp) {
        String sql = "UPDATE employee SET first_name=?, last_name=?, email=?, " +
                "phone=?, salary=?, dept_id=?, hire_date=? WHERE emp_id=?";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindInsertOrUpdate(ps, emp);
            ps.setInt(8, emp.getEmpId());
            return ps.executeUpdate() == 1;

        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new DuplicateEmailException(
                    "Another employee already uses email '" + emp.getEmail() + "'.", dup);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update employee " + emp.getEmpId(), e);
        }
    }

    //DELETE ----------------------------------------------------------------- 
    public boolean deleteById(int empId) {
        String sql = "DELETE FROM employee WHERE emp_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete employee " + empId, e);
        }
    }

    //TRANSACTIONAL OP -------------------------------------------------------
   
    public int reassignDepartment(int fromDeptId, int toDeptId) {
        String sql = "UPDATE employee SET dept_id = ? WHERE dept_id = ?";
        Connection conn = null;
        try {
            conn = DataSourceProvider.getConnection();
            conn.setAutoCommit(false);                

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, toDeptId);
                ps.setInt(2, fromDeptId);
                int moved = ps.executeUpdate();

                conn.commit();                         
                return moved;
            } catch (SQLException inner) {
                conn.rollback();                       
                throw new DataAccessException(
                        "Reassignment rolled back; no rows were changed.", inner);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to start reassignment transaction", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);         
                    conn.close();                      
                } catch (SQLException ignored) {
                    
                }
            }
        }
    }

    //REPORT QUERY-----------------------------------------------------------
   
    public List<DepartmentReport> departmentReport() {
        String sql =
                "SELECT d.dept_id, d.dept_name, " +
                "       COUNT(e.emp_id)  AS head_count, " +
                "       AVG(e.salary)    AS avg_salary, " +
                "       MIN(e.salary)    AS min_salary, " +
                "       MAX(e.salary)    AS max_salary, " +
                "       COALESCE(SUM(e.salary), 0) AS total_payroll " +
                "FROM department d " +
                "LEFT JOIN employee e ON e.dept_id = d.dept_id " +
                "GROUP BY d.dept_id, d.dept_name " +
                "ORDER BY total_payroll DESC";

        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<DepartmentReport> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(new DepartmentReport(
                        rs.getInt("dept_id"),
                        rs.getString("dept_name"),
                        rs.getLong("head_count"),
                        rs.getBigDecimal("avg_salary"),
                        rs.getBigDecimal("min_salary"),
                        rs.getBigDecimal("max_salary"),
                        rs.getBigDecimal("total_payroll")));
            }
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to build department report", e);
        }
    }

    //HELPERS ---------------------------------------------------------------
    private void bindInsertOrUpdate(PreparedStatement ps, Employee emp) throws SQLException {
        ps.setString(1, emp.getFirstName());
        ps.setString(2, emp.getLastName());
        ps.setString(3, emp.getEmail());
        ps.setString(4, emp.getPhone());
        ps.setBigDecimal(5, emp.getSalary());
        ps.setInt(6, emp.getDeptId());
        ps.setDate(7, Date.valueOf(emp.getHireDate()));
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setEmpId(rs.getInt("emp_id"));
        emp.setFirstName(rs.getString("first_name"));
        emp.setLastName(rs.getString("last_name"));
        emp.setEmail(rs.getString("email"));
        emp.setPhone(rs.getString("phone"));
        emp.setSalary(rs.getBigDecimal("salary"));
        emp.setDeptId(rs.getInt("dept_id"));
        emp.setDeptName(rs.getString("dept_name"));
        Date d = rs.getDate("hire_date");
        if (d != null) {
            emp.setHireDate(d.toLocalDate());
        }
        return emp;
    }
}
