package com.tracker.budget.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Централізований обробник винятків (Global Exception Handler) для всього REST-шару додатка.
 * <p>
 * Перехоплює помилки бізнес-логіки та валідації, що виникли у контролерах або сервісах,
 * та перетворює їх у зрозумілі HTTP-відповіді з відповідними кодами помилок (400, 404)
 * замість стандартного виводу трасування стека (500 Internal Server Error).
 * </p>
 *
 * @author Tommy Halfiger
 * @version 1.0
 * @see RestControllerAdvice
 * @see InvalidAmountException
 * @see ResourceNotFoundException
 */

@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Перехоплює помилки невалідної суми транзакції (наприклад, від'ємне чи нульове значення).
     *
     * @param ex виняток {@link InvalidAmountException}, що містить деталі помилки валідації
     * @return {@link ResponseEntity} з JSON-структурою {@code {"error": "повідомлення"}} та статусом {@code 400 Bad Request}
     */
    @ExceptionHandler(InvalidAmountException.class)
    public ResponseEntity<Map<String, String>> handleInvalidAmount(InvalidAmountException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }

    /**
     * Перехоплює помилки відсутності запису в базі даних (наприклад, неіснуючий користувач чи категорія).
     *
     * @param ex виняток {@link ResourceNotFoundException}, що містить опис відсутнього ресурсу
     * @return {@link ResponseEntity} з JSON-структурою {@code {"error": "повідомлення"}} та статусом {@code 404 Not Found}
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }
}