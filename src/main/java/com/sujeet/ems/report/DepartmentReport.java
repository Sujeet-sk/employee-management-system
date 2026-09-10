package com.sujeet.ems.report;

import java.math.BigDecimal;


public record DepartmentReport(
        int deptId,
        String deptName,
        long employeeCount,
        BigDecimal avgSalary,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        BigDecimal totalPayroll) {

    private static String money(BigDecimal v) {
        return v == null ? "-" : v.toPlainString();
    }

    public String toTableRow() {
        return String.format("%-16s %8d %14s %14s %14s %16s",
                deptName,
                employeeCount,
                money(avgSalary),
                money(minSalary),
                money(maxSalary),
                money(totalPayroll));
    }

    public static String tableHeader() {
        return String.format("%-16s %8s %14s %14s %14s %16s",
                "Department", "Count", "Avg Salary", "Min Salary", "Max Salary", "Total Payroll");
    }
}
