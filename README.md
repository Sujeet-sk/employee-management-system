# Employee Management System

A layered Java application for managing employee and department records, backed
by MySQL over JDBC. It supports full CRUD, department-based search, a SQL
aggregation report (headcount, salary statistics and total payroll per
department), and an atomic, transactional department-reassignment operation.

## Tech stack
- **Java 17**
- **JDBC** for database access with `PreparedStatement`s throughout
- **MySQL 8** as the relational store
- **HikariCP** for connection pooling
- **JUnit 5** for unit tests
- **Maven** for build and dependency management

## Architecture
The code is organised into layers, each depending only on the one below it:

```
ui  ->  service  ->  dao  ->  db (HikariCP pool)  ->  MySQL
        (rules)      (SQL)
model / report .... plain data objects shared across layers
```

- **model** — `Employee`, `Department`: plain objects that validate their own
  fields. Salary is `BigDecimal` (exact money) and hire date is `LocalDate`.
- **dao** — one class per table. Owns all SQL, wraps `SQLException` in an
  unchecked `DataAccessException`, and contains the transactional
  `reassignDepartment` method.
- **service** — business rules (e.g. "a department must exist before you can add
  an employee to it"). DAOs are injected through the constructor, which is what
  lets the tests swap in in-memory fakes.
- **ui** — a thin console front-end that only reads input and prints output.

## Setup

1. **Create the database and seed data:**
   ```bash
   mysql -u root -p < db/schema.sql
   ```

2. **Set your DB password:** copy the template and fill in your password.
   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   ```
   Then edit `src/main/resources/db.properties` and change `db.password` to your
   local MySQL root password. (The real `db.properties` is gitignored so your
   password is never committed.)

3. **Build and run the tests:**
   ```bash
   mvn clean test
   ```
   The unit tests run without a database connection.

4. **Run the application:**
   ```bash
   mvn -q compile exec:java -Dexec.mainClass=com.sujeet.ems.ui.EmployeeManagementApp
   ```
   or build the fat-jar and run it directly:
   ```bash
   mvn clean package
   java -jar target/employee-management-system.jar
   ```

## Menu options
1. View all employees
2. Add employee
3. Update employee
4. Delete employee
5. Search employees by department
6. Department report — count, avg/min/max salary, total payroll
7. Reassign a whole department (runs inside a transaction)
0. Exit
