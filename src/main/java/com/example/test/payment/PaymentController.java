package com.example.test.payment;

import com.example.test.payment.refund.RefundService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final RefundService refundService;

    public PaymentController(
            PaymentService paymentService,
            RefundService refundService
    ) {
        this.paymentService = paymentService;
        this.refundService = refundService;
    }

    // 결제 준비
    @PostMapping("/prepare")
    public ResponseEntity<PaymentPrepareResponse> prepare(
            @RequestBody PaymentPrepareRequest request
    ) {
        return ResponseEntity.ok(paymentService.prepare(request));
    }

    // 결제 완료 검증
    @PostMapping("/complete")
    public ResponseEntity<String> complete(
            @RequestBody PaymentCompleteRequest request
    ) {
        paymentService.complete(request);
        return ResponseEntity.ok("결제가 완료되었습니다.");
    }

    // 전액 환불
    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<String> refund(
            @PathVariable String paymentId,
            @RequestHeader("Idempotency-Key") String requestKey,
            @RequestParam(defaultValue = "사용자 요청") String reason
    ) {
        refundService.refund(paymentId, requestKey, reason);
        return ResponseEntity.ok("환불 처리가 완료되었습니다.");
    }
}
