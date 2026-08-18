package com.retailer.rewards.exception;

/**
 * Exception thrown when a requested resource (e.g., Customer, Transaction) is not found.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     *
     * @param message the detail message explaining why the resource was not found
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new ResourceNotFoundException with a message and cause.
     *
     * @param message the detail message
     * @param cause   the underlying cause
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
