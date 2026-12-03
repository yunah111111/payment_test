package com.example.test.payment.refund;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "refund_requests",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_refund_request_key",
                        columnNames = "requestKey"
                )
        }
)
public class RefundRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String paymentId;

    @Column(nullable = false)
    private String requestKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RefundStatus status;

    private String reason;

    private LocalDateTime createdAt;

    protected RefundRequest() {}

    public RefundRequest(String paymentId, String requestKey,
                         String reason) {
        this.paymentId = paymentId;
        this.requestKey = requestKey;
        this.reason = reason;
        this.status = RefundStatus.REQUESTED;
        this.createdAt = LocalDateTime.now();
    }

    public void changeStatus(RefundStatus status) {
        this.status = status;
    }

    public Long getId() { return id; }
    public String getPaymentId() { return paymentId; }
    public String getRequestKey() { return requestKey; }
    public RefundStatus getStatus() { return status; }
    public String getReason() { return reason; }
}
