package com.harshith.payment_service.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    Optional<PaymentOrder> findByPublicId(UUID publicId);

    /** Scoped to a merchant so one merchant can never read another's order. */
    Optional<PaymentOrder> findByPublicIdAndMerchantId(UUID publicId, Long merchantId);

    /** Idempotent create: look up an existing order by the merchant's own reference. */
    Optional<PaymentOrder> findByMerchantIdAndMerchantOrderRef(Long merchantId, String merchantOrderRef);
}
