package com.retailer.rewards.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object representing transaction details with computed reward points.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public class TransactionDto {

    private Long id;
    private Long customerId;
    private String customerName;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private String description;
    private Long rewardPoints;

    public TransactionDto() {
    }

    public TransactionDto(Long id, Long customerId, String customerName, BigDecimal amount,
                          LocalDateTime transactionDate, String description, Long rewardPoints) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
        this.rewardPoints = rewardPoints;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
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

    public Long getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(Long rewardPoints) {
        this.rewardPoints = rewardPoints;
    }
}
