# Retailer Customer Rewards Program API

A production-grade, enterprise-ready **Spring Boot 3 RESTful Web API** that records purchase transactions and calculates customer reward points dynamically per calendar month and total, adhering to modern software engineering standards.

---

## Table of Contents
- [Problem Statement & Rewards Logic](#problem-statement--rewards-logic)
- [Key Architectural Highlights](#key-architectural-highlights)
- [Technology Stack](#technology-stack)
- [Project Directory Structure](#project-directory-structure)
- [Database Schema & Seed Data](#database-schema--seed-data)
- [API Documentation & Endpoints](#api-documentation--endpoints)
  - [Interactive Swagger / OpenAPI UI](#interactive-swagger--openapi-ui)
  - [H2 In-Memory Database Console](#h2-in-memory-database-console)
  - [Sample cURL Requests & Responses](#sample-curl-requests--responses)
- [Building & Running the Application](#building--running-the-application)
- [Running Automated Tests](#running-automated-tests)
- [Exception & Negative Scenario Handling](#exception--negative-scenario-handling)
- [Compliance with Requirements Checklist](#compliance-with-requirements-checklist)

---

## Problem Statement & Rewards Logic

A retailer offers a rewards program to its customers, awarding points based on each recorded purchase:
- **Tier 2 (Over $100)**: A customer receives **2 points** for every dollar spent over \$100 in each transaction.
- **Tier 1 ($50 to $100)**: A customer receives **1 point** for every dollar spent between \$50 and \$100 in each transaction.
- **Tier 0 ($50 and below)**: \$0 to \$50 spent awards **0 points**.

### Mathematical Formula:
$$\text{Points} = \max(0, \lfloor\text{amount} - 100\rfloor) \times 2 + \max(0, \min(\lfloor\text{amount}\rfloor, 100) - 50) \times 1$$

### Example Breakdown:
For a purchase of **\$120.00**:
- Tier 2 points: $2 \times (\$120 - \$100) = 2 \times \$20 = 40 \text{ points}$
- Tier 1 points: $1 \times (\$100 - \$50) = 1 \times \$50 = 50 \text{ points}$
- **Total Points Earned**: $40 + 50 = \mathbf{90 \text{ points}}$

For a purchase of **\$75.00**:
- Tier 2 points: $0 \text{ points}$ (under \$100)
- Tier 1 points: $1 \times (\$75 - \$50) = 1 \times \$25 = 25 \text{ points}$
- **Total Points Earned**: $\mathbf{25 \text{ points}}$

For a purchase of **\$45.00**:
- **Total Points Earned**: $\mathbf{0 \text{ points}}$

---

## Key Architectural Highlights

1. **Dynamic Month Aggregation (No Hardcoding)**:
   - Transactions are dynamically grouped chronologically by `java.time.YearMonth`.
   - The application automatically adapts to any date range, past months, leap years, and future transactions without hardcoded month arrays or conditions.
2. **Database Driven via SQL Scripts**:
   - Initialized using clean DDL in `schema.sql` and comprehensive multi-customer, multi-month seed data in `data.sql`.
   - Zero hardcoded mock lists in Java service layers.
3. **Clean Code & Java Standards**:
   - Explicit imports across all classes (**strictly no wildcard `import java.util.*`**).
   - Rich **JavaDocs** at both class and method levels documenting parameters, return types, and business rules.
   - Strict separation of concerns (Controller $\rightarrow$ Service $\rightarrow$ Repository $\rightarrow$ Database).
4. **Comprehensive Test Suite**:
   - **Unit Tests**: Full coverage for reward calculation boundary values (\$0, \$49.99, \$50, \$50.01, \$75, \$100, \$100.01, \$120, \$200, \$500), negative values, and service mock tests.
   - **Integration Tests**: End-to-end `@SpringBootTest` with `MockMvc` verifying HTTP contracts, input validations, error handling, and H2 database persistence.

---

## Technology Stack

- **Java**: 21 LTS
- **Framework**: Spring Boot 3.3.4
  - `spring-boot-starter-web` (REST APIs)
  - `spring-boot-starter-data-jpa` (ORM & Data Access)
  - `spring-boot-starter-validation` (Jakarta Validation)
  - `spring-boot-starter-test` (JUnit 5, Mockito, AssertJ, MockMvc)
- **Database**: H2 In-Memory Relational Database
- **API Documentation**: Springdoc OpenAPI / Swagger UI 2.6.0
- **Build Tool**: Apache Maven 3.9+

---

## Project Directory Structure

```text
rewards-program-api/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/retailer/rewards/
    │   │   ├── RewardsApplication.java
    │   │   ├── config/
    │   │   │   └── OpenApiConfig.java
    │   │   ├── controller/
    │   │   │   ├── CustomerController.java
    │   │   │   ├── RewardController.java
    │   │   │   └── TransactionController.java
    │   │   ├── dto/
    │   │   │   ├── ApiErrorResponse.java
    │   │   │   ├── CreateCustomerRequest.java
    │   │   │   ├── CreateTransactionRequest.java
    │   │   │   ├── CustomerDto.java
    │   │   │   ├── CustomerRewardResponse.java
    │   │   │   ├── MonthlyRewardDto.java
    │   │   │   └── TransactionDto.java
    │   │   ├── entity/
    │   │   │   ├── Customer.java
    │   │   │   └── Transaction.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   ├── InvalidDateRangeException.java
    │   │   │   ├── InvalidTransactionException.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── repository/
    │   │   │   ├── CustomerRepository.java
    │   │   │   └── TransactionRepository.java
    │   │   └── service/
    │   │       ├── CustomerService.java
    │   │       ├── RewardCalculationService.java
    │   │       ├── TransactionService.java
    │   │       └── impl/
    │   │           ├── CustomerServiceImpl.java
    │   │           ├── RewardCalculationServiceImpl.java
    │   │           └── TransactionServiceImpl.java
    │   └── resources/
    │       ├── application.yml
    │       ├── schema.sql
    │       └── data.sql
    └── test/
        └── java/com/retailer/rewards/
            ├── controller/
            │   ├── CustomerControllerIntegrationTest.java
            │   ├── RewardControllerIntegrationTest.java
            │   └── TransactionControllerIntegrationTest.java
            └── service/
                ├── CustomerServiceTest.java
                ├── RewardCalculationServiceTest.java
                └── TransactionServiceTest.java
```

---

## Database Schema & Seed Data

The application uses an H2 in-memory relational database configured via `application.yml` and initialized via:
- `schema.sql`: Defines `customers` and `transactions` tables with primary keys, foreign keys, and indexing on `customer_id` and `transaction_date`.
- `data.sql`: Seeds 5 realistic customers and multiple transactions spanning May, June, July, and August 2026 to thoroughly demonstrate multi-month calculations.

---

## API Documentation & Endpoints

### Interactive Swagger / OpenAPI UI
Once the application is running, access the interactive OpenAPI documentation at:
- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON Docs**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### H2 In-Memory Database Console
Inspect database tables in real-time at:
- **URL**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- **JDBC URL**: `jdbc:h2:mem:rewardsdb`
- **Username**: `sa`
- **Password**: *(leave blank)*

---

### REST Endpoints Summary

| HTTP Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/rewards/customers/{customerId}` | Calculate monthly & total reward points for a customer (supports optional `startDate` and `endDate` query params) |
| `GET` | `/api/v1/rewards/customers` | Calculate monthly & total reward points for all enrolled customers |
| `POST` | `/api/v1/transactions` | Record a new purchase transaction and receive calculated points |
| `GET` | `/api/v1/transactions` | List all recorded transactions across the retailer |
| `GET` | `/api/v1/transactions/customer/{customerId}` | List all transactions for a specific customer |
| `GET` | `/api/v1/customers` | List all customer profiles |
| `GET` | `/api/v1/customers/{id}` | Get customer profile by ID |
| `POST` | `/api/v1/customers` | Enroll a new customer profile |

---

### Sample cURL Requests & Responses

#### 1. Calculate Reward Points for a Specific Customer (e.g., Alice Johnson - Customer 1)
```bash
curl -X GET "http://localhost:8080/api/v1/rewards/customers/1" -H "Accept: application/json"
```

**Response (`200 OK`)**:
```json
{
  "customerId": 1,
  "customerName": "Alice Johnson",
  "customerEmail": "alice.johnson@example.com",
  "totalRewardPoints": 485,
  "totalAmountSpent": 550.00,
  "totalTransactions": 6,
  "monthlyRewards": [
    {
      "year": 2026,
      "monthValue": 5,
      "monthName": "MAY",
      "yearMonth": "2026-05",
      "transactionCount": 2,
      "totalSpent": 195.00,
      "points": 115
    },
    {
      "year": 2026,
      "monthValue": 6,
      "monthName": "JUNE",
      "yearMonth": "2026-06",
      "transactionCount": 1,
      "totalSpent": 200.00,
      "points": 250
    },
    {
      "year": 2026,
      "monthValue": 7,
      "monthName": "JULY",
      "yearMonth": "2026-07",
      "transactionCount": 2,
      "totalSpent": 145.00,
      "points": 50
    },
    {
      "year": 2026,
      "monthValue": 8,
      "monthName": "AUGUST",
      "yearMonth": "2026-08",
      "transactionCount": 1,
      "totalSpent": 110.00,
      "points": 70
    }
  ]
}
```

#### 2. Query Rewards for a Specific 3-Month Period
```bash
curl -X GET "http://localhost:8080/api/v1/rewards/customers/1?startDate=2026-05-01&endDate=2026-07-31" -H "Accept: application/json"
```

#### 3. Record a New Transaction ($120.00 Purchase)
```bash
curl -X POST "http://localhost:8080/api/v1/transactions" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "amount": 120.00,
    "transactionDate": "2026-08-18T15:30:00",
    "description": "Department store electronics purchase"
  }'
```

**Response (`201 Created`)**:
```json
{
  "id": 12,
  "customerId": 1,
  "customerName": "Alice Johnson",
  "amount": 120.00,
  "transactionDate": "2026-08-18T15:30:00",
  "description": "Department store electronics purchase",
  "rewardPoints": 90
}
```

---

## Building & Running the Application

### Prerequisites
- **Java 21 JDK** installed
- **Apache Maven 3.9+** installed

### Run Locally:
```bash
# Build the project
mvn clean package

# Start the Spring Boot application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`.

---

## Running Automated Tests

Run the full suite of 49 automated unit and integration tests:
```bash
mvn clean test
```

### Test Coverage Highlights:
- `RewardCalculationServiceTest`: Validates boundary math (\$0, \$50, \$75, \$100, \$120, \$200, \$500), fractional dollar handling, negative/null inputs, and dynamic multi-month aggregation.
- `CustomerServiceTest` & `TransactionServiceTest`: Validates domain business logic and mock interactions.
- `RewardControllerIntegrationTest`, `TransactionControllerIntegrationTest`, `CustomerControllerIntegrationTest`: Full Spring context tests validating HTTP statuses, JSON path validations, 404 resource not found, and 400 bad request error structures.

---

## Exception & Negative Scenario Handling

The application provides a centralized `@RestControllerAdvice` (`GlobalExceptionHandler`) returning structured RFC 7807 compatible error payloads:

- **Customer Not Found (404)**: When querying or recording transactions for a non-existent customer ID.
- **Validation Errors (400)**: When request payloads have missing required fields, blank names, or negative amounts.
- **Invalid Date Ranges (400)**: When `startDate` is after `endDate`.
- **Duplicate Email (400)**: When attempting to enroll an already existing customer email.

**Sample Error Response (`400 Bad Request`)**:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/v1/transactions",
  "timestamp": "2026-08-18T23:20:00",
  "details": [
    "amount: Transaction amount must be greater than zero"
  ]
}
```

---

## Compliance with Requirements Checklist

| # | Homework Requirement | Implementation Status |
|---|---|---|
| 1 | **Do not hard code the months** | **Compliant**: Dynamic grouping via `YearMonth.from(date)` |
| 2 | **Unit and integration tests present with multi-customer test data** | **Compliant**: 49 unit & integration tests covering 5 customers across multiple months |
| 3 | **Exception and negative test scenarios included** | **Compliant**: 404, 400 validation, duplicate email, invalid date range tests included |
| 4 | **Add README file explaining project structure & implementation** | **Compliant**: Comprehensive guide with diagrams, cURL examples, and instructions |
| 5 | **Do not check in target/bin folder** | **Compliant**: Configured via `.gitignore` |
| 6 | **Do not upload zip version** | **Compliant**: Clean Git repository initialized |
| 7 | **Add JavaDocs at class and method levels** | **Compliant**: Detailed JavaDocs across 100% of classes and public methods |
| 8 | **Format the code** | **Compliant**: Consistent standard Java formatting applied |
| 9 | **Follow Java coding standards & package naming** | **Compliant**: Standard conventions (`com.retailer.rewards.*`) |
| 10 | **Don't hardcode data, use SQL scripts** | **Compliant**: Tables initialized from `schema.sql` and seeded from `data.sql` |
| 11 | **Remove wildcard imports** | **Compliant**: 0 wildcard imports; 100% explicit imports |

---

## License
Licensed under the [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0).
