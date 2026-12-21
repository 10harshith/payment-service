package com.harshith.payment_service.gateway;

import java.util.UUID;

/** What we send to a gateway to start a payment. */
public record GatewayInitiateRequest(
        UUID attemptId,      // our payment attempt's public id, so the gateway can refer back to it
        long amountMinor,
        String currency,
        String returnUrl     // where the gateway sends the customer after paying
) {}
