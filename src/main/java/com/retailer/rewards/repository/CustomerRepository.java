package com.retailer.rewards.repository;

import com.retailer.rewards.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA Repository for managing {@link Customer} entities.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Finds a customer by their unique email address.
     *
     * @param email the customer's email address
     * @return an {@link Optional} containing the customer if found, or empty otherwise
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Checks if a customer exists with the given email address.
     *
     * @param email the email to check
     * @return true if exists, false otherwise
     */
    boolean existsByEmail(String email);
}
