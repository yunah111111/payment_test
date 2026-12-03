package com.example.test.entitlement;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "entitlement_grants",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_entitlement_payment_action",
                        columnNames = {"paymentId", "action"}
                )
        }
)
public class EntitlementGrant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String paymentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntitlementAction action;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected EntitlementGrant() {}

    public EntitlementGrant(
            String paymentId,
            EntitlementAction action
    ) {
        this.paymentId = paymentId;
        this.action = action;
        this.createdAt = LocalDateTime.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public EntitlementAction getAction() {
        return action;
    }
}
