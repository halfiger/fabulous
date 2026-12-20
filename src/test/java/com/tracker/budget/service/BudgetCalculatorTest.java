package com.tracker.budget.service;


import com.tracker.budget.dto.BudgetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тестування математики розрахунку бюджету (BudgetCalculator)")
class BudgetCalculatorTest {

    private BudgetCalculator calculator;

    @BeforeEach
    void setUp () {
        calculator = new BudgetCalculator();
    }

    @Test
    @DisplayName("1. Витрати менші за ліміт - залишок додатній, перевищення відсутнє")
    void calculate_WhenSpentIsLessThanLimit_ShouldReturnPositiveRemaining () {
        //Arrange (Given)
        BigDecimal limitAmount = new BigDecimal("5000.00");
        BigDecimal spentAmount = new BigDecimal("3200.00");
        //Act (When)
        BudgetStatus status = calculator.calculate(limitAmount, spentAmount);
        //Assert (Then)
        assertEquals (0, new BigDecimal("1800.0").compareTo(status.remainingAmount()));
        assertEquals (0, BigDecimal.ZERO.compareTo(status.overspentAmount()));
        assertFalse (status.exceeded());
    }

    @Test
    @DisplayName("2. Витрати точно дорівнюють ліміту - залишок 0.00, перевищення відсутнє")
    void calculate_WhenSpentEqualsLimitShouldReturnZeroRemaining() {
        //Arrange
        BigDecimal limitAmount = new BigDecimal ("5000.00");
        BigDecimal spentAmount = new BigDecimal ("5000");

        //Act
        BudgetStatus status = calculator.calculate(limitAmount, spentAmount);

        //Assert
        assertEquals (0, BigDecimal.ZERO.compareTo(status.remainingAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(status.overspentAmount()));
        assertFalse(status.exceeded());
    }

    @Test
    @DisplayName("2 Витрати більші за ліміт - залишок відємний, прапорець exceed = true")
    void calculate_WhenSpentExceedsLimit_ShouldReturnOverspentStatus () {
        //Arrange
        BigDecimal limitAmount = new BigDecimal("5000.00");
        BigDecimal spentAmount = new BigDecimal("6200.00");

        //Act
        BudgetStatus status = calculator.calculate(limitAmount, spentAmount);

        //Assert
        assertEquals(0, new BigDecimal ("-1200.00").compareTo(status.remainingAmount()));
        assertEquals (0, new BigDecimal("1200.00").compareTo(status.overspentAmount()));
        assertTrue(status.exceeded());
    }

    @Test
    @DisplayName("4 Порожні витрати null - залишок дорівнює повному ліміту")
    void calculate_WhenSpentIsNull_ShouldHandleAsZero() {
        //Arrange
        BigDecimal limitAmount = new BigDecimal("5000");

        //Act
        BudgetStatus status = calculator.calculate(limitAmount, null);

        //Assert
        assertEquals(0, limitAmount.compareTo(status.remainingAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(status.spentAmount()));
        assertFalse (status.exceeded());
    }
}
