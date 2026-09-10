package com.sujeet.ems.service;

import com.sujeet.ems.dao.DepartmentDAO;
import com.sujeet.ems.dao.EmployeeDAO;
import com.sujeet.ems.model.Department;
import com.sujeet.ems.model.Employee;
import com.sujeet.ems.report.DepartmentReport;

import java.util.List;
import java.util.Optional;


public class EmployeeService {

    private final EmployeeDAO employeeDAO;
    private final DepartmentDAO departmentDAO;

    public EmployeeService(EmployeeDAO employeeDAO, DepartmentDAO departmentDAO) {
        this.employeeDAO = employeeDAO;
        this.departmentDAO = departmentDAO;
    }

    //CREATE / EDIT ----------------------------------------------------------- 
    
    public Employee addEmployee(Employee employee) {
        requireExistingDepartment(employee.getDeptId());
        return employeeDAO.insert(employee);
    }

    public boolean updateEmployee(Employee employee) {
        requireExistingDepartment(employee.getDeptId());
        return employeeDAO.update(employee);
    }

    public boolean removeEmployee(int empId) {
        return employeeDAO.deleteById(empId);
    }

    //READ -------------------------------------------------------------------- 
    public List<Employee> listAll() {
        return employeeDAO.findAll();
    }

    public Optional<Employee> findById(int empId) {
        return employeeDAO.findById(empId);
    }

    public List<Employee> listByDepartment(int deptId) {
        requireExistingDepartment(deptId);
        return employeeDAO.findByDepartment(deptId);
    }

    public List<Department> listDepartments() {
        return departmentDAO.findAll();
    }

    //REPORT ------------------------------------------------------------------ 
    public List<DepartmentReport> departmentReport() {
        return employeeDAO.departmentReport();
    }

    //TRANSCATION --------------------------------------------------------------- 
    
    public int reassignDepartment(int fromDeptId, int toDeptId) {
        requireExistingDepartment(fromDeptId);
        requireExistingDepartment(toDeptId);
        if (fromDeptId == toDeptId) {
            throw new IllegalArgumentException("Source and target departments are the same.");
        }
        return employeeDAO.reassignDepartment(fromDeptId, toDeptId);
    }

    //HELPER ---------------------------------------------------------------------
    private void requireExistingDepartment(int deptId) {
        if (departmentDAO.findById(deptId).isEmpty()) {
            throw new IllegalArgumentException("No department exists with id " + deptId);
        }
    }
}
