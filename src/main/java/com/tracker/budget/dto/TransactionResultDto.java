package com.tracker.budget.dto;

import com.tracker.budget.entity.Transaction;

import java.util.Optional;

public record TransactionResultDto(
        Transaction transaction,
        Optional<BudgetStatus> budgetStatus
) {
}
