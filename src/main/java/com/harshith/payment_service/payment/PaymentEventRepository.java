package com.harshith.payment_service.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentEventRepository extends JpaRepository<PaymentEvent, Long> {

    /** The full history of one attempt, oldest first. Handy for debugging and support. */
    List<PaymentEvent> findByPaymentAttemptIdOrderByCreatedAtAsc(Long paymentAttemptId);
}
