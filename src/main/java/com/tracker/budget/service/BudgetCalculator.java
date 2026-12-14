package com.tracker.budget.service;

import com.tracker.budget.dto.BudgetStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BudgetCalculator {
    public BudgetStatus calculate(BigDecimal limitAmount, BigDecimal spentAmount) {
        BigDecimal safeSpent = spentAmount != null ? spentAmount : BigDecimal.ZERO;
        BigDecimal remainingAmount = limitAmount.subtract(safeSpent);
        boolean exceeded = safeSpent.compareTo(limitAmount) > 0;
        BigDecimal overspentAmount = exceeded ? safeSpent.subtract(limitAmount) : BigDecimal.ZERO;

        return new BudgetStatus(
                limitAmount,
                safeSpent,
                remainingAmount,
                overspentAmount,
                exceeded
        );
    }


}
