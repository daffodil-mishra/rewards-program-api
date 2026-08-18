package com.retailer.rewards.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retailer.rewards.dto.CreateTransactionRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test suite for {@link TransactionController}.
 * <p>
 * Tests recording transactions, validating inputs, handling errors, and fetching transaction logs.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/v1/transactions records a valid transaction and calculates 90 points for $120 purchase")
    void testRecordTransaction_Success() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest(
                1L,
                new BigDecimal("120.00"),
                LocalDateTime.of(2026, 8, 10, 15, 0),
                "Summer sale electronics purchase"
        );

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.customerId", is(1)))
                .andExpect(jsonPath("$.customerName", is("Alice Johnson")))
                .andExpect(jsonPath("$.amount", is(120.00)))
                .andExpect(jsonPath("$.rewardPoints", is(90)));
    }

    @Test
    @DisplayName("POST /api/v1/transactions with negative amount returns 400 Bad Request")
    void testRecordTransaction_NegativeAmount() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest(
                1L,
                new BigDecimal("-50.00"),
                LocalDateTime.of(2026, 8, 10, 15, 0),
                "Invalid negative purchase"
        );

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")));
    }

    @Test
    @DisplayName("POST /api/v1/transactions with non-existent customer ID returns 404 Not Found")
    void testRecordTransaction_NonExistentCustomer() throws Exception {
        CreateTransactionRequest request = new CreateTransactionRequest(
                999L,
                new BigDecimal("120.00"),
                LocalDateTime.of(2026, 8, 10, 15, 0),
                "Valid amount with unknown customer"
        );

        mockMvc.perform(post("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Customer not found with ID: 999")));
    }

    @Test
    @DisplayName("GET /api/v1/transactions returns list of all recorded transactions")
    void testGetAllTransactions() throws Exception {
        mockMvc.perform(get("/api/v1/transactions")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(10))));
    }

    @Test
    @DisplayName("GET /api/v1/transactions/customer/1 returns transactions for customer 1")
    void testGetTransactionsByCustomerId() throws Exception {
        mockMvc.perform(get("/api/v1/transactions/customer/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))));
    }

    @Test
    @DisplayName("GET /api/v1/transactions/customer/999 returns 404 Not Found")
    void testGetTransactionsByCustomerId_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/transactions/customer/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
