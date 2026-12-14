package com.tracker.budget.repository;

import com.tracker.budget.entity.Category;
import com.tracker.budget.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CategoryRepository {

    @PersistenceContext
    private EntityManager em;

    public Category save(Category category) {
        if (category.getId() == null) {
            em.persist(category);
            return category;
        }
        return em.merge(category);
    }

    public Optional<Category> findById(Long id) {
        return Optional.ofNullable(em.find(Category.class, id));
    }

    public List<Category> findByUserId(Long userId) {
        return em.createQuery("SELECT c FROM Category c " +
                        "WHERE c.user.id = :userId Order By c.name ASC", Category.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public boolean existsByUserIdAndName(Long userId, String name) {
        Long count = em.createQuery(
                        "SELECT COUNT (c) FROM Category c " +
                                "WHERE c.user.id = :userId AND LOWER (c.name) = LOWER(:name)", Long.class)
                .setParameter("userId", userId)
                .setParameter("name", name)
                .getSingleResult();
        return count > 0;
    }
}
