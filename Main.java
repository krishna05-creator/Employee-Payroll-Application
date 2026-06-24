package com.payroll;

import com.payroll.dao.DatabaseConnection;
import com.payroll.ui.PayrollConsole;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConnection.initializeSchema();
            new PayrollConsole().start();
        } catch (Exception e) {
            System.err.println("Failed to start application: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.close();
        }
    }
}
