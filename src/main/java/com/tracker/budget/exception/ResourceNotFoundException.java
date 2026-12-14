package com.tracker.budget.exception;

public class ResourceNotFoundException extends RuntimeException  {
    public ResourceNotFoundException (String message) {
        super(message);
    }
}
