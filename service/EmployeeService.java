package com.payroll.service;

import com.payroll.dao.EmployeeDAO;
import com.payroll.model.Employee;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class EmployeeService {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public List<Employee> getAllEmployees() throws SQLException {
        return employeeDAO.findAll();
    }

    public List<Employee> getActiveEmployees() throws SQLException {
        return employeeDAO.findActive();
    }

    public Optional<Employee> getEmployee(int id) throws SQLException {
        return employeeDAO.findById(id);
    }

    public int addEmployee(Employee employee) throws SQLException {
        validateEmployee(employee);
        return employeeDAO.insert(employee);
    }

    public boolean updateEmployee(Employee employee) throws SQLException {
        validateEmployee(employee);
        if (employee.getEmployeeId() <= 0) {
            throw new IllegalArgumentException("Valid employee ID is required.");
        }
        return employeeDAO.update(employee);
    }

    public boolean deactivateEmployee(int id) throws SQLException {
        Optional<Employee> employee = employeeDAO.findById(id);
        if (employee.isEmpty()) {
            return false;
        }
        Employee e = employee.get();
        e.setStatus("INACTIVE");
        return employeeDAO.update(e);
    }

    public boolean deleteEmployee(int id) throws SQLException {
        return employeeDAO.delete(id);
    }

    private void validateEmployee(Employee employee) {
        if (employee.getFirstName() == null || employee.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required.");
        }
        if (employee.getLastName() == null || employee.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required.");
        }
        if (employee.getEmail() == null || !EMAIL_PATTERN.matcher(employee.getEmail()).matches()) {
            throw new IllegalArgumentException("Valid email is required.");
        }
        if (employee.getHireDate() == null) {
            throw new IllegalArgumentException("Hire date is required.");
        }
        if (employee.getHireDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Hire date cannot be in the future.");
        }
        if (employee.getBaseSalary() == null || employee.getBaseSalary().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base salary must be greater than zero.");
        }
        if (employee.getDepartmentId() <= 0) {
            throw new IllegalArgumentException("Department is required.");
        }
        if (employee.getStatus() == null || employee.getStatus().isBlank()) {
            employee.setStatus("ACTIVE");
        }
    }
}
