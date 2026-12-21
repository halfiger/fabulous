package com.tracker.budget.service;


import com.tracker.budget.dto.TransactionCreateDto;
import com.tracker.budget.dto.TransactionResultDto;
import com.tracker.budget.entity.Category;
import com.tracker.budget.entity.Transaction;
import com.tracker.budget.entity.User;
import com.tracker.budget.exception.InvalidAmountException;
import com.tracker.budget.exception.ResourceNotFoundException;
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

import static org.junit.jupiter.api.Assertions.*;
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
    @DisplayName("1 Успішне створення витрати - збергіає запис і повертає DTO")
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

    @Test
    @DisplayName ("2 Помилка - відємна або нульова сума викликає InvalidAmountException")
    void createTransaction_ZeroOrNegativeAmount_ShouldThrowException() {
        //Arrange
        TransactionCreateDto dto = new TransactionCreateDto(1L, 10L, new BigDecimal("-50.00"), LocalDate.now(), "Невалідно");
    // Act & Assert
        assertThrows(InvalidAmountException.class, ()-> transactionService.createTransaction(dto));
        verifyNoInteractions(transactionRepository); // ереконуємося що в БД нічого не писалося
    }

    @Test
    @DisplayName("3 Помилка неіснуючий користувач викликає ResourceNotFoundException")
    void createTransaction_UserNotFound_ShouldThrowException() {
        //Arrange
        TransactionCreateDto dto = new TransactionCreateDto(99L, 10L, new BigDecimal("100.0"), LocalDate.now(), "Тест");
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        //Act & Assert
        assertThrows (ResourceNotFoundException.class, () -> transactionService.createTransaction(dto));
        verify(transactionRepository, never()).save(any());
    }
}
