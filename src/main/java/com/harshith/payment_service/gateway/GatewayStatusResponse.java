package com.harshith.payment_service.gateway;

/** What a gateway says when we ask for the real status of a payment. */
public record GatewayStatusResponse(
        String gatewayOrderId,
        GatewayPaymentStatus status,
        long amountMinor,        // what the gateway actually charged, to cross-check against our attempt
        String failureReason     // null unless FAILED
) {}
