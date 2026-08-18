package com.retailer.rewards.service.impl;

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
import com.retailer.rewards.service.RewardCalculationService;
import com.retailer.rewards.service.TransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of {@link TransactionService}.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;
    private final RewardCalculationService rewardCalculationService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  CustomerRepository customerRepository,
                                  RewardCalculationService rewardCalculationService) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.rewardCalculationService = rewardCalculationService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TransactionDto recordTransaction(CreateTransactionRequest request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Transaction amount must be strictly greater than zero");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        LocalDateTime txDate = request.getTransactionDate() != null ? request.getTransactionDate() : LocalDateTime.now();

        if (txDate.isAfter(LocalDateTime.now().plusMinutes(5))) {
            throw new InvalidTransactionException("Transaction date cannot be in the future");
        }

        Transaction transaction = new Transaction(
                customer,
                request.getAmount(),
                txDate,
                request.getDescription()
        );

        Transaction saved = transactionRepository.save(transaction);
        return mapToDto(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getTransactionsByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with ID: " + customerId);
        }
        return transactionRepository.findByCustomerIdOrderByTransactionDateDesc(customerId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<TransactionDto> getAllTransactions() {
        return transactionRepository.findAllWithCustomer().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public CustomerRewardResponse getCustomerRewards(Long customerId, LocalDate startDate, LocalDate endDate) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        validateDateRange(startDate, endDate);

        List<Transaction> transactions;
        if (startDate != null && endDate != null) {
            LocalDateTime startDateTime = startDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
            transactions = transactionRepository.findByCustomerIdAndTransactionDateBetweenOrderByTransactionDateDesc(
                    customerId, startDateTime, endDateTime);
        } else {
            transactions = transactionRepository.findByCustomerIdOrderByTransactionDateDesc(customerId);
        }

        return rewardCalculationService.aggregateCustomerRewards(customer, transactions);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<CustomerRewardResponse> getAllCustomerRewards(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);

        List<Customer> allCustomers = customerRepository.findAll();
        if (allCustomers.isEmpty()) {
            return Collections.emptyList();
        }

        List<Transaction> allTransactions;
        if (startDate != null && endDate != null) {
            LocalDateTime startDateTime = startDate.atStartOfDay();
            LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
            allTransactions = transactionRepository.findByDateRangeWithCustomer(startDateTime, endDateTime);
        } else {
            allTransactions = transactionRepository.findAllWithCustomer();
        }

        Map<Long, List<Transaction>> transactionsByCustomer = allTransactions.stream()
                .collect(Collectors.groupingBy(t -> t.getCustomer().getId()));

        List<CustomerRewardResponse> responses = new ArrayList<>();
        for (Customer customer : allCustomers) {
            List<Transaction> customerTxs = transactionsByCustomer.getOrDefault(customer.getId(), Collections.emptyList());
            responses.add(rewardCalculationService.aggregateCustomerRewards(customer, customerTxs));
        }

        return responses;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidDateRangeException(
                    String.format("Start date '%s' cannot be after end date '%s'", startDate, endDate));
        }
    }

    private TransactionDto mapToDto(Transaction transaction) {
        long points = rewardCalculationService.calculatePoints(transaction.getAmount());
        return new TransactionDto(
                transaction.getId(),
                transaction.getCustomer().getId(),
                transaction.getCustomer().getName(),
                transaction.getAmount(),
                transaction.getTransactionDate(),
                transaction.getDescription(),
                points
        );
    }
}
