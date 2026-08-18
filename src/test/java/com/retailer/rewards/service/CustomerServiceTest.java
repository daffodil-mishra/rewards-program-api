package com.retailer.rewards.service;

import com.retailer.rewards.dto.CreateCustomerRequest;
import com.retailer.rewards.dto.CustomerDto;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.exception.InvalidTransactionException;
import com.retailer.rewards.exception.ResourceNotFoundException;
import com.retailer.rewards.repository.CustomerRepository;
import com.retailer.rewards.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test suite for {@link CustomerServiceImpl}.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerServiceImpl(customerRepository);
    }

    @Test
    @DisplayName("Retrieve all customers successfully")
    void testGetAllCustomers() {
        Customer c1 = new Customer(1L, "Alice Johnson", "alice@example.com", "123-456", LocalDateTime.now());
        Customer c2 = new Customer(2L, "Bob Smith", "bob@example.com", "234-567", LocalDateTime.now());

        when(customerRepository.findAll()).thenReturn(Arrays.asList(c1, c2));

        List<CustomerDto> result = customerService.getAllCustomers();

        assertEquals(2, result.size());
        assertEquals("Alice Johnson", result.get(0).getName());
        assertEquals("Bob Smith", result.get(1).getName());
    }

    @Test
    @DisplayName("Get customer by ID successfully")
    void testGetCustomerById_Success() {
        Customer c1 = new Customer(1L, "Alice Johnson", "alice@example.com", "123-456", LocalDateTime.now());

        when(customerRepository.findById(1L)).thenReturn(Optional.of(c1));

        CustomerDto result = customerService.getCustomerById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("alice@example.com", result.getEmail());
    }

    @Test
    @DisplayName("Get customer by ID throws ResourceNotFoundException when not found")
    void testGetCustomerById_NotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                customerService.getCustomerById(999L));

        assertEquals("Customer not found with ID: 999", ex.getMessage());
    }

    @Test
    @DisplayName("Create customer successfully")
    void testCreateCustomer_Success() {
        CreateCustomerRequest request = new CreateCustomerRequest("Charlie Brown", "charlie@example.com", "345-678");
        Customer savedCustomer = new Customer(3L, "Charlie Brown", "charlie@example.com", "345-678", LocalDateTime.now());

        when(customerRepository.existsByEmail("charlie@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        CustomerDto result = customerService.createCustomer(request);

        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("Charlie Brown", result.getName());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    @DisplayName("Create customer throws InvalidTransactionException on duplicate email")
    void testCreateCustomer_DuplicateEmail() {
        CreateCustomerRequest request = new CreateCustomerRequest("Charlie Brown", "charlie@example.com", "345-678");

        when(customerRepository.existsByEmail("charlie@example.com")).thenReturn(true);

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () ->
                customerService.createCustomer(request));

        assertEquals("A customer with email 'charlie@example.com' already exists", ex.getMessage());
    }
}
