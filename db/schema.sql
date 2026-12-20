CREATE DATABASE IF NOT EXISTS employee_management;
USE employee_management;



CREATE TABLE IF NOT EXISTS department (
    dept_id    INT AUTO_INCREMENT PRIMARY KEY,
    dept_name  VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS employee (
    emp_id      INT AUTO_INCREMENT PRIMARY KEY,
    first_name  VARCHAR(50)   NOT NULL,
    last_name   VARCHAR(50)   NOT NULL,
    email       VARCHAR(100)  NOT NULL UNIQUE,
    phone       VARCHAR(15),
    salary      DECIMAL(10,2) NOT NULL CHECK (salary >= 0),
    dept_id     INT,
    hire_date   DATE          NOT NULL,
    CONSTRAINT fk_employee_department
        FOREIGN KEY (dept_id) REFERENCES department(dept_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);


CREATE INDEX idx_employee_dept ON employee(dept_id);



INSERT INTO department (dept_name) VALUES
    ('Software'),
    ('Developer'),
    ('Embedded'),
    ('Cyber Security');

INSERT INTO employee (first_name, last_name, email, phone, salary, dept_id, hire_date) VALUES
    ('Alex', 'Morgan', 'alex.morgan@example.com', NULL, 115000.00, 1, '2026-09-16'),
    ('Jordan', 'Taylor', 'jordan.taylor@example.com', NULL,  75000.00, 2, '2026-11-15'),
    ('Casey', 'Wilson', 'casey.wilson@example.com', NULL,  60000.00, 3, '2026-03-20'),
    ('Jamie', 'Parker', 'jamie.parker@example.com', NULL,  98000.00, 1, '2025-07-01'),
    ('Robin', 'Clark', 'robin.clark@example.com', NULL,  82000.00, 1, '2025-02-11'),
    ('Sam', 'Reed', 'sam.reed@example.com', NULL,  67000.00, 2, '2026-05-30');
