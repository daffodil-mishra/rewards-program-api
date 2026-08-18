package com.retailer.rewards.repository;

import com.retailer.rewards.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA Repository for managing {@link Transaction} entities.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Retrieves all transactions associated with a given customer ID ordered by transaction date descending.
     *
     * @param customerId the customer identifier
     * @return list of transactions
     */
    List<Transaction> findByCustomerIdOrderByTransactionDateDesc(Long customerId);

    /**
     * Retrieves transactions for a specific customer within a given date range.
     *
     * @param customerId the customer identifier
     * @param startDate  start timestamp (inclusive)
     * @param endDate    end timestamp (inclusive)
     * @return list of matching transactions
     */
    List<Transaction> findByCustomerIdAndTransactionDateBetweenOrderByTransactionDateDesc(
            Long customerId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Retrieves all transactions recorded across all customers within a given date range.
     *
     * @param startDate start timestamp (inclusive)
     * @param endDate   end timestamp (inclusive)
     * @return list of matching transactions
     */
    List<Transaction> findByTransactionDateBetweenOrderByTransactionDateDesc(
            LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Custom query to fetch all transactions with customer details loaded eagerly.
     *
     * @return list of all transactions with customer entity joined
     */
    @Query("SELECT t FROM Transaction t JOIN FETCH t.customer ORDER BY t.transactionDate DESC")
    List<Transaction> findAllWithCustomer();

    /**
     * Custom query to fetch transactions in a date range with customer details loaded eagerly.
     *
     * @param startDate start timestamp (inclusive)
     * @param endDate   end timestamp (inclusive)
     * @return list of transactions in range with customer entity joined
     */
    @Query("SELECT t FROM Transaction t JOIN FETCH t.customer WHERE t.transactionDate >= :startDate AND t.transactionDate <= :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findByDateRangeWithCustomer(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
