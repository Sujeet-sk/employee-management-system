package com.sujeet.ems.model;

import java.util.Objects;


public class Department {

    private int deptId;
    private String deptName;

    public Department() {
    }

    public Department(int deptId, String deptName) {
        this.deptId = deptId;
        setDeptName(deptName);
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        if (deptName == null || deptName.trim().isEmpty()) {
            throw new IllegalArgumentException("Department name cannot be empty.");
        }
        this.deptName = deptName.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department that)) return false;
        return deptId == that.deptId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(deptId);
    }

    @Override
    public String toString() {
        return String.format("#%-3d %s", deptId, deptName);
    }
}
