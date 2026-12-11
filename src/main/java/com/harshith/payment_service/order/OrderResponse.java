package com.harshith.payment_service.order;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        String merchantOrderRef,
        long amountMinor,
        String currency,
        OrderStatus status,
        LocalDateTime expiresAt,
        LocalDateTime createdAt
) {
    public static OrderResponse from(PaymentOrder order) {
        return new OrderResponse(
                order.getPublicId(),
                order.getMerchantOrderRef(),
                order.getAmountMinor(),
                order.getCurrency(),
                order.getStatus(),
                order.getExpiresAt(),
                order.getCreatedAt()
        );
    }
}