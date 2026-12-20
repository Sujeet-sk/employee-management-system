# Employee Management System

A console-based Java application for managing employee records, department assignments and payroll reports. It is built with core Java, JDBC and MySQL, and follows a layered design that keeps business logic, database access and user interaction separate.

## Features

- Add, view, update and delete employee records.
- Search employees by department.
- Generate department-wise reports covering employee counts, salaries and payroll.
- Move an employee to another department inside a single database transaction, so a failed update is rolled back instead of leaving partial data.
- Validate user input and handle database exceptions.

## Tech Stack

| Technology | Purpose |
| --- | --- |
| Java 17 | Application code |
| JDBC (`PreparedStatement`) | Database access with parameterized queries |
| MySQL | Relational database |
| HikariCP | Connection pooling |
| Maven | Build and dependency management |
| JUnit 5 | Unit testing |

## Architecture

The application is split into layers, each with one clear responsibility:

```
Console UI -> Service -> DAO -> Database
```

- **Console UI:** reads user input and displays results.
- **Service:** contains business logic and validation.
- **DAO:** runs the SQL queries and manages transactions.
- **Model:** holds the employee and department entities.

## Database Design

Employees belong to departments, which makes it a one-to-many relationship. The schema uses primary keys, foreign keys, constraints and indexes. The reports use SQL joins and aggregate functions. The full schema is in `db/schema.sql`.

## Getting Started

### Prerequisites

- JDK 17 or later
- Maven
- MySQL

### 1. Set up the database

Run `db/schema.sql` in your MySQL client to create the database and tables. You only need to do this once, for the initial setup.

### 2. Configure the connection

Copy the example configuration file to the project root:

```
cp src/main/resources/db.properties.example db.properties
```

Open `db.properties` and enter your database username and password. A dedicated database account with only the permissions the application needs is recommended.

The real `db.properties` file is excluded from Git and from the packaged application, so your credentials are never committed.

### 3. Build and test

```
mvn clean package
```

### 4. Run

```
java -jar target/employee-management-system.jar
```

## Testing

The unit tests cover employee validation and the service layer. They run without a live database connection.

```
mvn test
```

## Author

**Sujeet Kumar**

- GitHub: [github.com/Sujeet-sk](https://github.com/Sujeet-sk)
- LinkedIn: [linkedin.com/in/sujeet-kumar13](https://linkedin.com/in/sujeet-kumar13)
