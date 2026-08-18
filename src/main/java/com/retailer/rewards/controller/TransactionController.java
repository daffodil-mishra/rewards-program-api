package com.retailer.rewards.controller;

import com.retailer.rewards.dto.ApiErrorResponse;
import com.retailer.rewards.dto.CreateTransactionRequest;
import com.retailer.rewards.dto.TransactionDto;
import com.retailer.rewards.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller exposing endpoints for creating and querying purchase transactions.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transaction Management", description = "Endpoints for recording purchases and querying transaction records")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Records a new customer purchase transaction.
     *
     * @param request the transaction payload
     * @return a {@link ResponseEntity} containing the created {@link TransactionDto} with calculated points
     */
    @Operation(
            summary = "Record a new transaction",
            description = "Creates a purchase record for a customer and returns the transaction details with reward points calculated."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transaction successfully created",
                    content = @Content(schema = @Schema(implementation = TransactionDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid transaction parameters or validation failed",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Customer ID not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<TransactionDto> recordTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        TransactionDto transaction = transactionService.recordTransaction(request);
        return new ResponseEntity<>(transaction, HttpStatus.CREATED);
    }

    /**
     * Retrieves all recorded transactions across the system.
     *
     * @return a {@link ResponseEntity} containing list of {@link TransactionDto}
     */
    @Operation(
            summary = "Get all transactions",
            description = "Fetches a chronological list of all recorded customer purchases."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of transactions retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TransactionDto.class))))
    })
    @GetMapping
    public ResponseEntity<List<TransactionDto>> getAllTransactions() {
        List<TransactionDto> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    /**
     * Retrieves all recorded transactions for a specific customer.
     *
     * @param customerId the customer identifier
     * @return a {@link ResponseEntity} containing list of {@link TransactionDto}
     */
    @Operation(
            summary = "Get transactions by customer ID",
            description = "Fetches all purchase transactions recorded for a single customer."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Customer transactions retrieved successfully",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TransactionDto.class)))),
            @ApiResponse(responseCode = "404", description = "Customer ID not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<TransactionDto>> getTransactionsByCustomerId(
            @Parameter(description = "Customer ID", required = true, example = "1")
            @PathVariable("customerId") Long customerId) {
        List<TransactionDto> transactions = transactionService.getTransactionsByCustomerId(customerId);
        return ResponseEntity.ok(transactions);
    }
}
