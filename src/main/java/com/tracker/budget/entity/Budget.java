package com.tracker.budget.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table (name = "budgets")
public class Budget {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "user_id", nullable = false)
    private User user;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "user_id", nullable = false)
    private Category category;

    @Column (name = "limit_amount", nullable = false,
    precision = 12, scale = 2)
    private BigDecimal limitAmount;

    @Column (name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column (name = "period_end", nullable = false)
    private LocalDate periodEnd;

    protected Budget () {}

    public Budget (User user, Category category, BigDecimal limitAmount, LocalDate periodStart, LocalDate periodEnd) {
        this.user = user;
        this.category = category;
        this.limitAmount = limitAmount;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public BigDecimal getLimitAmount() { return limitAmount; }
    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }
    public LocalDate getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDate periodStart) { this.periodStart = periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDate periodEnd) { this.periodEnd = periodEnd; }

    @Override
    public boolean equals (Object o) {
        if (this == o) {return true;}
        if (!(o instanceof Budget other)) {return false;}
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode () {
        return getClass().hashCode();
    }

}
