package com.payroll.dao;

import com.payroll.model.PayrollDetail;
import com.payroll.model.PayrollRun;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PayrollDAO {

    public List<PayrollRun> findAllRuns() throws SQLException {
        String sql = "SELECT payroll_id, pay_period, run_date, status, total_gross, total_deductions, total_net " +
                     "FROM payroll_runs ORDER BY pay_period DESC";
        List<PayrollRun> runs = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                runs.add(mapRun(rs));
            }
        }
        return runs;
    }

    public Optional<PayrollRun> findRunById(int payrollId) throws SQLException {
        String sql = "SELECT payroll_id, pay_period, run_date, status, total_gross, total_deductions, total_net " +
                     "FROM payroll_runs WHERE payroll_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payrollId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PayrollRun run = mapRun(rs);
                    run.setDetails(findDetailsByPayrollId(payrollId));
                    return Optional.of(run);
                }
            }
        }
        return Optional.empty();
    }

    public boolean payPeriodExists(String payPeriod) throws SQLException {
        String sql = "SELECT 1 FROM payroll_runs WHERE pay_period = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payPeriod);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insertRun(PayrollRun run) throws SQLException {
        String sql = "INSERT INTO payroll_runs (pay_period, run_date, status, total_gross, total_deductions, total_net) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, run.getPayPeriod());
            ps.setDate(2, Date.valueOf(run.getRunDate()));
            ps.setString(3, run.getStatus());
            ps.setBigDecimal(4, run.getTotalGross());
            ps.setBigDecimal(5, run.getTotalDeductions());
            ps.setBigDecimal(6, run.getTotalNet());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert payroll run");
    }

    public void insertDetail(PayrollDetail detail) throws SQLException {
        String sql = "INSERT INTO payroll_details (payroll_id, employee_id, base_salary, bonus, gross_pay, " +
                     "tax_deduction, pf_deduction, other_deduction, net_pay) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detail.getPayrollId());
            ps.setInt(2, detail.getEmployeeId());
            ps.setBigDecimal(3, detail.getBaseSalary());
            ps.setBigDecimal(4, detail.getBonus());
            ps.setBigDecimal(5, detail.getGrossPay());
            ps.setBigDecimal(6, detail.getTaxDeduction());
            ps.setBigDecimal(7, detail.getPfDeduction());
            ps.setBigDecimal(8, detail.getOtherDeduction());
            ps.setBigDecimal(9, detail.getNetPay());
            ps.executeUpdate();
        }
    }

    public List<PayrollDetail> findDetailsByPayrollId(int payrollId) throws SQLException {
        String sql = "SELECT pd.detail_id, pd.payroll_id, pd.employee_id, " +
                     "CONCAT(e.first_name, ' ', e.last_name) AS employee_name, " +
                     "pd.base_salary, pd.bonus, pd.gross_pay, pd.tax_deduction, pd.pf_deduction, " +
                     "pd.other_deduction, pd.net_pay " +
                     "FROM payroll_details pd " +
                     "JOIN employees e ON pd.employee_id = e.employee_id " +
                     "WHERE pd.payroll_id = ? ORDER BY e.last_name";

        List<PayrollDetail> details = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payrollId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(mapDetail(rs));
                }
            }
        }
        return details;
    }

    public List<PayrollDetail> findDetailsByEmployeeId(int employeeId) throws SQLException {
        String sql = "SELECT pd.detail_id, pd.payroll_id, pd.employee_id, " +
                     "CONCAT(e.first_name, ' ', e.last_name) AS employee_name, " +
                     "pd.base_salary, pd.bonus, pd.gross_pay, pd.tax_deduction, pd.pf_deduction, " +
                     "pd.other_deduction, pd.net_pay " +
                     "FROM payroll_details pd " +
                     "JOIN employees e ON pd.employee_id = e.employee_id " +
                     "WHERE pd.employee_id = ? ORDER BY pd.payroll_id DESC";

        List<PayrollDetail> details = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.add(mapDetail(rs));
                }
            }
        }
        return details;
    }

    private PayrollRun mapRun(ResultSet rs) throws SQLException {
        PayrollRun run = new PayrollRun();
        run.setPayrollId(rs.getInt("payroll_id"));
        run.setPayPeriod(rs.getString("pay_period"));
        run.setRunDate(rs.getDate("run_date").toLocalDate());
        run.setStatus(rs.getString("status"));
        run.setTotalGross(rs.getBigDecimal("total_gross"));
        run.setTotalDeductions(rs.getBigDecimal("total_deductions"));
        run.setTotalNet(rs.getBigDecimal("total_net"));
        return run;
    }

    private PayrollDetail mapDetail(ResultSet rs) throws SQLException {
        PayrollDetail detail = new PayrollDetail();
        detail.setDetailId(rs.getInt("detail_id"));
        detail.setPayrollId(rs.getInt("payroll_id"));
        detail.setEmployeeId(rs.getInt("employee_id"));
        detail.setEmployeeName(rs.getString("employee_name"));
        detail.setBaseSalary(rs.getBigDecimal("base_salary"));
        detail.setBonus(rs.getBigDecimal("bonus"));
        detail.setGrossPay(rs.getBigDecimal("gross_pay"));
        detail.setTaxDeduction(rs.getBigDecimal("tax_deduction"));
        detail.setPfDeduction(rs.getBigDecimal("pf_deduction"));
        detail.setOtherDeduction(rs.getBigDecimal("other_deduction"));
        detail.setNetPay(rs.getBigDecimal("net_pay"));
        return detail;
    }
}
