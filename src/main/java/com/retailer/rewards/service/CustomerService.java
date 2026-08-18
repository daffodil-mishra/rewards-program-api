package com.retailer.rewards.service;

import com.retailer.rewards.dto.CreateCustomerRequest;
import com.retailer.rewards.dto.CustomerDto;
import com.retailer.rewards.entity.Customer;

import java.util.List;

/**
 * Service interface for managing Customer entities.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public interface CustomerService {

    /**
     * Retrieves all registered customers.
     *
     * @return list of {@link CustomerDto}
     */
    List<CustomerDto> getAllCustomers();

    /**
     * Retrieves a customer by their unique identifier.
     *
     * @param id the customer ID
     * @return {@link CustomerDto} of the customer
     * @throws com.retailer.rewards.exception.ResourceNotFoundException if customer is not found
     */
    CustomerDto getCustomerById(Long id);

    /**
     * Retrieves the internal {@link Customer} entity by ID for transactional operations.
     *
     * @param id the customer ID
     * @return {@link Customer} entity
     * @throws com.retailer.rewards.exception.ResourceNotFoundException if customer is not found
     */
    Customer getCustomerEntityById(Long id);

    /**
     * Registers a new customer in the rewards program.
     *
     * @param request the customer enrollment details
     * @return created {@link CustomerDto}
     */
    CustomerDto createCustomer(CreateCustomerRequest request);
}
