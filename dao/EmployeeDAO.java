package com.payroll.dao;

import com.payroll.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeDAO {

    private static final String SELECT_WITH_DEPT =
            "SELECT e.employee_id, e.first_name, e.last_name, e.email, e.phone, " +
            "e.department_id, d.department_name, e.job_title, e.hire_date, e.base_salary, e.status " +
            "FROM employees e LEFT JOIN departments d ON e.department_id = d.department_id ";

    public List<Employee> findAll() throws SQLException {
        return query(SELECT_WITH_DEPT + "ORDER BY e.last_name, e.first_name");
    }

    public List<Employee> findActive() throws SQLException {
        return query(SELECT_WITH_DEPT + "WHERE e.status = 'ACTIVE' ORDER BY e.last_name, e.first_name");
    }

    public Optional<Employee> findById(int id) throws SQLException {
        List<Employee> results = query(SELECT_WITH_DEPT + "WHERE e.employee_id = ?", id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public int insert(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees (first_name, last_name, email, phone, department_id, " +
                     "job_title, hire_date, base_salary, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindEmployee(ps, employee);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert employee");
    }

    public boolean update(Employee employee) throws SQLException {
        String sql = "UPDATE employees SET first_name = ?, last_name = ?, email = ?, phone = ?, " +
                     "department_id = ?, job_title = ?, hire_date = ?, base_salary = ?, status = ? " +
                     "WHERE employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindEmployee(ps, employee);
            ps.setInt(10, employee.getEmployeeId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindEmployee(PreparedStatement ps, Employee employee) throws SQLException {
        ps.setString(1, employee.getFirstName());
        ps.setString(2, employee.getLastName());
        ps.setString(3, employee.getEmail());
        ps.setString(4, employee.getPhone());
        ps.setInt(5, employee.getDepartmentId());
        ps.setString(6, employee.getJobTitle());
        ps.setDate(7, Date.valueOf(employee.getHireDate()));
        ps.setBigDecimal(8, employee.getBaseSalary());
        ps.setString(9, employee.getStatus());
    }

    private List<Employee> query(String sql, Object... params) throws SQLException {
        List<Employee> employees = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapRow(rs));
                }
            }
        }
        return employees;
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmployeeId(rs.getInt("employee_id"));
        employee.setFirstName(rs.getString("first_name"));
        employee.setLastName(rs.getString("last_name"));
        employee.setEmail(rs.getString("email"));
        employee.setPhone(rs.getString("phone"));
        employee.setDepartmentId(rs.getInt("department_id"));
        employee.setDepartmentName(rs.getString("department_name"));
        employee.setJobTitle(rs.getString("job_title"));
        employee.setHireDate(rs.getDate("hire_date").toLocalDate());
        employee.setBaseSalary(rs.getBigDecimal("base_salary"));
        employee.setStatus(rs.getString("status"));
        return employee;
    }
}
