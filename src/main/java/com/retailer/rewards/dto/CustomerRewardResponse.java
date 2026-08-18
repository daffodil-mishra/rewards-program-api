package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object representing the full reward points summary for a customer.
 * <p>
 * Includes total points, total spending, and a month-by-month breakdown of points earned.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Schema(description = "Customer rewards summary with monthly breakdown and total points")
public class CustomerRewardResponse {

    @Schema(description = "Customer ID", example = "1")
    private Long customerId;

    @Schema(description = "Customer full name", example = "Alice Johnson")
    private String customerName;

    @Schema(description = "Customer email address", example = "alice.johnson@example.com")
    private String customerEmail;

    @Schema(description = "Total lifetime or period reward points earned", example = "485")
    private Long totalRewardPoints;

    @Schema(description = "Total purchase dollar amount spent across the period", example = "550.00")
    private BigDecimal totalAmountSpent;

    @Schema(description = "Total number of transactions across the period", example = "6")
    private long totalTransactions;

    @Schema(description = "Month-by-month reward points breakdown")
    private List<MonthlyRewardDto> monthlyRewards = new ArrayList<>();

    public CustomerRewardResponse() {
    }

    public CustomerRewardResponse(Long customerId, String customerName, String customerEmail,
                                  Long totalRewardPoints, BigDecimal totalAmountSpent,
                                  long totalTransactions, List<MonthlyRewardDto> monthlyRewards) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.totalRewardPoints = totalRewardPoints;
        this.totalAmountSpent = totalAmountSpent;
        this.totalTransactions = totalTransactions;
        this.monthlyRewards = monthlyRewards != null ? monthlyRewards : new ArrayList<>();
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

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public Long getTotalRewardPoints() {
        return totalRewardPoints;
    }

    public void setTotalRewardPoints(Long totalRewardPoints) {
        this.totalRewardPoints = totalRewardPoints;
    }

    public BigDecimal getTotalAmountSpent() {
        return totalAmountSpent;
    }

    public void setTotalAmountSpent(BigDecimal totalAmountSpent) {
        this.totalAmountSpent = totalAmountSpent;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public List<MonthlyRewardDto> getMonthlyRewards() {
        return monthlyRewards;
    }

    public void setMonthlyRewards(List<MonthlyRewardDto> monthlyRewards) {
        this.monthlyRewards = monthlyRewards;
    }
}
