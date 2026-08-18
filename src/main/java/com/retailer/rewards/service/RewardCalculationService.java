package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardResponse;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface for calculating rewards points and aggregating monthly summaries.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public interface RewardCalculationService {

    /**
     * Calculates the reward points earned for a single purchase amount according to program rules:
     * <ul>
     *     <li>2 points for every whole dollar spent over $100</li>
     *     <li>1 point for every whole dollar spent between $50 and $100</li>
     *     <li>0 points for spending $50 or less</li>
     * </ul>
     *
     * @param amount the transaction purchase amount in dollars
     * @return total reward points earned for the transaction
     */
    long calculatePoints(BigDecimal amount);

    /**
     * Aggregates reward points and spending metrics for a customer across their transactions,
     * dynamically grouping by year and month without hardcoded calendar periods.
     *
     * @param customer     the customer for whom rewards are computed
     * @param transactions list of transactions within the evaluation window
     * @return a {@link CustomerRewardResponse} detailing monthly breakdown and total points
     */
    CustomerRewardResponse aggregateCustomerRewards(Customer customer, List<Transaction> transactions);
}
