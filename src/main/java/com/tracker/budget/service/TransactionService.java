package com.tracker.budget.service;

import com.tracker.budget.dto.BudgetStatus;
import com.tracker.budget.dto.TransactionCreateDto;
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

import com.tracker.budget.dto.TransactionResultDto;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class TransactionService {

    private TransactionRepository transactionRepository;
    private UserRepository userRepository;
    private CategoryRepository categoryRepository;
    private BudgetRepository budgetRepository;
    private BudgetCalculator budgetCalculator;


    @Transactional
    public TransactionResultDto createTransaction(TransactionCreateDto dto) {
        if (dto.amount() == null || dto.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Сума витрати повинна бути більшою за нуль");
        }
        User user = userRepository.findById(dto.userId()).orElseThrow(() ->
                new ResourceNotFoundException("Користувача з ID " + dto.userId() + " не знайдено"));
        Category category = categoryRepository.findById(dto.categoryId()).orElseThrow(() ->
                new ResourceNotFoundException("Категорію з ID " + dto.categoryId() + " не знайдено"));
        Transaction transaction = new Transaction(user, category, dto.amount(), dto.date(), dto.note());
        Transaction savedTransaction = transactionRepository.save(transaction);

        Optional<BudgetStatus> budgetStatus =
                budgetRepository.findActiveBudget(dto.userId(), dto.categoryId(), dto.date())
                        .map(budget -> {
                            BigDecimal spentAmount =
                                    transactionRepository.calculateTotalSpent(
                                            dto.userId(), dto.categoryId(), budget.getPeriodStart(), budget.getPeriodEnd());
                            return budgetCalculator.calculate(budget.getLimitAmount(), spentAmount);
                        });
        return new TransactionResultDto(savedTransaction, budgetStatus);
    }
}











