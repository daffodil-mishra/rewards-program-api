package com.retailer.rewards;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Retailer Customer Rewards Program Spring Boot Application.
 * <p>
 * This application exposes RESTful APIs to calculate and query customer reward points
 * earned over dynamic monthly periods based on recorded purchase transactions.
 * </p>
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@SpringBootApplication
public class RewardsApplication {

    /**
     * Bootstraps the Spring Boot application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(RewardsApplication.class, args);
    }
}
