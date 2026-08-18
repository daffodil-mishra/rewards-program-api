package com.retailer.rewards.exception;

/**
 * Exception thrown when an invalid date range is supplied (e.g. startDate is after endDate).
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public class InvalidDateRangeException extends RuntimeException {

    /**
     * Constructs a new InvalidDateRangeException with the specified detail message.
     *
     * @param message the detail message explaining why the date range is invalid
     */
    public InvalidDateRangeException(String message) {
        super(message);
    }
}
