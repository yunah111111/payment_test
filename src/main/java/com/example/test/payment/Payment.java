package com.example.test.payment;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String paymentId;

    @Column(nullable = false)
    private Long testUserId;

    @Column(nullable = false)
    private String orderName;

    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false)
    private String provider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    protected Payment() {}

    public Payment(String paymentId, Long testUserId,
                   String orderName, Long amount, String provider) {
        this.paymentId = paymentId;
        this.testUserId = testUserId;
        this.orderName = orderName;
        this.amount = amount;
        this.provider = provider;
        this.status = PaymentStatus.READY;
        this.createdAt = LocalDateTime.now();
    }

    public void complete() {
        this.status = PaymentStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    public void changeStatus(PaymentStatus status) {
        this.status = status;
    }

    public Long getId() { return id; }
    public String getPaymentId() { return paymentId; }
    public Long getTestUserId() { return testUserId; }
    public String getOrderName() { return orderName; }
    public Long getAmount() { return amount; }
    public String getProvider() { return provider; }
    public PaymentStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
