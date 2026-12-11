package com.harshith.payment_service.order;

import com.harshith.payment_service.merchant.Merchant;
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
 * A merchant's request to collect a payment. Mapped to the "orders" table.
 * Named PaymentOrder rather than Order because ORDER is a reserved word in JPQL.
 */
@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id exposed in the API; the numeric id stays internal. Stored as CHAR(36). */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "public_id", nullable = false, length = 36, unique = true, updatable = false)
    private UUID publicId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false, updatable = false)
    private Merchant merchant;

    @Column(name = "merchant_order_ref", nullable = false, length = 100, updatable = false)
    private String merchantOrderRef;

    /** Amount in the currency's smallest unit (paise, cents). */
    @Column(name = "amount_minor", nullable = false, updatable = false)
    private long amountMinor;

    /** ISO 4217 code, e.g. INR. CHAR(3), so the JDBC type must be CHAR for validation. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "currency", nullable = false, length = 3, updatable = false)
    private String currency;

    // See Merchant.defaultGateway for why @JdbcTypeCode is needed.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private OrderStatus status = OrderStatus.CREATED;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public PaymentOrder(Merchant merchant, String merchantOrderRef, long amountMinor,
                        String currency, LocalDateTime expiresAt) {
        if (amountMinor <= 0) {
            throw new IllegalArgumentException("amountMinor must be positive");
        }
        this.publicId = UUID.randomUUID();
        this.merchant = merchant;
        this.merchantOrderRef = merchantOrderRef;
        this.amountMinor = amountMinor;
        this.currency = currency;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired(LocalDateTime now) {
        return now.isAfter(expiresAt);
    }

    /** Status transitions are kept simple for now; lifecycle rules come later. */
    public void changeStatus(OrderStatus newStatus) {
        this.status = newStatus;
    }

    public long getAmountMinor() {
        return 0;
    }
}
