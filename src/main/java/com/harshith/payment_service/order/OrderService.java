package com.harshith.payment_service.order;

import com.harshith.payment_service.merchant.Merchant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class OrderService {

    private static final int ORDER_VALIDITY_DAYS = 30;

    private final PaymentOrderRepository orderRepository;
    private final Clock clock;

    public OrderService(PaymentOrderRepository orderRepository, Clock clock) {
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    public PaymentOrder createOrder(Merchant merchant, String merchantOrderRef,
                                    long amountMinor, String currency) {
        String normalizedCurrency = currency.toUpperCase();          // "inr" → "INR"

        // Version 2: a retry arriving later → return the existing order
        var existing = orderRepository
                .findByMerchantIdAndMerchantOrderRef(merchant.getId(), merchantOrderRef);
        if (existing.isPresent()) {
            return ensureSameDetails(existing.get(), amountMinor, normalizedCurrency);  // Change 2
        }

        PaymentOrder order = new PaymentOrder(merchant, merchantOrderRef, amountMinor,
                normalizedCurrency, LocalDateTime.now(clock).plusDays(ORDER_VALIDITY_DAYS)); // Change 3

        try {
            return orderRepository.saveAndFlush(order);               // Change 1
        } catch (DataIntegrityViolationException e) {
            // Version 3: an identical request inserted it at the same moment
            PaymentOrder winner = orderRepository
                    .findByMerchantIdAndMerchantOrderRef(merchant.getId(), merchantOrderRef)
                    .orElseThrow(() -> e);
            return ensureSameDetails(winner, amountMinor, normalizedCurrency);
        }
    }

    private PaymentOrder ensureSameDetails(PaymentOrder order, long amountMinor, String currency) {
        if (order.getAmountMinor() != amountMinor || !order.getCurrency().equals(currency)) {
            throw new OrderConflictException(order.getMerchantOrderRef());
        }
        return order;
    }
}