CREATE DATABASE IF NOT EXISTS employee_management;
USE employee_management;

CREATE TABLE IF NOT EXISTS department (
    dept_id     INT AUTO_INCREMENT PRIMARY KEY,
    dept_name   VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS employee (
    emp_id      INT AUTO_INCREMENT PRIMARY KEY,
    first_name  VARCHAR(50)  NOT NULL,
    last_name   VARCHAR(50)  NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    phone       VARCHAR(15),
    salary      DECIMAL(10,2) NOT NULL CHECK (salary >= 0),
    dept_id     INT,
    hire_date   DATE NOT NULL,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- Seed data so CRUD screens have something to show immediately
INSERT INTO department (dept_name) VALUES
    ('Software'), ('Developer'), ('Embedded'), ('Cyber security');

INSERT INTO employee (first_name, last_name, email, phone, salary, dept_id, hire_date) VALUES
    ('Sujeet', 'Kumar',  'sujeet.kumar@example.com', '9876543210', 115000.00, 1, '2026-09-16'),
    ('Pranav', 'Ranjan', 'pranav.rajan@example.com', '9876500011',  75000.00, 2, '2026-11-15'),
    ('Rosh',   'Gupta',  'rosh.gupta@example.com',   '9876511122',  60000.00, 3, '2026-03-20');