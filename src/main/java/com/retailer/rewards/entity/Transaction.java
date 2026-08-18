package com.retailer.rewards.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a purchase transaction made by a Customer.
 *
 * @author Retailer Engineering Team
 * @version 1.0.0
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Column(name = "description", length = 255)
    private String description;

    /**
     * Default no-argument constructor required by JPA.
     */
    public Transaction() {
    }

    /**
     * Parameterized constructor without identifier.
     *
     * @param customer        the associated customer
     * @param amount          the transaction purchase amount
     * @param transactionDate the timestamp when the purchase took place
     * @param description     optional purchase notes or description
     */
    public Transaction(Customer customer, BigDecimal amount, LocalDateTime transactionDate, String description) {
        this.customer = customer;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    /**
     * Parameterized constructor including identifier.
     *
     * @param id              the transaction database identifier
     * @param customer        the associated customer
     * @param amount          the transaction purchase amount
     * @param transactionDate the timestamp when the purchase took place
     * @param description     optional purchase notes or description
     */
    public Transaction(Long id, Customer customer, BigDecimal amount, LocalDateTime transactionDate, String description) {
        this.id = id;
        this.customer = customer;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", amount=" + amount +
                ", transactionDate=" + transactionDate +
                ", description='" + description + '\'' +
                '}';
    }
}
