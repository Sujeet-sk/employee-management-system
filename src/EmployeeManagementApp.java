import java.util.List;
import java.util.Scanner;

/**
 * EmployeeManagementApp.java
 *
 * Entry point: a console-driven menu that exercises full CRUD through
 * EmployeeDAO. Kept deliberately simple (no framework) so every line
 * of control flow is easy to explain in an interview.
 */
public class EmployeeManagementApp {

    private static final EmployeeDAO dao = new EmployeeDAO();
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> listAll();
                case 2 -> addEmployee();
                case 3 -> updateEmployee();
                case 4 -> deleteEmployee();
                case 5 -> searchByDept();
                case 0 -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid choice, try again.");
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("""

                ===== EMPLOYEE MANAGEMENT SYSTEM =====
                1. View all employees
                2. Add employee
                3. Update employee
                4. Delete employee
                5. Search employees by department
                0. Exit
                """);
    }

    private static void listAll() {
        List<Employee> employees = dao.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        employees.forEach(System.out::println);
    }

    private static void addEmployee() {
        try {
            System.out.print("First name: ");
            String first = sc.nextLine();
            System.out.print("Last name: ");
            String last = sc.nextLine();
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Phone: ");
            String phone = sc.nextLine();
            double salary = readDouble("Salary: ");
            int deptId = readInt("Department ID: ");
            System.out.print("Hire date (yyyy-MM-dd): ");
            String hireDate = sc.nextLine();

            Employee emp = new Employee(0, first, last, email, phone, salary, deptId, hireDate);

            if (dao.addEmployee(emp)) {
                System.out.println("Employee added successfully.");
            } else {
                System.out.println("Failed to add employee.");
            }
        } catch (IllegalArgumentException validationError) {
            // Thrown by Employee's setters (e.g. bad email format)
            System.out.println("Validation error: " + validationError.getMessage());
        }
    }

    private static void updateEmployee() {
        int id = readInt("Enter employee ID to update: ");
        Employee existing = dao.getEmployeeById(id);
        if (existing == null) {
            System.out.println("No employee found with ID " + id);
            return;
        }

        try {
            System.out.println("Leave a field blank to keep its current value.");

            System.out.print("First name [" + existing.getFirstName() + "]: ");
            String first = sc.nextLine();
            if (!first.isBlank()) existing.setFirstName(first);

            System.out.print("Last name [" + existing.getLastName() + "]: ");
            String last = sc.nextLine();
            if (!last.isBlank()) existing.setLastName(last);

            System.out.print("Email [" + existing.getEmail() + "]: ");
            String email = sc.nextLine();
            if (!email.isBlank()) existing.setEmail(email);

            System.out.print("Salary [" + existing.getSalary() + "]: ");
            String salaryStr = sc.nextLine();
            if (!salaryStr.isBlank()) existing.setSalary(Double.parseDouble(salaryStr));

            if (dao.updateEmployee(existing)) {
                System.out.println("Employee updated successfully.");
            } else {
                System.out.println("Failed to update employee.");
            }
        } catch (IllegalArgumentException validationError) {
            System.out.println("Validation error: " + validationError.getMessage());
        }
    }

    private static void deleteEmployee() {
        int id = readInt("Enter employee ID to delete: ");
        if (dao.deleteEmployee(id)) {
            System.out.println("Employee deleted.");
        } else {
            System.out.println("Delete failed (check the ID exists).");
        }
    }

    private static void searchByDept() {
        int deptId = readInt("Enter department ID: ");
        List<Employee> employees = dao.getEmployeesByDept(deptId);
        if (employees.isEmpty()) {
            System.out.println("No employees in that department.");
            return;
        }
        employees.forEach(System.out::println);
    }

    // ----- input helpers with basic validation loops -----

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine();
            try {
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
