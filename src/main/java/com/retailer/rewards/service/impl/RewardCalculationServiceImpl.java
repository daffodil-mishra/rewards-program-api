package com.retailer.rewards.service.impl;

import com.retailer.rewards.dto.CustomerRewardResponse;
import com.retailer.rewards.dto.MonthlyRewardDto;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.service.RewardCalculationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Implementation of {@link RewardCalculationService}.
 * <p>
 * Evaluates points earned on purchase transactions according to standard retail rewards rules
 * and dynamically aggregates points per month using {@link YearMonth} structures.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Service
public class RewardCalculationServiceImpl implements RewardCalculationService {

    private static final long LOWER_THRESHOLD = 50L;
    private static final long UPPER_THRESHOLD = 100L;
    private static final long POINTS_PER_DOLLAR_TIER_ONE = 1L;
    private static final long POINTS_PER_DOLLAR_TIER_TWO = 2L;

    /**
     * {@inheritDoc}
     */
    @Override
    public long calculatePoints(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return 0L;
        }

        long wholeDollars = amount.longValue();

        if (wholeDollars <= LOWER_THRESHOLD) {
            return 0L;
        }

        long points = 0L;

        // Tier 2: 2 points for every dollar spent over $100
        if (wholeDollars > UPPER_THRESHOLD) {
            long dollarsOver100 = wholeDollars - UPPER_THRESHOLD;
            points += dollarsOver100 * POINTS_PER_DOLLAR_TIER_TWO;

            // Plus 1 point for every dollar between $50 and $100 (50 points maximum)
            long dollarsBetween50And100 = UPPER_THRESHOLD - LOWER_THRESHOLD;
            points += dollarsBetween50And100 * POINTS_PER_DOLLAR_TIER_ONE;
        } else {
            // Tier 1: 1 point for every dollar spent between $50 and $100
            long dollarsBetween50And100 = wholeDollars - LOWER_THRESHOLD;
            points += dollarsBetween50And100 * POINTS_PER_DOLLAR_TIER_ONE;
        }

        return points;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CustomerRewardResponse aggregateCustomerRewards(Customer customer, List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return new CustomerRewardResponse(
                    customer.getId(),
                    customer.getName(),
                    customer.getEmail(),
                    0L,
                    BigDecimal.ZERO,
                    0L,
                    Collections.emptyList()
            );
        }

        // Dynamically group transactions by YearMonth (sorted in chronological order)
        Map<YearMonth, List<Transaction>> groupedByMonth = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getTransactionDate()),
                        TreeMap::new,
                        Collectors.toList()
                ));

        List<MonthlyRewardDto> monthlyRewards = new ArrayList<>();
        long totalPoints = 0L;
        BigDecimal totalSpent = BigDecimal.ZERO;

        for (Map.Entry<YearMonth, List<Transaction>> entry : groupedByMonth.entrySet()) {
            YearMonth yearMonth = entry.getKey();
            List<Transaction> monthTransactions = entry.getValue();

            long monthPoints = 0L;
            BigDecimal monthSpent = BigDecimal.ZERO;

            for (Transaction tx : monthTransactions) {
                monthPoints += calculatePoints(tx.getAmount());
                if (tx.getAmount() != null) {
                    monthSpent = monthSpent.add(tx.getAmount());
                }
            }

            MonthlyRewardDto monthlyDto = new MonthlyRewardDto(
                    yearMonth.getYear(),
                    yearMonth.getMonthValue(),
                    yearMonth.getMonth().name(),
                    yearMonth.toString(),
                    monthTransactions.size(),
                    monthSpent,
                    monthPoints
            );

            monthlyRewards.add(monthlyDto);
            totalPoints += monthPoints;
            totalSpent = totalSpent.add(monthSpent);
        }

        return new CustomerRewardResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                totalPoints,
                totalSpent,
                transactions.size(),
                monthlyRewards
        );
    }
}
