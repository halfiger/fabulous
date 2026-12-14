package com.tracker.budget.repository;

import com.tracker.budget.entity.RecurringPayment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class RecurringPaymentRepository {

    @PersistenceContext
    private EntityManager em;

    public RecurringPayment save (RecurringPayment payment) {
        if (payment.getId() == null) {
            em.persist(payment);
            return payment;
        }
        return em.merge(payment);
    }

    public Optional<RecurringPayment> findById (Long id) {
        return Optional.ofNullable(em.find(RecurringPayment.class, id));
    }

    public List<RecurringPayment> findActiveDuePayments (LocalDate date) {
        return em.createQuery(
                "SELECT r FROM RecurringPayment r " +
                        "WHERE r.active = true AND r.nextRunDate <= :date", RecurringPayment.class)
                .setParameter("date", date)
                .getResultList();
    }
}
