package com.tracker.budget.exception;

public class InvalidAmountException extends RuntimeException {
    public InvalidAmountException (String message) {
        super (message);
    }
}
