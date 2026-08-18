package com.retailer.rewards.service;

import com.retailer.rewards.dto.CreateTransactionRequest;
import com.retailer.rewards.dto.CustomerRewardResponse;
import com.retailer.rewards.dto.TransactionDto;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for handling purchase transactions and computing customer reward points.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public interface TransactionService {

    /**
     * Records a new purchase transaction for a customer and returns the details with calculated reward points.
     *
     * @param request the transaction creation payload
     * @return {@link TransactionDto} including computed reward points
     */
    TransactionDto recordTransaction(CreateTransactionRequest request);

    /**
     * Retrieves all recorded transactions for a specific customer.
     *
     * @param customerId the customer identifier
     * @return list of {@link TransactionDto}
     */
    List<TransactionDto> getTransactionsByCustomerId(Long customerId);

    /**
     * Retrieves all recorded transactions across the entire retailer platform.
     *
     * @return list of {@link TransactionDto}
     */
    List<TransactionDto> getAllTransactions();

    /**
     * Computes the reward summary (per-month breakdown and total points) for a specific customer,
     * optionally filtered by a date range.
     *
     * @param customerId the customer identifier
     * @param startDate  optional start date filter
     * @param endDate    optional end date filter
     * @return {@link CustomerRewardResponse} detailing monthly points and overall total
     */
    CustomerRewardResponse getCustomerRewards(Long customerId, LocalDate startDate, LocalDate endDate);

    /**
     * Computes reward summaries (per-month breakdown and total points) for all customers,
     * optionally filtered by a date range.
     *
     * @param startDate optional start date filter
     * @param endDate   optional end date filter
     * @return list of {@link CustomerRewardResponse} for all customers
     */
    List<CustomerRewardResponse> getAllCustomerRewards(LocalDate startDate, LocalDate endDate);
}
