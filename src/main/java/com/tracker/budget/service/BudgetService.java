package com.tracker.budget.service;

import com.tracker.budget.dto.BudgetStatus;
import com.tracker.budget.entity.Budget;
import com.tracker.budget.entity.Category;
import com.tracker.budget.entity.User;
import com.tracker.budget.exception.InvalidAmountException;
import com.tracker.budget.exception.ResourceNotFoundException;
import com.tracker.budget.repository.BudgetRepository;
import com.tracker.budget.repository.CategoryRepository;
import com.tracker.budget.repository.TransactionRepository;
import com.tracker.budget.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class BudgetService {

    private BudgetRepository budgetRepository;
    private UserRepository userRepository;
    private CategoryRepository categoryRepository;
    private TransactionRepository transactionRepository;
    private final BudgetCalculator budgetCalculator;

    public BudgetService (
            BudgetRepository budgetRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository,
            BudgetCalculator budgetCalculator
    ) {
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.budgetCalculator = budgetCalculator;
    }

    @Transactional
    public Budget createBudget (Long userId, Long categoryId,
                                BigDecimal limitAmount,
                                LocalDate periodStart,
                                LocalDate periodEnd) {
        if (limitAmount == null || limitAmount.compareTo(BigDecimal.ZERO) <=0) {
            throw new InvalidAmountException("Дата кінця періоду не може бути раніше за дату початку");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Користувача не знайдено"));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(()->new ResourceNotFoundException("Категорію не знайдено"));

        Budget budget = new Budget(user, category, limitAmount, periodStart, periodEnd);
            return budgetRepository.save(budget);
    }

    @Transactional (readOnly=true)
    public BudgetStatus getBudgetSummary (Long budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(()-> new ResourceNotFoundException("юджет не знайдено"));
    BigDecimal spentAmount = transactionRepository.calculateTotalSpent(
      budget.getUser().getId(),
      budget.getCategory().getId(),
      budget.getPeriodStart(),
      budget.getPeriodEnd()
    );

    return budgetCalculator.calculate(budget.getLimitAmount(), spentAmount);
    }

    @Transactional (readOnly = true)
    public List<Budget> getUserBudgets (Long userId) {
        return budgetRepository.findByUserId(userId);
    }
}