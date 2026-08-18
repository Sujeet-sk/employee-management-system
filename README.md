# Employee Management System

A console-based Java application to manage employee records using JDBC and MySQL, built to demonstrate core OOP and database programming skills.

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
   java -cp "bin:path/to/mysql-connector-j-8.x.x.jar" EmployeeManagementApp
   ```
   On Windows, use `;` instead of `:` in the classpath.

## Interview Talking Points (quick revision)

- **Why JDBC and not an ORM?** Chose plain JDBC deliberately to show I understand what's happening under the hood — connection, PreparedStatement, ResultSet — before relying on abstractions like Hibernate/JPA.
- **PreparedStatement everywhere** → prevents SQL injection and lets the driver handle type-safe parameter binding.
- **try-with-resources** on every `Connection`/`Statement`/`ResultSet` → guarantees resources close even if an exception is thrown, avoiding connection leaks.
- **DAO pattern**: `EmployeeDAO` is the only class touching SQL. If I switched databases or added a REST layer, only this class would change — the model and UI wouldn't need to know.
- **Encapsulation in `Employee`**: setters validate before assigning, so an invalid object (bad email, negative salary) can never exist in memory — the *class itself* enforces its own invariants.
- **Exception handling layers**: `SQLIntegrityConstraintViolationException` is caught separately from generic `SQLException` to give a specific, useful message on duplicate email (a UNIQUE constraint violation) instead of a generic DB error.
- **Possible extensions to mention if asked "what would you add?"**: pagination for `getAllEmployees()`, a `Department` DAO for full department CRUD, unit tests with an in-memory H2 database, hashing/auth if this became multi-user.
