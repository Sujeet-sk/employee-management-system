-- Employee Management System - Database Schema
-- Run this once in MySQL before starting the app.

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
    ('Engineering'), ('Human Resources'), ('Sales'), ('Finance');

INSERT INTO employee (first_name, last_name, email, phone, salary, dept_id, hire_date) VALUES
    ('Aarav', 'Sharma', 'aarav.sharma@example.com', '9876543210', 55000.00, 1, '2023-06-01'),
    ('Priya', 'Verma',  'priya.verma@example.com',  '9876500011', 48000.00, 2, '2022-11-15'),
    ('Rohan', 'Gupta',  'rohan.gupta@example.com',  '9876511122', 62000.00, 3, '2024-01-20');
