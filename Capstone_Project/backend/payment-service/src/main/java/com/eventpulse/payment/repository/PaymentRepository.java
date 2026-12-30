package com.eventpulse.payment.repository;

import com.eventpulse.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionRef(String transactionRef);
    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Payment> findByBookingReference(String bookingReference);
}
