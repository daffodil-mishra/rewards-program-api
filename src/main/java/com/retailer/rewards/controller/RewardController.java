package com.retailer.rewards.controller;

import com.retailer.rewards.dto.ApiErrorResponse;
import com.retailer.rewards.dto.CustomerRewardResponse;
import com.retailer.rewards.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller exposing endpoints for querying customer reward points.
 * <p>
 * Computes monthly reward breakdown and overall totals dynamically.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/rewards")
@Tag(name = "Rewards Management", description = "Endpoints for calculating and fetching customer reward points")
public class RewardController {

    private final TransactionService transactionService;

    public RewardController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Retrieves the reward points summary for a specific customer.
     *
     * @param customerId the customer identifier
     * @param startDate  optional start date filter (ISO format: yyyy-MM-dd)
     * @param endDate    optional end date filter (ISO format: yyyy-MM-dd)
     * @return a {@link ResponseEntity} containing the {@link CustomerRewardResponse}
     */
    @Operation(
            summary = "Get rewards for a specific customer",
            description = "Calculates reward points earned per month and total points for a customer over their transactions or an optional date window."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer reward summary successfully retrieved",
                    content = @Content(schema = @Schema(implementation = CustomerRewardResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid date range parameters",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Customer not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<CustomerRewardResponse> getCustomerRewards(
            @Parameter(description = "Customer ID", required = true, example = "1")
            @PathVariable("customerId") Long customerId,
            @Parameter(description = "Optional start date filter (yyyy-MM-dd)", example = "2026-05-01")
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Optional end date filter (yyyy-MM-dd)", example = "2026-07-31")
            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        CustomerRewardResponse response = transactionService.getCustomerRewards(customerId, startDate, endDate);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves reward points summaries for all registered customers.
     *
     * @param startDate optional start date filter (ISO format: yyyy-MM-dd)
     * @param endDate   optional end date filter (ISO format: yyyy-MM-dd)
     * @return a {@link ResponseEntity} containing a list of {@link CustomerRewardResponse}
     */
    @Operation(
            summary = "Get rewards for all customers",
            description = "Calculates monthly and total reward points for all enrolled customers over an optional date window."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer reward summaries successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid date range parameters",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/customers")
    public ResponseEntity<List<CustomerRewardResponse>> getAllCustomerRewards(
            @Parameter(description = "Optional start date filter (yyyy-MM-dd)", example = "2026-05-01")
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Optional end date filter (yyyy-MM-dd)", example = "2026-07-31")
            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<CustomerRewardResponse> responses = transactionService.getAllCustomerRewards(startDate, endDate);
        return ResponseEntity.ok(responses);
    }
}
