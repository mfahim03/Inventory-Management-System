package com.myname.backend.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** One stock adjustment: who changed which product, by how much, and when. Powers the reports. */
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Null if the user was deleted later. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** Positive = stock added, negative = stock removed. */
    @Column(nullable = false)
    private int changeAmount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected StockMovement() {
    }

    public StockMovement(Product product, User user, int changeAmount) {
        this.product = product;
        this.user = user;
        this.changeAmount = changeAmount;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public User getUser() { return user; }
    public int getChangeAmount() { return changeAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
