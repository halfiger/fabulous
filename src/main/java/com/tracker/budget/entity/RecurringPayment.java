package com.tracker.budget.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table (name = "recurring_payments")
public class RecurringPayment {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "user_id", nullable = false)
    private User user;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "category_id", nullable = false)
    private Category category;

    @Column (nullable = false, length = 120)
    private String title;

    @Column (nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated (EnumType.STRING)
    @Column (nullable = false, length = 20)
    private PaymentFrequency frequency;

    @Column (name = "next_run_date", nullable = false)
    private LocalDate nextRunDate;

    @Column (nullable = false)
    private boolean active = true;

    protected RecurringPayment() {
    }

    public RecurringPayment(User user, Category category, String title, BigDecimal amount,
                            PaymentFrequency frequency, LocalDate nextRunDate) {
        this.user = user;
        this.category = category;
        this.title = title;
        this.amount = amount;
        this.frequency = frequency;
        this.nextRunDate = nextRunDate;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentFrequency getFrequency() { return frequency; }
    public void setFrequency(PaymentFrequency frequency) { this.frequency = frequency; }
    public LocalDate getNextRunDate() { return nextRunDate; }
    public void setNextRunDate(LocalDate nextRunDate) { this.nextRunDate = nextRunDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RecurringPayment other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}