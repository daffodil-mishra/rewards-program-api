package com.retailer.rewards.exception;

/**
 * Exception thrown when a transaction payload contains invalid or business-rule violating data.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public class InvalidTransactionException extends RuntimeException {

    /**
     * Constructs a new InvalidTransactionException with the specified detail message.
     *
     * @param message the detail message explaining why the transaction is invalid
     */
    public InvalidTransactionException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidTransactionException with a message and cause.
     *
     * @param message the detail message
     * @param cause   the underlying cause
     */
    public InvalidTransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
