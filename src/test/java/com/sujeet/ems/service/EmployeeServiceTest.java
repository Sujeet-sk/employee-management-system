package com.sujeet.ems.service;

import com.sujeet.ems.dao.DepartmentDAO;
import com.sujeet.ems.dao.EmployeeDAO;
import com.sujeet.ems.model.Department;
import com.sujeet.ems.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


class EmployeeServiceTest {

    private static class FakeDepartmentDAO extends DepartmentDAO {
        @Override
        public Optional<Department> findById(int deptId) {
            return deptId == 1
                    ? Optional.of(new Department(1, "Software"))
                    : Optional.empty();
        }
        @Override
        public List<Department> findAll() {
            return List.of(new Department(1, "Software"));
        }
    }

    private static class FakeEmployeeDAO extends EmployeeDAO {
        final List<Employee> store = new ArrayList<>();
        int nextId = 1;

        @Override
        public Employee insert(Employee emp) {
            emp.setEmpId(nextId++);
            store.add(emp);
            return emp;
        }
        @Override
        public boolean deleteById(int empId) {
            return store.removeIf(e -> e.getEmpId() == empId);
        }
    }

    private FakeEmployeeDAO fakeEmployeeDAO;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        fakeEmployeeDAO = new FakeEmployeeDAO();
        service = new EmployeeService(fakeEmployeeDAO, new FakeDepartmentDAO());
    }

    private Employee sample(int deptId) {
        return new Employee(0, "Aline", "Roy", "aline@example.com",
                null, new BigDecimal("40000"), deptId, LocalDate.of(2026, 1, 1));
    }

    @Test
    @DisplayName("adding an employee to a valid department succeeds and assigns an id")
    void addToValidDepartment() {
        Employee saved = service.addEmployee(sample(1));
        assertEquals(1, saved.getEmpId());
        assertEquals(1, fakeEmployeeDAO.store.size());
    }

    @Test
    @DisplayName("adding an employee to an unknown department is rejected before any insert")
    void addToUnknownDepartmentRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addEmployee(sample(99)));
        assertTrue(fakeEmployeeDAO.store.isEmpty(), "nothing should have been inserted");
    }

    @Test
    @DisplayName("reassigning a department onto itself is rejected")
    void reassignToSameDepartmentRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reassignDepartment(1, 1));
    }

    @Test
    @DisplayName("removing an existing employee returns true")
    void removeExistingEmployee() {
        Employee saved = service.addEmployee(sample(1));
        assertTrue(service.removeEmployee(saved.getEmpId()));
    }
}
