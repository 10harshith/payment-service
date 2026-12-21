package com.harshith.payment_service.gateway;

import com.harshith.payment_service.merchant.Gateway;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A fake gateway that lives inside our app, so we can build and test the
 * payment flow without a real gateway account.
 *
 * Happy path only for now: a payment starts as PENDING, and simulatePayment()
 * plays the part of the customer paying. Failure modes (lost callbacks,
 * duplicates, delays) get added in Week 4.
 */
@Component
public class MockGatewayA implements PaymentGateway {

    /** The payments this fake gateway knows about. In-memory: lost on restart, fine for a mock. */
    private final Map<String, MockPayment> payments = new ConcurrentHashMap<>();

    @Override
    public Gateway name() {
        return Gateway.MOCK_A;
    }

    @Override
    public GatewayInitiateResponse initiate(GatewayInitiateRequest request) {
        String gatewayOrderId = "mocka_" + UUID.randomUUID();
        payments.put(gatewayOrderId, new MockPayment(request.amountMinor(), GatewayPaymentStatus.PENDING, null));

        String checkoutUrl = "http://localhost:8080/mock-gateway-a/checkout/" + gatewayOrderId;
        return new GatewayInitiateResponse(gatewayOrderId, checkoutUrl);
    }

    @Override
    public GatewayStatusResponse checkStatus(String gatewayOrderId) {
        MockPayment payment = payments.get(gatewayOrderId);
        if (payment == null) {
            throw new IllegalArgumentException("Mock Gateway A has no payment " + gatewayOrderId);
        }
        return new GatewayStatusResponse(gatewayOrderId, payment.status(), payment.amountMinor(), payment.failureReason());
    }

    /** Pretend the customer finished paying on the checkout page. */
    public void simulatePayment(String gatewayOrderId, boolean success) {
        payments.computeIfPresent(gatewayOrderId, (id, p) -> success
                ? new MockPayment(p.amountMinor(), GatewayPaymentStatus.SUCCESS, null)
                : new MockPayment(p.amountMinor(), GatewayPaymentStatus.FAILED, "card declined"));
    }

    private record MockPayment(long amountMinor, GatewayPaymentStatus status, String failureReason) {}
}
