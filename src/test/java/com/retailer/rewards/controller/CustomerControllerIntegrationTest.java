package com.retailer.rewards.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retailer.rewards.dto.CreateCustomerRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test suite for {@link CustomerController}.
 * <p>
 * Tests customer enrollment, retrieval, and input validation against the database.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/customers returns list of all customers")
    void testGetAllCustomers() throws Exception {
        mockMvc.perform(get("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
    }

    @Test
    @DisplayName("GET /api/v1/customers/1 returns Alice Johnson")
    void testGetCustomerById_Success() throws Exception {
        mockMvc.perform(get("/api/v1/customers/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Alice Johnson")))
                .andExpect(jsonPath("$.email", is("alice.johnson@example.com")));
    }

    @Test
    @DisplayName("GET /api/v1/customers/999 returns 404 Not Found")
    void testGetCustomerById_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/customers/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Customer not found with ID: 999")));
    }

    @Test
    @DisplayName("POST /api/v1/customers enrolls new customer successfully")
    void testCreateCustomer_Success() throws Exception {
        CreateCustomerRequest request = new CreateCustomerRequest(
                "Grace Hopper",
                "grace.hopper@example.com",
                "987-654-3210"
        );

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Grace Hopper")))
                .andExpect(jsonPath("$.email", is("grace.hopper@example.com")));
    }

    @Test
    @DisplayName("POST /api/v1/customers with invalid email returns 400 Bad Request")
    void testCreateCustomer_InvalidEmail() throws Exception {
        CreateCustomerRequest request = new CreateCustomerRequest(
                "Invalid Email User",
                "not-a-valid-email",
                "123-456-7890"
        );

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")));
    }

    @Test
    @DisplayName("POST /api/v1/customers with duplicate email returns 400 Bad Request")
    void testCreateCustomer_DuplicateEmail() throws Exception {
        CreateCustomerRequest request = new CreateCustomerRequest(
                "Duplicate Alice",
                "alice.johnson@example.com",
                "123-456-7890"
        );

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("A customer with email 'alice.johnson@example.com' already exists")));
    }
}
