package com.retailer.rewards.service;

import com.retailer.rewards.dto.CustomerRewardResponse;
import com.retailer.rewards.dto.MonthlyRewardDto;
import com.retailer.rewards.entity.Customer;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.service.impl.RewardCalculationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test suite for {@link RewardCalculationServiceImpl}.
 * <p>
 * Thoroughly validates rewards logic across all boundaries, edge cases, negative amounts,
 * and dynamic multi-month aggregation.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public class RewardCalculationServiceTest {

    private RewardCalculationService rewardCalculationService;

    @BeforeEach
    void setUp() {
        rewardCalculationService = new RewardCalculationServiceImpl();
    }

    /**
     * Tests standard reward point calculation rules with various monetary inputs.
     *
     * @param amountStr      purchase dollar amount
     * @param expectedPoints expected points earned
     */
    @ParameterizedTest(name = "Amount ${0} should award {1} points")
    @CsvSource({
            "0.00, 0",
            "25.00, 0",
            "49.99, 0",
            "50.00, 0",
            "50.01, 0",
            "51.00, 1",
            "75.00, 25",
            "99.99, 49",
            "100.00, 50",
            "100.99, 50",
            "101.00, 52",
            "120.00, 90",
            "150.00, 150",
            "200.00, 250",
            "500.00, 850"
    })
    @DisplayName("Calculate points for various purchase amounts")
    void testCalculatePoints(String amountStr, long expectedPoints) {
        BigDecimal amount = new BigDecimal(amountStr);
        long actualPoints = rewardCalculationService.calculatePoints(amount);
        assertEquals(expectedPoints, actualPoints);
    }

    /**
     * Tests that null amount returns 0 points.
     */
    @Test
    @DisplayName("Null amount should return 0 points")
    void testCalculatePoints_NullAmount() {
        long points = rewardCalculationService.calculatePoints(null);
        assertEquals(0L, points);
    }

    /**
     * Tests that negative amount returns 0 points.
     */
    @Test
    @DisplayName("Negative amount should return 0 points")
    void testCalculatePoints_NegativeAmount() {
        long points = rewardCalculationService.calculatePoints(new BigDecimal("-50.00"));
        assertEquals(0L, points);
    }

    /**
     * Tests the specific example from the assignment specification:
     * A $120 purchase = 2x$20 + 1x$50 = 90 points.
     */
    @Test
    @DisplayName("Verify assignment example: $120 purchase gives 90 points")
    void testAssignmentExample_120DollarsPurchase() {
        BigDecimal amount = new BigDecimal("120.00");
        long points = rewardCalculationService.calculatePoints(amount);
        assertEquals(90L, points, "A $120 purchase must equal 90 points (2x$20 + 1x$50)");
    }

    /**
     * Tests dynamic multi-month aggregation without hardcoded calendar periods.
     */
    @Test
    @DisplayName("Aggregate rewards dynamically across multiple months")
    void testAggregateCustomerRewards_MultipleMonths() {
        Customer customer = new Customer(1L, "Alice Johnson", "alice@example.com", "123-456", LocalDateTime.now());

        List<Transaction> transactions = new ArrayList<>();
        // May 2026: $120 (90 pts) + $75 (25 pts) = 115 pts
        transactions.add(new Transaction(1L, customer, new BigDecimal("120.00"), LocalDateTime.of(2026, 5, 5, 10, 0), "Tx 1"));
        transactions.add(new Transaction(2L, customer, new BigDecimal("75.00"), LocalDateTime.of(2026, 5, 20, 14, 0), "Tx 2"));

        // June 2026: $200 (250 pts)
        transactions.add(new Transaction(3L, customer, new BigDecimal("200.00"), LocalDateTime.of(2026, 6, 10, 12, 0), "Tx 3"));

        // July 2026: $45 (0 pts) + $100 (50 pts) = 50 pts
        transactions.add(new Transaction(4L, customer, new BigDecimal("45.00"), LocalDateTime.of(2026, 7, 4, 9, 0), "Tx 4"));
        transactions.add(new Transaction(5L, customer, new BigDecimal("100.00"), LocalDateTime.of(2026, 7, 25, 16, 0), "Tx 5"));

        CustomerRewardResponse response = rewardCalculationService.aggregateCustomerRewards(customer, transactions);

        assertNotNull(response);
        assertEquals(customer.getId(), response.getCustomerId());
        assertEquals(customer.getName(), response.getCustomerName());
        assertEquals(5L, response.getTotalTransactions());
        assertEquals(new BigDecimal("540.00"), response.getTotalAmountSpent());
        assertEquals(415L, response.getTotalRewardPoints(), "Total points should be 115 + 250 + 50 = 415");

        List<MonthlyRewardDto> monthlyRewards = response.getMonthlyRewards();
        assertEquals(3, monthlyRewards.size(), "Should have 3 distinct dynamic months");

        // Verify May 2026
        MonthlyRewardDto mayReward = monthlyRewards.get(0);
        assertEquals(2026, mayReward.getYear());
        assertEquals(5, mayReward.getMonthValue());
        assertEquals("MAY", mayReward.getMonthName());
        assertEquals(2L, mayReward.getTransactionCount());
        assertEquals(new BigDecimal("195.00"), mayReward.getTotalSpent());
        assertEquals(115L, mayReward.getPoints());

        // Verify June 2026
        MonthlyRewardDto juneReward = monthlyRewards.get(1);
        assertEquals(2026, juneReward.getYear());
        assertEquals(6, juneReward.getMonthValue());
        assertEquals("JUNE", juneReward.getMonthName());
        assertEquals(1L, juneReward.getTransactionCount());
        assertEquals(new BigDecimal("200.00"), juneReward.getTotalSpent());
        assertEquals(250L, juneReward.getPoints());

        // Verify July 2026
        MonthlyRewardDto julyReward = monthlyRewards.get(2);
        assertEquals(2026, julyReward.getYear());
        assertEquals(7, julyReward.getMonthValue());
        assertEquals("JULY", julyReward.getMonthName());
        assertEquals(2L, julyReward.getTransactionCount());
        assertEquals(new BigDecimal("145.00"), julyReward.getTotalSpent());
        assertEquals(50L, julyReward.getPoints());
    }

    /**
     * Tests empty transaction list returns zero points and empty monthly breakdown.
     */
    @Test
    @DisplayName("Empty transactions list yields zero reward points")
    void testAggregateCustomerRewards_EmptyTransactions() {
        Customer customer = new Customer(2L, "Bob Smith", "bob@example.com", "234-567", LocalDateTime.now());

        CustomerRewardResponse response = rewardCalculationService.aggregateCustomerRewards(customer, Collections.emptyList());

        assertNotNull(response);
        assertEquals(0L, response.getTotalRewardPoints());
        assertEquals(0L, response.getTotalTransactions());
        assertEquals(BigDecimal.ZERO, response.getTotalAmountSpent());
        assertTrue(response.getMonthlyRewards().isEmpty());
    }
}
