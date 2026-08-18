package com.retailer.rewards.controller;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test suite for {@link RewardController}.
 * <p>
 * Tests end-to-end reward point calculation and aggregation against initialized H2 database.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class RewardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/v1/rewards/customers/1 returns dynamic multi-month reward summary for Alice Johnson")
    void testGetCustomerRewards_AliceJohnson() throws Exception {
        mockMvc.perform(get("/api/v1/rewards/customers/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId", is(1)))
                .andExpect(jsonPath("$.customerName", is("Alice Johnson")))
                .andExpect(jsonPath("$.customerEmail", is("alice.johnson@example.com")))
                .andExpect(jsonPath("$.totalTransactions", is(6)))
                .andExpect(jsonPath("$.totalRewardPoints", is(485))) // 115 (May) + 250 (Jun) + 50 (Jul) + 70 (Aug) = 485
                .andExpect(jsonPath("$.monthlyRewards", hasSize(4)));
    }

    @Test
    @DisplayName("GET /api/v1/rewards/customers/1 with 3-month date filter returns exactly 3 months")
    void testGetCustomerRewards_ThreeMonthWindow() throws Exception {
        mockMvc.perform(get("/api/v1/rewards/customers/1")
                        .param("startDate", "2026-05-01")
                        .param("endDate", "2026-07-31")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId", is(1)))
                .andExpect(jsonPath("$.totalTransactions", is(5)))
                .andExpect(jsonPath("$.totalRewardPoints", is(415))) // 115 + 250 + 50 = 415
                .andExpect(jsonPath("$.monthlyRewards", hasSize(3)))
                .andExpect(jsonPath("$.monthlyRewards[0].monthName", is("MAY")))
                .andExpect(jsonPath("$.monthlyRewards[0].points", is(115)))
                .andExpect(jsonPath("$.monthlyRewards[1].monthName", is("JUNE")))
                .andExpect(jsonPath("$.monthlyRewards[1].points", is(250)))
                .andExpect(jsonPath("$.monthlyRewards[2].monthName", is("JULY")))
                .andExpect(jsonPath("$.monthlyRewards[2].points", is(50)));
    }

    @Test
    @DisplayName("GET /api/v1/rewards/customers/5 for customer with no transactions returns 0 points")
    void testGetCustomerRewards_NoTransactions() throws Exception {
        mockMvc.perform(get("/api/v1/rewards/customers/5")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId", is(5)))
                .andExpect(jsonPath("$.customerName", is("Evan Wright")))
                .andExpect(jsonPath("$.totalTransactions", is(0)))
                .andExpect(jsonPath("$.totalRewardPoints", is(0)))
                .andExpect(jsonPath("$.monthlyRewards", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/v1/rewards/customers/999 for non-existent customer returns 404 Not Found")
    void testGetCustomerRewards_CustomerNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/rewards/customers/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", is("Customer not found with ID: 999")));
    }

    @Test
    @DisplayName("GET /api/v1/rewards/customers/1 with invalid date range returns 400 Bad Request")
    void testGetCustomerRewards_InvalidDateRange() throws Exception {
        mockMvc.perform(get("/api/v1/rewards/customers/1")
                        .param("startDate", "2026-08-01")
                        .param("endDate", "2026-05-01")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("Start date '2026-08-01' cannot be after end date '2026-05-01'")));
    }

    @Test
    @DisplayName("GET /api/v1/rewards/customers returns reward summaries for all enrolled customers")
    void testGetAllCustomerRewards() throws Exception {
        mockMvc.perform(get("/api/v1/rewards/customers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
    }
}
