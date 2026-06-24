package com.payroll.model;

import java.math.BigDecimal;

public class PayrollDetail {
    private int detailId;
    private int payrollId;
    private int employeeId;
    private String employeeName;
    private BigDecimal baseSalary;
    private BigDecimal bonus;
    private BigDecimal grossPay;
    private BigDecimal taxDeduction;
    private BigDecimal pfDeduction;
    private BigDecimal otherDeduction;
    private BigDecimal netPay;

    public PayrollDetail() {}

    public int getDetailId() { return detailId; }
    public void setDetailId(int detailId) { this.detailId = detailId; }

    public int getPayrollId() { return payrollId; }
    public void setPayrollId(int payrollId) { this.payrollId = payrollId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }

    public BigDecimal getBonus() { return bonus; }
    public void setBonus(BigDecimal bonus) { this.bonus = bonus; }

    public BigDecimal getGrossPay() { return grossPay; }
    public void setGrossPay(BigDecimal grossPay) { this.grossPay = grossPay; }

    public BigDecimal getTaxDeduction() { return taxDeduction; }
    public void setTaxDeduction(BigDecimal taxDeduction) { this.taxDeduction = taxDeduction; }

    public BigDecimal getPfDeduction() { return pfDeduction; }
    public void setPfDeduction(BigDecimal pfDeduction) { this.pfDeduction = pfDeduction; }

    public BigDecimal getOtherDeduction() { return otherDeduction; }
    public void setOtherDeduction(BigDecimal otherDeduction) { this.otherDeduction = otherDeduction; }

    public BigDecimal getNetPay() { return netPay; }
    public void setNetPay(BigDecimal netPay) { this.netPay = netPay; }

    public BigDecimal getTotalDeductions() {
        return taxDeduction.add(pfDeduction).add(otherDeduction);
    }

    @Override
    public String toString() {
        return String.format("  %s | Gross: $%,.2f | Deductions: $%,.2f | Net: $%,.2f",
                employeeName, grossPay, getTotalDeductions(), netPay);
    }
}
