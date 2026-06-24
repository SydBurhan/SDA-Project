package com.trimanagepro.service;

import com.trimanagepro.domain.Task;

import java.time.LocalDate;

/**
 * Concrete implementation of ValidationService.
 * Contains the actual rules for validating a Task.
 *
 * This is part of the Business Logic layer.
 */
public class ValidationServiceImpl implements ValidationService {

    @Override
    public ValidationResult validateTask(Task task) {

        // Rule 1: Title must not be empty
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            return ValidationResult.error("Title cannot be empty.");
        }

        // Rule 2: Category should not be empty (optional: we could auto-set "Uncategorized")
        if (task.getCategory() == null || task.getCategory().trim().isEmpty()) {
            return ValidationResult.error("Category cannot be empty.");
        }

        // Rule 3: Deadline must not be in the past (if provided)
        if (task.getDeadline() != null &&
                task.getDeadline().isBefore(LocalDate.now())) {
            return ValidationResult.error("Deadline cannot be in the past.");
        }

        // You can add more rules later:
        // - Priority must not be null
        // - Description length limit, etc.

        // If all checks pass, return "ok"
        return ValidationResult.ok();
    }
}
