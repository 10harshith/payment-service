package com.harshith.payment_service.merchant;

/**
 * Payment providers a merchant can route payments through.
 * Two mock gateways for v1, to prove the adapter design works for more than one.
 * Real sandbox gateways get added here later.
 * Stored by name in VARCHAR(20) columns, so keep names at 20 chars or fewer.
 */
public enum Gateway {
    MOCK_A,
    MOCK_B
}
