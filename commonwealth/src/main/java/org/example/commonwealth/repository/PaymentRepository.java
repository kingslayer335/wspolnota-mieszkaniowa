package org.example.commonwealth.repository;

import org.example.commonwealth.entity.Payment;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.payment.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByApartmentIdAndStatus(Long apartmentId, PaymentStatus status);
    Boolean existsByPayer(User payer);

    @Query("SELECT p FROM Payment p WHERE (:payerId IS NULL OR p.payer.id = :payerId) AND (:status IS NULL OR p.status = :status) ORDER BY p.dueDate DESC")
    List<Payment> findByOptionalPayerIdAndStatusOrderByDueDateDesc(@Param("payerId") Long payerId, @Param("status") PaymentStatus status);
}
