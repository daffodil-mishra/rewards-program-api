package com.retailer.rewards.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing customer information in API responses.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
public class CustomerDto {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private LocalDateTime createdAt;

    /**
     * Default constructor.
     */
    public CustomerDto() {
    }

    /**
     * Parameterized constructor.
     *
     * @param id          customer ID
     * @param name        customer name
     * @param email       customer email
     * @param phoneNumber customer phone
     * @param createdAt   creation timestamp
     */
    public CustomerDto(Long id, String name, String email, String phoneNumber, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
