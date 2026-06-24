package com.payroll.service;

import com.payroll.dao.PayrollDAO;
import com.payroll.model.Employee;
import com.payroll.model.PayrollDetail;
import com.payroll.model.PayrollRun;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class PayrollService {
    private static final BigDecimal MONTHLY_DIVISOR = new BigDecimal("12");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.20");
    private static final BigDecimal PF_RATE = new BigDecimal("0.05");
    private static final Pattern PAY_PERIOD_PATTERN = Pattern.compile("^\\d{4}-\\d{2}$");

    private final PayrollDAO payrollDAO = new PayrollDAO();
    private final EmployeeService employeeService = new EmployeeService();

    public List<PayrollRun> getAllPayrollRuns() throws SQLException {
        return payrollDAO.findAllRuns();
    }

    public Optional<PayrollRun> getPayrollRun(int payrollId) throws SQLException {
        return payrollDAO.findRunById(payrollId);
    }

    public List<PayrollDetail> getEmployeePayrollHistory(int employeeId) throws SQLException {
        return payrollDAO.findDetailsByEmployeeId(employeeId);
    }

    public PayrollRun processPayroll(String payPeriod) throws SQLException {
        validatePayPeriod(payPeriod);

        if (payrollDAO.payPeriodExists(payPeriod)) {
            throw new IllegalArgumentException("Payroll for period " + payPeriod + " already exists.");
        }

        List<Employee> activeEmployees = employeeService.getActiveEmployees();
        if (activeEmployees.isEmpty()) {
            throw new IllegalStateException("No active employees to process payroll.");
        }

        List<PayrollDetail> details = new ArrayList<>();
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalDeductions = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;

        for (Employee employee : activeEmployees) {
            PayrollDetail detail = calculatePayrollDetail(employee);
            details.add(detail);
            totalGross = totalGross.add(detail.getGrossPay());
            totalDeductions = totalDeductions.add(detail.getTotalDeductions());
            totalNet = totalNet.add(detail.getNetPay());
        }

        PayrollRun run = new PayrollRun();
        run.setPayPeriod(payPeriod);
        run.setRunDate(LocalDate.now());
        run.setStatus("COMPLETED");
        run.setTotalGross(totalGross);
        run.setTotalDeductions(totalDeductions);
        run.setTotalNet(totalNet);

        int payrollId = payrollDAO.insertRun(run);
        run.setPayrollId(payrollId);

        for (PayrollDetail detail : details) {
            detail.setPayrollId(payrollId);
            payrollDAO.insertDetail(detail);
        }
        run.setDetails(details);
        return run;
    }

    public PayrollDetail calculatePayrollDetail(Employee employee) {
        BigDecimal monthlyBase = employee.getBaseSalary()
                .divide(MONTHLY_DIVISOR, 2, RoundingMode.HALF_UP);
        BigDecimal bonus = BigDecimal.ZERO;
        BigDecimal grossPay = monthlyBase.add(bonus);

        BigDecimal taxDeduction = grossPay.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pfDeduction = grossPay.multiply(PF_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal otherDeduction = BigDecimal.ZERO;
        BigDecimal netPay = grossPay.subtract(taxDeduction).subtract(pfDeduction).subtract(otherDeduction);

        PayrollDetail detail = new PayrollDetail();
        detail.setEmployeeId(employee.getEmployeeId());
        detail.setEmployeeName(employee.getFullName());
        detail.setBaseSalary(monthlyBase);
        detail.setBonus(bonus);
        detail.setGrossPay(grossPay);
        detail.setTaxDeduction(taxDeduction);
        detail.setPfDeduction(pfDeduction);
        detail.setOtherDeduction(otherDeduction);
        detail.setNetPay(netPay);
        return detail;
    }

    private void validatePayPeriod(String payPeriod) {
        if (payPeriod == null || !PAY_PERIOD_PATTERN.matcher(payPeriod).matches()) {
            throw new IllegalArgumentException("Pay period must be in YYYY-MM format (e.g. 2026-06).");
        }
        try {
            YearMonth.parse(payPeriod, DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid pay period: " + payPeriod);
        }
    }
}
