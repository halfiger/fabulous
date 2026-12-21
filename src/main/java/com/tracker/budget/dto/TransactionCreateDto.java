package com.tracker.budget.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionCreateDto(
        Long userId,
        Long categoryId,
        BigDecimal amount,
        LocalDate date,
        String note
) {
}