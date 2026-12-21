package com.harshith.payment_service.payment;

import com.harshith.payment_service.merchant.Gateway;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, Long> {

    Optional<PaymentAttempt> findByPublicId(UUID publicId);

    /** Used when a callback or webhook arrives: the gateway only knows its own id. */
    Optional<PaymentAttempt> findByGatewayAndGatewayOrderId(Gateway gateway, String gatewayOrderId);
}
