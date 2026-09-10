package com.sujeet.ems.ui;

import com.sujeet.ems.dao.DataAccessException;
import com.sujeet.ems.dao.DepartmentDAO;
import com.sujeet.ems.dao.DuplicateEmailException;
import com.sujeet.ems.dao.EmployeeDAO;
import com.sujeet.ems.db.DataSourceProvider;
import com.sujeet.ems.model.Department;
import com.sujeet.ems.model.Employee;
import com.sujeet.ems.report.DepartmentReport;
import com.sujeet.ems.service.EmployeeService;
import com.sujeet.ems.util.ConsoleReader;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;


public class EmployeeManagementApp {

    private final EmployeeService service;
    private final ConsoleReader in;

    public EmployeeManagementApp(EmployeeService service, ConsoleReader in) {
        this.service = service;
        this.in = in;
    }

    public static void main(String[] args) {
       
        EmployeeDAO employeeDAO = new EmployeeDAO();
        DepartmentDAO departmentDAO = new DepartmentDAO();
        EmployeeService service = new EmployeeService(employeeDAO, departmentDAO);

        try (Scanner scanner = new Scanner(System.in)) {
            ConsoleReader reader = new ConsoleReader(scanner);
            new EmployeeManagementApp(service, reader).run();
        } finally {
            DataSourceProvider.shutdown(); 
        }
    }

    public void run() {
        System.out.println("Connecting to the database...");
        try {
            service.listDepartments(); 
        } catch (DataAccessException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            System.out.println("Check your settings in src/main/resources/db.properties.");
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = in.readInt("Enter choice: ");
            System.out.println();
            try {
                switch (choice) {
                    case 1 -> listAll();
                    case 2 -> addEmployee();
                    case 3 -> updateEmployee();
                    case 4 -> deleteEmployee();
                    case 5 -> searchByDepartment();
                    case 6 -> showDepartmentReport();
                    case 7 -> reassignDepartment();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice, try again.");
                }
            } catch (IllegalArgumentException validation) {
                System.out.println("Input error: " + validation.getMessage());
            } catch (DuplicateEmailException dup) {
                System.out.println(dup.getMessage());
            } catch (DataAccessException dae) {
                System.out.println("Database error: " + dae.getMessage());
            }
            System.out.println();
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("""
                ===== EMPLOYEE MANAGEMENT SYSTEM =====
                1. View all employees
                2. Add employee
                3. Update employee
                4. Delete employee
                5. Search employees by department
                6. Department report (count, salary stats, payroll)
                7. Reassign a whole department (transactional)
                0. Exit""");
    }

    //ACTIONS -----------------------------------------------------------------
    private void listAll() {
        List<Employee> employees = service.listAll();
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        employees.forEach(System.out::println);
    }

    private void addEmployee() {
        String first = in.readLine("First name: ");
        String last = in.readLine("Last name: ");
        String email = in.readLine("Email: ");
        String phone = in.readOptionalLine("Phone (optional): ");
        BigDecimal salary = in.readMoney("Salary: ");
        showDepartments();
        int deptId = in.readInt("Department ID: ");
        LocalDate hireDate = in.readDate("Hire date (yyyy-MM-dd): ");

        Employee emp = new Employee(0, first, last, email, phone, salary, deptId, hireDate);
        Employee saved = service.addEmployee(emp);
        System.out.println("Employee added with ID " + saved.getEmpId() + ".");
    }

    private void updateEmployee() {
        int id = in.readInt("Enter employee ID to update: ");
        Optional<Employee> maybe = service.findById(id);
        if (maybe.isEmpty()) {
            System.out.println("No employee found with ID " + id);
            return;
        }
        Employee emp = maybe.get();
        System.out.println("Leave a field blank to keep its current value.");

        String first = in.readOptionalLine("First name [" + emp.getFirstName() + "]: ");
        if (first != null) emp.setFirstName(first);

        String last = in.readOptionalLine("Last name [" + emp.getLastName() + "]: ");
        if (last != null) emp.setLastName(last);

        String email = in.readOptionalLine("Email [" + emp.getEmail() + "]: ");
        if (email != null) emp.setEmail(email);

        String salary = in.readOptionalLine("Salary [" + emp.getSalary() + "]: ");
        if (salary != null) emp.setSalary(new BigDecimal(salary));

        boolean ok = service.updateEmployee(emp);
        System.out.println(ok ? "Employee updated." : "Update failed.");
    }

    private void deleteEmployee() {
        int id = in.readInt("Enter employee ID to delete: ");
        boolean ok = service.removeEmployee(id);
        System.out.println(ok ? "Employee deleted." : "Delete failed (check the ID exists).");
    }

    private void searchByDepartment() {
        showDepartments();
        int deptId = in.readInt("Enter department ID: ");
        List<Employee> employees = service.listByDepartment(deptId);
        if (employees.isEmpty()) {
            System.out.println("No employees in that department.");
            return;
        }
        employees.forEach(System.out::println);
    }

    private void showDepartmentReport() {
        List<DepartmentReport> report = service.departmentReport();
        System.out.println(DepartmentReport.tableHeader());
        System.out.println("-".repeat(86));
        report.forEach(row -> System.out.println(row.toTableRow()));
    }

    private void reassignDepartment() {
        showDepartments();
        int from = in.readInt("Move employees FROM department ID: ");
        int to = in.readInt("Move them TO department ID: ");
        int moved = service.reassignDepartment(from, to);
        System.out.println(moved + " employee(s) reassigned.");
    }

    private void showDepartments() {
        System.out.println("Departments:");
        for (Department d : service.listDepartments()) {
            System.out.println("  " + d);
        }
    }
}
