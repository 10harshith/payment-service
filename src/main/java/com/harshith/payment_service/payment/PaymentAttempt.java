package com.harshith.payment_service.payment;

import com.harshith.payment_service.merchant.Gateway;
import com.harshith.payment_service.order.PaymentOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * One try to pay for an order. An order can have many attempts
 * (card fails, customer retries with another method).
 * Mapped to the "payment_attempt" table.
 */
@Entity
@Table(name = "payment_attempt")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA
public class PaymentAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "public_id", nullable = false, length = 36, unique = true, updatable = false)
    private UUID publicId;

    // Named paymentOrder, not order: ORDER is a reserved word in JPQL queries.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    private PaymentOrder paymentOrder;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "gateway", nullable = false, length = 20, updatable = false)
    private Gateway gateway;

    /** Id the gateway gives this payment. Null until the gateway has answered. */
    @Column(name = "gateway_order_id", length = 100)
    private String gatewayOrderId;

    /** Amount we asked the gateway to charge, to cross-check what it reports back. */
    @Column(name = "amount_minor", nullable = false, updatable = false)
    private long amountMinor;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private PaymentAttemptStatus status = PaymentAttemptStatus.INITIATED;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public PaymentAttempt(PaymentOrder paymentOrder, Gateway gateway) {
        this.publicId = UUID.randomUUID();
        this.paymentOrder = paymentOrder;
        this.gateway = gateway;
        this.amountMinor = paymentOrder.getAmountMinor(); // always charge exactly the order amount
    }

    /** Called once, when the gateway answers our initiate request. */
    public void assignGatewayOrderId(String gatewayOrderId) {
        if (this.gatewayOrderId != null) {
            throw new IllegalStateException("Gateway order id already assigned for attempt " + publicId);
        }
        this.gatewayOrderId = gatewayOrderId;
    }

    public void markSuccess() {
        requireInitiated();
        this.status = PaymentAttemptStatus.SUCCESS;
    }

    public void markFailed(String reason) {
        requireInitiated();
        this.status = PaymentAttemptStatus.FAILED;
        this.failureReason = reason;
    }

    /**
     * Late success: we marked this attempt FAILED, but the gateway later confirmed
     * the money was taken. The money is real, so the attempt becomes SUCCESS.
     * This is the only transition out of FAILED, and it is a separate method on
     * purpose, so the special case is visible wherever it is used.
     */
    public void markLateSuccess() {
        if (status != PaymentAttemptStatus.FAILED) {
            throw new IllegalStateException(
                    "Late success only applies to a FAILED attempt; attempt " + publicId + " is " + status);
        }
        this.status = PaymentAttemptStatus.SUCCESS;
    }

    /** Normal rule: only an INITIATED attempt gets its result. SUCCESS never changes. */
    private void requireInitiated() {
        if (status != PaymentAttemptStatus.INITIATED) {
            throw new IllegalStateException("Attempt " + publicId + " is already " + status);
        }
    }
}
