CREATE DATABASE IF NOT EXISTS employee_management;
USE employee_management;


DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS department;

CREATE TABLE department (
    dept_id    INT AUTO_INCREMENT PRIMARY KEY,
    dept_name  VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE employee (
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
    ('Sujeet', 'Kumar',  'sujeet.kumar@example.com',  '9876543210', 115000.00, 1, '2026-09-16'),
    ('Pranav', 'Ranjan', 'pranav.ranjan@example.com', '9876500011',  75000.00, 2, '2026-11-15'),
    ('Rosh',   'Gupta',  'rosh.gupta@example.com',    '9876511122',  60000.00, 3, '2026-03-20'),
    ('Aisha',  'Khan',   'aisha.khan@example.com',    '9876522233',  98000.00, 1, '2025-07-01'),
    ('Vikram', 'Das',    'vikram.das@example.com',    '9876533344',  82000.00, 1, '2025-02-11'),
    ('Neha',   'Sharma', 'neha.sharma@example.com',   '9876544455',  67000.00, 2, '2026-05-30');
