package com.harshith.payment_service.gateway;

/** What a gateway gives back when a payment is started. */
public record GatewayInitiateResponse(
        String gatewayOrderId,   // the gateway's own id for this payment
        String checkoutUrl       // the page the customer opens to pay
) {}
