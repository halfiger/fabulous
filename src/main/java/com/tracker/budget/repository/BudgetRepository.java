package com.tracker.budget.repository;

import com.tracker.budget.entity.Budget;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class BudgetRepository {

    @PersistenceContext
    private EntityManager em;

    public Budget save(Budget budget) {
        if (budget.getId() == null) {
            em.persist(budget);
            return budget;
        }
        return em.merge(budget);
    }

    public Optional<Budget> findById(Long id) {
        return Optional.ofNullable(em.find(Budget.class, id));
    }

    public Optional<Budget> findActiveBudget(Long userId, Long categoryId, LocalDate date) {
        try {
            Budget budget = em.createQuery(
                            "SELECT b FROM Budget b WHERE b.user.id = :userId AND b.category.id = :categoryId " +
                                    "AND :date BETWEEN b.periodStart AND b.periodEnd()", Budget.class)
                    .setParameter("userId", userId)
                    .setParameter("categoryId", categoryId)
                    .setParameter("date", date)
                    .getSingleResult();

            return Optional.of(budget);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    public List<Budget> findByUserId(Long userId) {
        return em.createQuery("SELECT b FROM Budget b WHERE b.user.id = :userId ORDER BY b.periodStart DESC", Budget.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
