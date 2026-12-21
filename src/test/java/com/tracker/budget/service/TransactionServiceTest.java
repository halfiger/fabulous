package com.tracker.budget.service;


import com.tracker.budget.dto.TransactionCreateDto;
import com.tracker.budget.dto.TransactionResultDto;
import com.tracker.budget.entity.Category;
import com.tracker.budget.entity.Transaction;
import com.tracker.budget.entity.User;
import com.tracker.budget.repository.BudgetRepository;
import com.tracker.budget.repository.CategoryRepository;
import com.tracker.budget.repository.TransactionRepository;
import com.tracker.budget.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестування сервісного шару витрат (TransactionService)")
class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private BudgetRepository budgetRepository;
    @Mock
    private BudgetCalculator budgetCalculator;
    @Mock

    @InjectMocks
    private TransactionService transactionService;

    @Test
    @DisplayName("1 ")
    void createTransaction_Success_ShouldSaveAndReturnResult() {
        // Arrange (Given)
        Long userId = 1L;
        Long categoryId = 10L;
        BigDecimal amount = new BigDecimal("150.00");
        LocalDate date = LocalDate.now();
        TransactionCreateDto dto = new TransactionCreateDto(userId, categoryId, amount, date, "Продукти");

        User mockUser = new User("user@test.com", "Test User");
        Category mockCategory = new Category(mockUser, "Продукти", null);
        Transaction mockTransaction = new Transaction(mockUser, mockCategory, amount, date, "Продукти");

        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(mockCategory));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(mockTransaction);
        when(budgetRepository.findActiveBudget(userId, categoryId, date)).thenReturn(Optional.empty());

        // Act (When)
        TransactionResultDto result = transactionService.createTransaction(dto);
        // Assert (Then)
        assertNotNull (result);
        assertEquals (amount, result.transaction().getAmount());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }





}
