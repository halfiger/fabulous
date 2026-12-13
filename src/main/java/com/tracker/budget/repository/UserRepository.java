package com.tracker.budget.repository;

import com.tracker.budget.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepository {

    @PersistenceContext
    private EntityManager em;

    public User save (User user) {
        if (user.getId () == null) {
            em.persist(user);
            return user;
        }
        return em.merge(user);
    }

    public Optional <User> findById (Long id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    public Optional <User> findByEmail (String email) {
        try {
            User user = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(user);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}