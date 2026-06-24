package com.payroll.ui;

import com.payroll.model.Department;
import com.payroll.model.Employee;
import com.payroll.model.PayrollDetail;
import com.payroll.model.PayrollRun;
import com.payroll.service.DepartmentService;
import com.payroll.service.EmployeeService;
import com.payroll.service.PayrollService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class PayrollConsole {
    private final Scanner scanner = new Scanner(System.in);
    private final DepartmentService departmentService = new DepartmentService();
    private final EmployeeService employeeService = new EmployeeService();
    private final PayrollService payrollService = new PayrollService();

  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void start() {
        printBanner();
        boolean running = true;

        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1 -> manageEmployees();
                    case 2 -> manageDepartments();
                    case 3 -> processPayroll();
                    case 4 -> viewPayrollHistory();
                    case 5 -> viewEmployeePaySlip();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Thank you for using the Payroll Management System. Goodbye!");
    }

    private void printBanner() {
        System.out.println("=".repeat(55));
        System.out.println("     EMPLOYEE PAYROLL MANAGEMENT SYSTEM");
        System.out.println("=".repeat(55));
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println("--- Main Menu ---");
        System.out.println("1. Manage Employees");
        System.out.println("2. Manage Departments");
        System.out.println("3. Process Monthly Payroll");
        System.out.println("4. View Payroll History");
        System.out.println("5. View Employee Pay Slip");
        System.out.println("0. Exit");
    }

    private void manageEmployees() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Employee Management ---");
            System.out.println("1. List All Employees");
            System.out.println("2. Add Employee");
            System.out.println("3. Update Employee");
            System.out.println("4. Deactivate Employee");
            System.out.println("0. Back");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> listEmployees();
                case 2 -> addEmployee();
                case 3 -> updateEmployee();
                case 4 -> deactivateEmployee();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listEmployees() throws SQLException {
        List<Employee> employees = employeeService.getAllEmployees();
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.println("\nID | Name | Title | Department | Salary | Status");
        System.out.println("-".repeat(70));
        for (Employee e : employees) {
            System.out.println(e);
        }
    }

    private void addEmployee() throws SQLException {
        System.out.println("\n--- Add New Employee ---");
        listDepartmentsBrief();

        Employee employee = new Employee();
        employee.setFirstName(readLine("First name: "));
        employee.setLastName(readLine("Last name: "));
        employee.setEmail(readLine("Email: "));
        employee.setPhone(readLine("Phone: "));
        employee.setDepartmentId(readInt("Department ID: "));
        employee.setJobTitle(readLine("Job title: "));
        employee.setHireDate(readDate("Hire date (yyyy-MM-dd): "));
        employee.setBaseSalary(readBigDecimal("Annual base salary: "));
        employee.setStatus("ACTIVE");

        int id = employeeService.addEmployee(employee);
        System.out.println("Employee added successfully with ID: " + id);
    }

    private void updateEmployee() throws SQLException {
        int id = readInt("Enter employee ID to update: ");
        Optional<Employee> existing = employeeService.getEmployee(id);
        if (existing.isEmpty()) {
            System.out.println("Employee not found.");
            return;
        }

        Employee employee = existing.get();
        listDepartmentsBrief();

        System.out.println("Leave blank to keep current value.");
        employee.setFirstName(readOptional("First name", employee.getFirstName()));
        employee.setLastName(readOptional("Last name", employee.getLastName()));
        employee.setEmail(readOptional("Email", employee.getEmail()));
        employee.setPhone(readOptional("Phone", employee.getPhone()));
        employee.setDepartmentId(readOptionalInt("Department ID", employee.getDepartmentId()));
        employee.setJobTitle(readOptional("Job title", employee.getJobTitle()));
        employee.setHireDate(readOptionalDate("Hire date (yyyy-MM-dd)", employee.getHireDate()));
        employee.setBaseSalary(readOptionalBigDecimal("Annual base salary", employee.getBaseSalary()));

        if (employeeService.updateEmployee(employee)) {
            System.out.println("Employee updated successfully.");
        } else {
            System.out.println("Failed to update employee.");
        }
    }

    private void deactivateEmployee() throws SQLException {
        int id = readInt("Enter employee ID to deactivate: ");
        if (employeeService.deactivateEmployee(id)) {
            System.out.println("Employee deactivated.");
        } else {
            System.out.println("Employee not found.");
        }
    }

    private void manageDepartments() throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Department Management ---");
            System.out.println("1. List Departments");
            System.out.println("2. Add Department");
            System.out.println("3. Update Department");
            System.out.println("4. Delete Department");
            System.out.println("0. Back");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> listDepartments();
                case 2 -> addDepartment();
                case 3 -> updateDepartment();
                case 4 -> deleteDepartment();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listDepartments() throws SQLException {
        List<Department> departments = departmentService.getAllDepartments();
        if (departments.isEmpty()) {
            System.out.println("No departments found.");
            return;
        }
        for (Department d : departments) {
            System.out.println(d);
        }
    }

    private void listDepartmentsBrief() throws SQLException {
        System.out.println("Available departments:");
        listDepartments();
    }

    private void addDepartment() throws SQLException {
        String name = readLine("Department name: ");
        String description = readLine("Description: ");
        int id = departmentService.addDepartment(name, description);
        System.out.println("Department added with ID: " + id);
    }

    private void updateDepartment() throws SQLException {
        int id = readInt("Department ID: ");
        Optional<Department> existing = departmentService.getDepartment(id);
        if (existing.isEmpty()) {
            System.out.println("Department not found.");
            return;
        }
        Department dept = existing.get();
        String name = readOptional("Department name", dept.getDepartmentName());
        String description = readOptional("Description", dept.getDescription());
        if (departmentService.updateDepartment(id, name, description)) {
            System.out.println("Department updated.");
        }
    }

    private void deleteDepartment() throws SQLException {
        int id = readInt("Department ID to delete: ");
        try {
            if (departmentService.deleteDepartment(id)) {
                System.out.println("Department deleted.");
            } else {
                System.out.println("Department not found.");
            }
        } catch (SQLException e) {
            System.out.println("Cannot delete department. It may have employees assigned.");
        }
    }

    private void processPayroll() throws SQLException {
        String payPeriod = readLine("Enter pay period (YYYY-MM, e.g. 2026-06): ");
        PayrollRun run = payrollService.processPayroll(payPeriod);

        System.out.println("\nPayroll processed successfully!");
        System.out.println(run);
        System.out.println("\nEmployee Breakdown:");
        for (PayrollDetail detail : run.getDetails()) {
            System.out.println(detail);
        }
    }

    private void viewPayrollHistory() throws SQLException {
        List<PayrollRun> runs = payrollService.getAllPayrollRuns();
        if (runs.isEmpty()) {
            System.out.println("No payroll runs found.");
            return;
        }
        System.out.println("\n--- Payroll History ---");
        for (PayrollRun run : runs) {
            System.out.println(run);
        }

        int payrollId = readInt("\nEnter payroll ID for details (0 to skip): ");
        if (payrollId > 0) {
            Optional<PayrollRun> run = payrollService.getPayrollRun(payrollId);
            if (run.isPresent()) {
                System.out.println("\nDetails for " + run.get().getPayPeriod() + ":");
                for (PayrollDetail detail : run.get().getDetails()) {
                    System.out.println(detail);
                }
            } else {
                System.out.println("Payroll run not found.");
            }
        }
    }

    private void viewEmployeePaySlip() throws SQLException {
        int employeeId = readInt("Enter employee ID: ");
        Optional<Employee> employee = employeeService.getEmployee(employeeId);
        if (employee.isEmpty()) {
            System.out.println("Employee not found.");
            return;
        }

        List<PayrollDetail> history = payrollService.getEmployeePayrollHistory(employeeId);
        if (history.isEmpty()) {
            System.out.println("No payroll records for this employee.");
            return;
        }

        System.out.println("\nPay slip history for " + employee.get().getFullName() + ":");
        for (PayrollDetail detail : history) {
            printPaySlip(detail);
        }
    }

    private void printPaySlip(PayrollDetail detail) {
        System.out.println("-".repeat(40));
        System.out.printf("Payroll ID : %d%n", detail.getPayrollId());
        System.out.printf("Base Salary: $%,.2f%n", detail.getBaseSalary());
        System.out.printf("Bonus      : $%,.2f%n", detail.getBonus());
        System.out.printf("Gross Pay  : $%,.2f%n", detail.getGrossPay());
        System.out.printf("Tax (20%%)  : $%,.2f%n", detail.getTaxDeduction());
        System.out.printf("PF (5%%)    : $%,.2f%n", detail.getPfDeduction());
        System.out.printf("Other Ded. : $%,.2f%n", detail.getOtherDeduction());
        System.out.printf("Net Pay    : $%,.2f%n", detail.getNetPay());
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private BigDecimal readBigDecimal(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Please enter date as yyyy-MM-dd.");
            }
        }
    }

    private String readOptional(String prompt, String current) {
        String input = readLine(prompt + " [" + current + "]: ");
        return input.isEmpty() ? current : input;
    }

    private int readOptionalInt(String prompt, int current) {
        String input = readLine(prompt + " [" + current + "]: ");
        if (input.isEmpty()) return current;
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number, keeping current value.");
            return current;
        }
    }

    private LocalDate readOptionalDate(String prompt, LocalDate current) {
        String input = readLine(prompt + " [" + current + "]: ");
        if (input.isEmpty()) return current;
        try {
            return LocalDate.parse(input, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date, keeping current value.");
            return current;
        }
    }

    private BigDecimal readOptionalBigDecimal(String prompt, BigDecimal current) {
        String input = readLine(prompt + " [" + current + "]: ");
        if (input.isEmpty()) return current;
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount, keeping current value.");
            return current;
        }
    }
}
