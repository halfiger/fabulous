package com.tracker.budget.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tracker.budget.dto.BudgetStatus;
import com.tracker.budget.dto.TransactionCreateDto;
import com.tracker.budget.dto.TransactionResultDto;
import com.tracker.budget.entity.Category;
import com.tracker.budget.entity.Transaction;
import com.tracker.budget.entity.User;
import com.tracker.budget.exception.GlobalExceptionHandler;
import com.tracker.budget.exception.InvalidAmountException;
import com.tracker.budget.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class TransactionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        // Автоматично підхопить і LocalDate, і Optional!
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter(objectMapper);

        // Налаштовуємо MockMvc у standalone режимі з нашим GlobalExceptionHandler
        mockMvc = MockMvcBuilders.standaloneSetup(transactionController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(converter)
                .build();
    }

    @Test
    void createTransaction_ValidJson_ShouldReturn201Created() throws Exception {
        //Arrange
        TransactionCreateDto requestDto = new TransactionCreateDto(
                1L, 1L, new BigDecimal("150.00"), LocalDate.now(), "Продукти"
        );

        User user = new User("halfiger@test.com", "Tommy Halfiger");
        Category category = new Category(user, "Продукти", "Іжа");
        Transaction savedTransaction = new Transaction(user, category, new BigDecimal("150.00"), LocalDate.now(), "Продукти");
        BudgetStatus budgetStatus = new BudgetStatus(new BigDecimal("5000.00"), new BigDecimal("150.00"), new BigDecimal("4850.00"), BigDecimal.ZERO, false);


        //+ Optional.of(budgetStatus));
        TransactionResultDto responseDto = new TransactionResultDto(savedTransaction, Optional.of(budgetStatus));

        when(transactionService.createTransaction(any(TransactionCreateDto.class))).thenReturn(responseDto);

        // Act && Assert
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)

                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.budgetStatus.remainingAmount").value(4850));
    }

    @Test
    void createTransaction_NegativeAmount_ShouldReturn400BadRequest() throws Exception {
        // Arrange
        TransactionCreateDto requestDto = new TransactionCreateDto(
                1L, 1L, new BigDecimal("-50.00"), LocalDate.now(), "Неліквідні витрата"
        );


        when(transactionService.createTransaction(any(TransactionCreateDto.class)))
                .thenThrow(new InvalidAmountException("Сума витрати повинна бути більшою за нуль"));

        // Act & Assert
        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)

                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Сума витрати повинна бути більшою за нуль"));
    }
}