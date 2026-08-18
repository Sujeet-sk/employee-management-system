/**
 * Employee.java
 *
 * Model class representing an employee record.
 * Demonstrates ENCAPSULATION: all fields are private and only
 * accessible through getters/setters, with basic validation
 * baked into the setters so a bad object can never be constructed.
 */
public class Employee {

    private int empId;          // 0 for a new (not-yet-saved) employee
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private double salary;
    private int deptId;
    private String deptName;    // convenience field filled in by joins, not stored directly
    private String hireDate;    // stored as ISO string (yyyy-MM-dd) for simplicity

    public Employee() {
    }

    public Employee(int empId, String firstName, String lastName, String email,
                     String phone, double salary, int deptId, String hireDate) {
        setEmpId(empId);
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setPhone(phone);
        setSalary(salary);
        setDeptId(deptId);
        setHireDate(hireDate);
    }

    // ----- Getters & Setters (with light validation) -----

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty.");
        }
        this.firstName = firstName.trim();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty.");
        }
        this.lastName = lastName.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        if (salary < 0) {
            throw new IllegalArgumentException("Salary cannot be negative.");
        }
        this.salary = salary;
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getHireDate() {
        return hireDate;
    }

    public void setHireDate(String hireDate) {
        this.hireDate = hireDate;
    }

    @Override
    public String toString() {
        return String.format("#%-4d %-12s %-12s %-28s %-12s ₹%-10.2f %-15s %s",
                empId, firstName, lastName, email, phone, salary,
                deptName != null ? deptName : ("dept#" + deptId), hireDate);
    }
}
