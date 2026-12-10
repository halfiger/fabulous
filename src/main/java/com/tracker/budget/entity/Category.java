package com.tracker.budget.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table (name = "categories",
        uniqueConstraints = @UniqueConstraint (name = "uq_categories_user_name", columnNames = {"user_id", "name"}
        ))
public class Category {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY,
    optional = false)
    @JoinColumn (name = "user_id", nullable = false)
    private User user;

    @Column (nullable = false, length = 100)
    private String name;

    @Column (length = 255)
    private String description;
    protected Category() {}

    public Category (User user, String name, String description) {
        this.user = user;
        this.name = name;
        this.description = description;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public boolean equals (Object o) {
        if (this == o) return true;
        if ( !(o instanceof Category other)) return false;
        return id != null && Objects.equals (id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
