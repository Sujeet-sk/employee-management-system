# Employee Management System

A console-based Java application to manage employee records, using JDBC and MySQL with a clean layered architecture (model → DAO → UI).

## Tech Stack
- Java (Core Java, OOP)
- JDBC (`mysql-connector-j`)
- MySQL

## Features
- Full CRUD: add, view, update, delete employees
- Search employees by department
- Input validation (email format, non-empty names, non-negative salary) done at the model layer
- Structured exception handling for both SQL errors (e.g. duplicate email) and user input errors
- Clean separation of concerns: `Employee` (model) → `EmployeeDAO` (data access) → `EmployeeManagementApp` (UI/menu)

## Project Structure
```
employee-management-system/
├── src/
│   ├── Employee.java              # model class, encapsulation + validation
│   ├── DBConnection.java          # JDBC connection helper
│   ├── EmployeeDAO.java           # all SQL lives here (CRUD)
│   └── EmployeeManagementApp.java # console menu / entry point
├── sql/
│   └── schema.sql                 # creates DB, tables, seed data
└── README.md
```

## How to Run

**Prerequisites:** JDK 14 or later (uses text blocks and switch expressions) and a running MySQL server.

1. **Create the database.** In MySQL:
   ```
   mysql -u root -p < sql/schema.sql
   ```

2. **Get the JDBC driver.** Download `mysql-connector-j` (the MySQL Connector/J jar) and note its path.

3. **Update credentials** in `src/DBConnection.java`:
   ```java
   private static final String DB_USER = "root";
   private static final String DB_PASSWORD = "your_password_here";
   ```

4. **Compile and run** (from the `employee-management-system/` folder):
   ```
   javac -d bin src/*.java
   java -cp "bin;path\to\mysql-connector-j-8.x.x.jar" EmployeeManagementApp
   ```
   On Mac/Linux, use `:` instead of `;` in the classpath.