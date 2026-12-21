package com.harshith.payment_service.gateway;

import com.harshith.payment_service.merchant.Gateway;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the right gateway implementation for a Gateway value.
 *
 * Spring passes in every class that implements PaymentGateway. Adding
 * MockGatewayB later means writing that one class: it shows up here
 * automatically, with no if/else or switch to update.
 */
@Component
public class PaymentGatewayRegistry {

    private final Map<Gateway, PaymentGateway> gateways = new EnumMap<>(Gateway.class);

    public PaymentGatewayRegistry(List<PaymentGateway> implementations) {
        for (PaymentGateway gateway : implementations) {
            PaymentGateway previous = gateways.put(gateway.name(), gateway);
            if (previous != null) {
                throw new IllegalStateException("Two implementations for gateway " + gateway.name());
            }
        }
    }

    public PaymentGateway get(Gateway gateway) {
        PaymentGateway implementation = gateways.get(gateway);
        if (implementation == null) {
            throw new IllegalArgumentException("No implementation for gateway " + gateway);
        }
        return implementation;
    }
}
