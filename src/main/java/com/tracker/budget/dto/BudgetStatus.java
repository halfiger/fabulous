package com.tracker.budget.dto;

import java.math.BigDecimal;

public record BudgetStatus(
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal overspentAmount,
        boolean exceeded
) {
}
