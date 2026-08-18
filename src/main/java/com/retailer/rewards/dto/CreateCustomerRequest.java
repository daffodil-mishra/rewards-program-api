package com.retailer.rewards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating a new Customer.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Schema(description = "Request body for enrolling a new customer")
public class CreateCustomerRequest {

    @NotBlank(message = "Customer name cannot be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Schema(description = "Customer's full name", example = "John Doe")
    private String name;

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email must be a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    @Schema(description = "Customer's unique email address", example = "john.doe@example.com")
    private String email;

    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    @Schema(description = "Customer's contact phone number", example = "555-123-4567")
    private String phoneNumber;

    public CreateCustomerRequest() {
    }

    public CreateCustomerRequest(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
