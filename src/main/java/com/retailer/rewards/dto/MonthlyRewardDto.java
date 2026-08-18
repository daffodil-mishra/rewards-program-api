package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Data Transfer Object containing calculated reward points and purchase summary for a specific calendar month.
 * <p>
 * Months are dynamically represented by year and month values without any hardcoded values.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Schema(description = "Monthly reward points summary")
public class MonthlyRewardDto {

    @Schema(description = "Calendar year", example = "2026")
    private int year;

    @Schema(description = "Month value (1-12)", example = "5")
    private int monthValue;

    @Schema(description = "Full month name", example = "MAY")
    private String monthName;

    @Schema(description = "ISO year-month string", example = "2026-05")
    private String yearMonth;

    @Schema(description = "Number of transactions recorded in this month", example = "2")
    private long transactionCount;

    @Schema(description = "Total purchase amount spent in this month", example = "195.00")
    private BigDecimal totalSpent;

    @Schema(description = "Total reward points earned in this month", example = "115")
    private Long points;

    public MonthlyRewardDto() {
    }

    public MonthlyRewardDto(int year, int monthValue, String monthName, String yearMonth,
                            long transactionCount, BigDecimal totalSpent, Long points) {
        this.year = year;
        this.monthValue = monthValue;
        this.monthName = monthName;
        this.yearMonth = yearMonth;
        this.transactionCount = transactionCount;
        this.totalSpent = totalSpent;
        this.points = points;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonthValue() {
        return monthValue;
    }

    public void setMonthValue(int monthValue) {
        this.monthValue = monthValue;
    }

    public String getMonthName() {
        return monthName;
    }

    public void setMonthName(String monthName) {
        this.monthName = monthName;
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(String yearMonth) {
        this.yearMonth = yearMonth;
    }

    public long getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(long transactionCount) {
        this.transactionCount = transactionCount;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(BigDecimal totalSpent) {
        this.totalSpent = totalSpent;
    }

    public Long getPoints() {
        return points;
    }

    public void setPoints(Long points) {
        this.points = points;
    }
}
