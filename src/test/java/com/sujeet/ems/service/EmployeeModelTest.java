package com.sujeet.ems.service;

import com.sujeet.ems.model.Employee;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;


class EmployeeModelTest {

    private Employee validEmployee() {
        return new Employee(0, "Sujeet", "Kumar", "sujeet@example.com",
                "9876543210", new BigDecimal("50000.00"), 1, LocalDate.of(2026, 9, 16));
    }

    @Test
    @DisplayName("a fully valid employee is constructed without error")
    void validEmployeeIsAccepted() {
        Employee e = validEmployee();
        assertEquals("Sujeet", e.getFirstName());
        assertEquals(new BigDecimal("50000.00"), e.getSalary());
    }

    @Test
    @DisplayName("blank first name is rejected")
    void blankFirstNameRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> validEmployee().setFirstName("   "));
    }

    @Test
    @DisplayName("malformed email is rejected")
    void malformedEmailRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> validEmployee().setEmail("not-an-email"));
    }

    @Test
    @DisplayName("negative salary is rejected")
    void negativeSalaryRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> validEmployee().setSalary(new BigDecimal("-1")));
    }

    @Test
    @DisplayName("null hire date is rejected")
    void nullHireDateRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> validEmployee().setHireDate(null));
    }
}
