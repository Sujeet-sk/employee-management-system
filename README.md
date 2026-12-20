# Employee Management System

A console-based Java application for managing employee records,
department assignments and payroll reports using JDBC and MySQL.

## Features

- Create, view, update and delete employee records.
- Search employees by department.
- Generate department-wise salary and payroll reports.
- Reassign employees between departments using transactions.
- Validate employee information and handle database exceptions.

## Tech Stack

- Java 17
- JDBC
- MySQL
- HikariCP
- Maven
- JUnit 5

## Architecture

The application follows a layered architecture:

    Console UI -> Service -> DAO -> Database

Business logic, database operations and console interactions
are maintained in separate packages.

## Getting Started

### 1. Database setup

Create a local MySQL database using db/schema.sql.
Run this script only for initial setup.

### 2. Database configuration

Copy the example configuration to the project root:

    cp src/main/resources/db.properties.example db.properties

Update the database username and password in db.properties.
Use a dedicated database account with appropriate permissions.

The actual configuration file is excluded from Git and the
packaged application.

### 3. Build and test

    mvn clean package

### 4. Run

    java -jar target/employee-management-system.jar

## Testing

Unit tests cover employee validation and service-layer operations
without requiring a live database connection.

    mvn test

## Author

Sujeet Kumar

GitHub: https://github.com/Sujeet-sk
