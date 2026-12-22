package com.tracker.budget.controller;

import com.tracker.budget.dto.TransactionCreateDto;
import com.tracker.budget.dto.TransactionResultDto;
import com.tracker.budget.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контролер для управління фінансовими витратами користувачів.
 * <p>
 * Приймає мережеві HTTP-запити за базовою адресою {@code /api/transactions},
 * делегує бізнес-логіку обробки сервісному шару {@link TransactionService}
 * та повертає відповіді у стандарті JSON із відповідними HTTP-статусами.
 * </p>
 *
 * @author Tommy Halfiger
 * @version 1.0
 * @see TransactionService
 * @see TransactionCreateDto
 * @see TransactionResultDto
 */

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController (TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity <TransactionResultDto> createTransaction (@RequestBody TransactionCreateDto dto) {
        TransactionResultDto result = transactionService.createTransaction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }


}
