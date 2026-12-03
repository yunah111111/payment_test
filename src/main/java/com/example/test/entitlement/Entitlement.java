package com.example.test.entitlement;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "entitlements")
public class Entitlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long testUserId;

    @Column(nullable = false, unique = true)
    private String paymentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntitlementStatus status;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    protected Entitlement() {}

    public Entitlement(Long testUserId, String paymentId) {
        this.testUserId = testUserId;
        this.paymentId = paymentId;
        this.status = EntitlementStatus.ACTIVE;
        this.startedAt = LocalDateTime.now();
        this.expiresAt = startedAt.plusDays(30);
    }

    public void revoke() {
        this.status = EntitlementStatus.REVOKED;
    }

    public Long getId() {
        return id;
    }

    public Long getTestUserId() {
        return testUserId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public EntitlementStatus getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
}
