import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/**
 * EmployeeDAO.java
 *
 * Data Access Object: the ONLY class that talks to the database directly.
 * Keeping SQL isolated here means the rest of the app (menu / business logic)
 * never sees a JDBC type. Uses PreparedStatement everywhere to avoid SQL
 * injection, and try-with-resources so connections/statements always close.
 */
public class EmployeeDAO {

    // ----- CREATE -----
    public boolean addEmployee(Employee emp) {
        String sql = "INSERT INTO employee (first_name, last_name, email, phone, salary, dept_id, hire_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, emp.getFirstName());
            ps.setString(2, emp.getLastName());
            ps.setString(3, emp.getEmail());
            ps.setString(4, emp.getPhone());
            ps.setDouble(5, emp.getSalary());
            ps.setInt(6, emp.getDeptId());
            ps.setString(7, emp.getHireDate());

            return ps.executeUpdate() == 1;

        } catch (SQLIntegrityConstraintViolationException dup) {
            System.out.println("Error: an employee with that email already exists.");
            return false;
        } catch (SQLException e) {
            System.out.println("Database error while adding employee: " + e.getMessage());
            return false;
        }
    }

    // ----- READ (all) -----
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.*, d.dept_name FROM employee e "
                + "LEFT JOIN department d ON e.dept_id = d.dept_id "
                + "ORDER BY e.emp_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                employees.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching employees: " + e.getMessage());
        }
        return employees;
    }

    // ----- READ (single, by id) -----
    public Employee getEmployeeById(int empId) {
        String sql = "SELECT e.*, d.dept_name FROM employee e "
                + "LEFT JOIN department d ON e.dept_id = d.dept_id "
                + "WHERE e.emp_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching employee: " + e.getMessage());
        }
        return null;
    }

    // ----- UPDATE -----
    public boolean updateEmployee(Employee emp) {
        String sql = "UPDATE employee SET first_name=?, last_name=?, email=?, phone=?, "
                + "salary=?, dept_id=?, hire_date=? WHERE emp_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, emp.getFirstName());
            ps.setString(2, emp.getLastName());
            ps.setString(3, emp.getEmail());
            ps.setString(4, emp.getPhone());
            ps.setDouble(5, emp.getSalary());
            ps.setInt(6, emp.getDeptId());
            ps.setString(7, emp.getHireDate());
            ps.setInt(8, emp.getEmpId());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error while updating employee: " + e.getMessage());
            return false;
        }
    }

    // ----- DELETE -----
    public boolean deleteEmployee(int empId) {
        String sql = "DELETE FROM employee WHERE emp_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Database error while deleting employee: " + e.getMessage());
            return false;
        }
    }

    // ----- Extra: search by department (shows a non-trivial query) -----
    public List<Employee> getEmployeesByDept(int deptId) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.*, d.dept_name FROM employee e "
                + "LEFT JOIN department d ON e.dept_id = d.dept_id "
                + "WHERE e.dept_id = ? ORDER BY e.salary DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while filtering by department: " + e.getMessage());
        }
        return employees;
    }

    // ----- helper: map one ResultSet row -> Employee object -----
    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setEmpId(rs.getInt("emp_id"));
        emp.setFirstName(rs.getString("first_name"));
        emp.setLastName(rs.getString("last_name"));
        emp.setEmail(rs.getString("email"));
        emp.setPhone(rs.getString("phone"));
        emp.setSalary(rs.getDouble("salary"));
        emp.setDeptId(rs.getInt("dept_id"));
        emp.setDeptName(rs.getString("dept_name"));
        emp.setHireDate(rs.getString("hire_date"));
        return emp;
    }
}
