package com.harshith.payment_service.payment;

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
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * One thing that happened to a payment attempt. Append-only: rows are
 * inserted and never changed, so the history can be trusted in a dispute.
 * Mapped to the "payment_event" table.
 */
@Entity
@Immutable // Hibernate will never send an UPDATE for this entity
@Table(name = "payment_event")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA
public class PaymentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_attempt_id", nullable = false, updatable = false)
    private PaymentAttempt paymentAttempt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "event_type", nullable = false, length = 64, updatable = false)
    private PaymentEventType eventType;

    /** Exactly what was sent or received, as JSON text. May be null. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_payload", updatable = false)
    private String rawPayload;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PaymentEvent(PaymentAttempt paymentAttempt, PaymentEventType eventType, String rawPayload) {
        this.paymentAttempt = paymentAttempt;
        this.eventType = eventType;
        this.rawPayload = rawPayload;
    }
}
