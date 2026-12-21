package com.harshith.payment_service.gateway;

import com.harshith.payment_service.merchant.Gateway;

/**
 * The contract every payment gateway must follow.
 *
 * The rest of the code only talks to this interface, never to a specific gateway.
 * Adding a new gateway means writing one new class that implements it;
 * nothing in the payment flow has to change.
 */
public interface PaymentGateway {

    /** Which gateway this implementation is, e.g. MOCK_A. */
    Gateway name();

    /** Ask the gateway to start a payment. Returns its id for the payment and a checkout URL. */
    GatewayInitiateResponse initiate(GatewayInitiateRequest request);

    /** Ask the gateway what really happened to a payment. Used to verify callbacks and webhooks. */
    GatewayStatusResponse checkStatus(String gatewayOrderId);
}
