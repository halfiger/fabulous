package com.tracker.budget.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table (name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (nullable = false,
            unique = true,
            length = 255)
    private String email;

    @Column (name = "full_name",
    nullable = false, length = 150)
    private String fullName;

    @Column (name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected User() {}

    public User (String email,String fullName) {
        this.email = email;
        this.fullName = fullName;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public Long getId () {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail (String email) {
        this.email = email;
    }

    public String getFullName () {
        return fullName;
    }

    public void setFullName (String fullName) {
        this.fullName  = fullName;
    }

    public Instant getCreatedAt () {
        return createdAt;
    }

    @Override
    public boolean equals (Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return id !=null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode () {
        return getClass().hashCode();
    }

}
