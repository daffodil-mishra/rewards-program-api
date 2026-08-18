package com.retailer.rewards.service;

import com.retailer.rewards.dto.CreateTransactionRequest;
import com.retailer.rewards.dto.CustomerRewardResponse;
import com.retailer.rewards.dto.TransactionDto;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.InvalidDateRangeException;
import com.retailer.rewards.exception.InvalidTransactionException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.repository.TransactionRepository;
import com.retailer.rewards.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test suite for {@link TransactionServiceImpl}.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RewardCalculationService rewardCalculationService;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionServiceImpl(transactionRepository, customerRepository, rewardCalculationService);
    }

    @Test
    @DisplayName("Record transaction successfully with points calculation")
    void testRecordTransaction_Success() {
        Customer customer = new Customer(1L, "Alice Johnson", "alice@example.com", "123-456", LocalDateTime.now());
        CreateTransactionRequest request = new CreateTransactionRequest(
                1L, new BigDecimal("120.00"), LocalDateTime.of(2026, 5, 5, 10, 0), "Electronics purchase");

        Transaction savedTx = new Transaction(100L, customer, new BigDecimal("120.00"), request.getTransactionDate(), "Electronics purchase");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);
        when(rewardCalculationService.calculatePoints(new BigDecimal("120.00"))).thenReturn(90L);

        TransactionDto result = transactionService.recordTransaction(request);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(1L, result.getCustomerId());
        assertEquals("Alice Johnson", result.getCustomerName());
        assertEquals(new BigDecimal("120.00"), result.getAmount());
        assertEquals(90L, result.getRewardPoints());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Record transaction throws ResourceNotFoundException when customer ID is invalid")
    void testRecordTransaction_CustomerNotFound() {
        CreateTransactionRequest request = new CreateTransactionRequest(
                999L, new BigDecimal("120.00"), LocalDateTime.now(), "Electronics");

        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                transactionService.recordTransaction(request));

        assertEquals("Customer not found with ID: 999", ex.getMessage());
    }

    @Test
    @DisplayName("Record transaction throws InvalidTransactionException on negative or zero amount")
    void testRecordTransaction_NegativeAmount() {
        CreateTransactionRequest request = new CreateTransactionRequest(
                1L, new BigDecimal("-50.00"), LocalDateTime.now(), "Refund");

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () ->
                transactionService.recordTransaction(request));

        assertEquals("Transaction amount must be strictly greater than zero", ex.getMessage());
    }

    @Test
    @DisplayName("Record transaction throws InvalidTransactionException for future timestamp")
    void testRecordTransaction_FutureDate() {
        Customer customer = new Customer(1L, "Alice Johnson", "alice@example.com", "123-456", LocalDateTime.now());
        CreateTransactionRequest request = new CreateTransactionRequest(
                1L, new BigDecimal("50.00"), LocalDateTime.now().plusDays(10), "Future purchase");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () ->
                transactionService.recordTransaction(request));

        assertEquals("Transaction date cannot be in the future", ex.getMessage());
    }

    @Test
    @DisplayName("Get customer rewards with invalid date range throws InvalidDateRangeException")
    void testGetCustomerRewards_InvalidDateRange() {
        Customer customer = new Customer(1L, "Alice Johnson", "alice@example.com", "123-456", LocalDateTime.now());
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        LocalDate startDate = LocalDate.of(2026, 8, 1);
        LocalDate endDate = LocalDate.of(2026, 5, 1);

        InvalidDateRangeException ex = assertThrows(InvalidDateRangeException.class, () ->
                transactionService.getCustomerRewards(1L, startDate, endDate));

        assertEquals("Start date '2026-08-01' cannot be after end date '2026-05-01'", ex.getMessage());
    }

    @Test
    @DisplayName("Get customer rewards aggregates correctly")
    void testGetCustomerRewards_Success() {
        Customer customer = new Customer(1L, "Alice Johnson", "alice@example.com", "123-456", LocalDateTime.now());
        List<Transaction> transactions = Collections.singletonList(
                new Transaction(1L, customer, new BigDecimal("120.00"), LocalDateTime.of(2026, 5, 5, 10, 0), "Tx"));

        CustomerRewardResponse mockResponse = new CustomerRewardResponse(
                1L, "Alice Johnson", "alice@example.com", 90L, new BigDecimal("120.00"), 1L, Collections.emptyList());

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(transactionRepository.findByCustomerIdOrderByTransactionDateDesc(1L)).thenReturn(transactions);
        when(rewardCalculationService.aggregateCustomerRewards(customer, transactions)).thenReturn(mockResponse);

        CustomerRewardResponse result = transactionService.getCustomerRewards(1L, null, null);

        assertNotNull(result);
        assertEquals(90L, result.getTotalRewardPoints());
        assertEquals("Alice Johnson", result.getCustomerName());
    }
}
