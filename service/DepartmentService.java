package com.payroll.service;

import com.payroll.dao.DepartmentDAO;
import com.payroll.model.Department;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DepartmentService {
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public List<Department> getAllDepartments() throws SQLException {
        return departmentDAO.findAll();
    }

    public Optional<Department> getDepartment(int id) throws SQLException {
        return departmentDAO.findById(id);
    }

    public int addDepartment(String name, String description) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Department name is required.");
        }
        Department department = new Department();
        department.setDepartmentName(name.trim());
        department.setDescription(description != null ? description.trim() : "");
        return departmentDAO.insert(department);
    }

    public boolean updateDepartment(int id, String name, String description) throws SQLException {
        Optional<Department> existing = departmentDAO.findById(id);
        if (existing.isEmpty()) {
            return false;
        }
        Department department = existing.get();
        department.setDepartmentName(name.trim());
        department.setDescription(description != null ? description.trim() : "");
        return departmentDAO.update(department);
    }

    public boolean deleteDepartment(int id) throws SQLException {
        return departmentDAO.delete(id);
    }
}
