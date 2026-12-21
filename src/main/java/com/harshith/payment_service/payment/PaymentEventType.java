package com.harshith.payment_service.payment;

/**
 * What happened to a payment attempt. Each one becomes a row in payment_event.
 */
public enum PaymentEventType {
    INITIATE_REQUESTED,   // we asked the gateway to start a payment
    INITIATE_RESPONDED,   // the gateway answered (gateway order id, checkout URL)
    CALLBACK_RECEIVED,    // the gateway redirected the customer back to us
    WEBHOOK_RECEIVED,     // the gateway notified us server-to-server
    STATUS_VERIFIED,      // we asked the gateway for the real status
    LATE_SUCCESS,         // gateway confirmed money was taken after we had marked the attempt FAILED
    DUPLICATE_PAYMENT_DETECTED // attempt succeeded but the order was already paid by another attempt
}
