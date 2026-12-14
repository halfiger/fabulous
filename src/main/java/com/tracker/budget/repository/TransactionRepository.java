package com.tracker.budget.repository;

import com.tracker.budget.entity.Transaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class TransactionRepository {
    @PersistenceContext
    private EntityManager em;

    public Transaction save(Transaction transaction) {
        if (transaction.getId() == null) {
            em.persist(transaction);
            return transaction;
        }
        return em.merge(transaction);
    }

    public Optional<Transaction> findById(Long id) {
        return Optional.ofNullable(em.find(Transaction.class, id));
    }

    public BigDecimal calculateTotalSpent(Long userId, Long categoryId,
                                          LocalDate startDate, LocalDate endDate) {
        return em.createQuery(
                        "SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
                                "WHERE t.user.id = :userId AND t.category.id = :categoryId " +
                                "AND t.transactionDate BETWEEN :startDate AND :endDate", BigDecimal.class)
                .setParameter("userId", userId)
                .setParameter("categoryId", categoryId)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getSingleResult();
    }

    public List<Transaction> findByUserIdAndPeriod(Long userId, LocalDate startDate, LocalDate endDate) {
        return em.createQuery(
                        "SELECT t FROM Transaction t WHERE t.user.id = :userId AND t.transactionDate BETWEEN :startDate AND :endDate " +
                                "ORDER By t.transactionDate  DESC", Transaction.class)
                .setParameter("userId", userId)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }




}
