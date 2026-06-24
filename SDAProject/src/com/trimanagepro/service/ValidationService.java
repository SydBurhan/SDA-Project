package com.trimanagepro.service;

import com.trimanagepro.domain.Task;

/**
 * Validates Task objects before they are saved/updated.
 * This is part of the Business Logic layer.
 */
public interface ValidationService {

    /**
     * Validates a Task and returns whether it is valid.
     * If not valid, the ValidationResult will contain the error message.
     */
    ValidationResult validateTask(Task task);
}
