package com.tracker.budget.service;

import com.tracker.budget.dto.BudgetStatus;
import com.tracker.budget.entity.Category;
import com.tracker.budget.entity.Transaction;
import com.tracker.budget.entity.User;
import com.tracker.budget.exception.InvalidAmountException;
import com.tracker.budget.exception.ResourceNotFoundException;
import com.tracker.budget.repository.BudgetRepository;
import com.tracker.budget.repository.CategoryRepository;
import com.tracker.budget.repository.TransactionRepository;
import com.tracker.budget.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class TransactionService {

    private TransactionRepository transactionRepository;
    private UserRepository userRepository;
    private CategoryRepository categoryRepository;
    private BudgetRepository budgetRepository;
    private BudgetCalculator budgetCalculator;

    @Transactional
    public TransactionCreateResult createTransaction(Long userId, Long categoryId,
                                                     BigDecimal amount, LocalDate transactionDate, String note) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Сума витрати повинна бути більшою за нуль");
        }
        User user = userRepository.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException("Користувача з ID " + userId + " не знайдено"));
        Category category = categoryRepository.findById(categoryId).orElseThrow(() ->
                new ResourceNotFoundException("Категорію з ID " + categoryId + " не знайдено"));
        Transaction transaction = new Transaction(user, category, amount, transactionDate, note);
        Transaction savedTransaction = transactionRepository.save(transaction);

        Optional<BudgetStatus> budgetStatus =
                budgetRepository.findActiveBudget(userId, categoryId, transactionDate)
                        .map(budget -> {
                            BigDecimal spentAmount =
                                    transactionRepository.calculateTotalSpent(
                                            userId, categoryId, budget.getPeriodStart(), budget.getPeriodEnd());
                            return budgetCalculator.calculate(budget.getLimitAmount(), spentAmount);
                        });
        return new TransactionCreateResult(savedTransaction, budgetStatus.orElse(null));
    }

    public record TransactionCreateResult(
            Transaction transaction,
            BudgetStatus budgetStatus
    ) {
    }
}











