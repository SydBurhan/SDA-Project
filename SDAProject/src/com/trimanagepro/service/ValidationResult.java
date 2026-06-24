package com.trimanagepro.service;

/**
 * Represents the result of validating something.
 * It can be either "valid" or "invalid" with a message.
 *
 * This is helpful to avoid returning just true/false.
 */
public class ValidationResult {

    private final boolean valid;
    private final String message;

    private ValidationResult(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }

    /**
     * Factory method for a successful validation.
     */
    public static ValidationResult ok() {
        return new ValidationResult(true, null);
    }

    /**
     * Factory method for a failed validation with an error message.
     */
    public static ValidationResult error(String message) {
        return new ValidationResult(false, message);
    }

    public boolean isValid() {
        return valid;
    }

    /**
     * If not valid, this contains the reason.
     * It can be null if everything is valid.
     */
    public String getMessage() {
        return message;
    }
}
