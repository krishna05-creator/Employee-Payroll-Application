package com.payroll.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PayrollRun {
    private int payrollId;
    private String payPeriod;
    private LocalDate runDate;
    private String status;
    private BigDecimal totalGross;
    private BigDecimal totalDeductions;
    private BigDecimal totalNet;
    private List<PayrollDetail> details = new ArrayList<>();

    public PayrollRun() {}

    public int getPayrollId() { return payrollId; }
    public void setPayrollId(int payrollId) { this.payrollId = payrollId; }

    public String getPayPeriod() { return payPeriod; }
    public void setPayPeriod(String payPeriod) { this.payPeriod = payPeriod; }

    public LocalDate getRunDate() { return runDate; }
    public void setRunDate(LocalDate runDate) { this.runDate = runDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalGross() { return totalGross; }
    public void setTotalGross(BigDecimal totalGross) { this.totalGross = totalGross; }

    public BigDecimal getTotalDeductions() { return totalDeductions; }
    public void setTotalDeductions(BigDecimal totalDeductions) { this.totalDeductions = totalDeductions; }

    public BigDecimal getTotalNet() { return totalNet; }
    public void setTotalNet(BigDecimal totalNet) { this.totalNet = totalNet; }

    public List<PayrollDetail> getDetails() { return details; }
    public void setDetails(List<PayrollDetail> details) { this.details = details; }

    @Override
    public String toString() {
        return String.format("[%d] Period: %s | Run: %s | Gross: $%,.2f | Net: $%,.2f",
                payrollId, payPeriod, runDate, totalGross, totalNet);
    }
}
