package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Request payload for recording a customer purchase transaction.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Schema(description = "Request body for recording a new transaction")
public class CreateTransactionRequest {

    @NotNull(message = "Customer ID is required")
    @Schema(description = "ID of the customer who made the purchase", example = "1")
    private Long customerId;

    @NotNull(message = "Transaction amount is required")
    @Positive(message = "Transaction amount must be greater than zero")
    @DecimalMin(value = "0.01", message = "Transaction amount must be at least 0.01")
    @Schema(description = "Purchase dollar amount", example = "120.00")
    private BigDecimal amount;

    @PastOrPresent(message = "Transaction date cannot be in the future")
    @Schema(description = "Timestamp of the transaction (defaults to current time if null)", example = "2026-08-15T14:30:00")
    private LocalDateTime transactionDate;

    @Size(max = 255, message = "Description cannot exceed 255 characters")
    @Schema(description = "Optional transaction description or notes", example = "Electronics store purchase")
    private String description;

    public CreateTransactionRequest() {
    }

    public CreateTransactionRequest(Long customerId, BigDecimal amount, LocalDateTime transactionDate, String description) {
        this.customerId = customerId;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
