package com.example.test.payment.refund;

import com.example.test.payment.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefundService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final PortOneClient portOneClient;

    public RefundService(
            PaymentRepository paymentRepository,
            RefundRepository refundRepository,
            PortOneClient portOneClient
    ) {
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.portOneClient = portOneClient;
    }

    @Transactional
    public void refund(
            String paymentId,
            String requestKey,
            String reason
    ) {
        Payment payment = paymentRepository
                .findByPaymentId(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("결제 정보가 없습니다."));

        RefundRequest refund = refundRepository
                .findByRequestKey(requestKey)
                .orElse(null);

        // 같은 요청 키가 이미 존재하면 새 환불을 만들지 않음
        if (refund != null) {

            if (refund.getStatus() == RefundStatus.SUCCEEDED
                    || refund.getStatus() == RefundStatus.PROCESSING
                    || refund.getStatus() == RefundStatus.UNKNOWN
                    || refund.getStatus() == RefundStatus.REQUESTED) {
                return;
            }

            if (refund.getStatus() == RefundStatus.FAILED) {
                throw new IllegalStateException(
                        "확정 실패한 요청입니다. 새 요청 키를 사용하세요."
                );
            }
        }

        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new IllegalStateException("환불할 수 없는 결제입니다.");
        }

        if (refund == null) {
            refund = new RefundRequest(
                    paymentId,
                    requestKey,
                    reason
            );
            refundRepository.saveAndFlush(refund);
        }

        payment.changeStatus(PaymentStatus.REFUND_PENDING);
        refund.changeStatus(RefundStatus.PROCESSING);

        try {
            portOneClient.cancelPayment(
                    paymentId,
                    reason,
                    requestKey
            );

            refund.changeStatus(RefundStatus.SUCCEEDED);
            payment.changeStatus(PaymentStatus.REFUNDED);

        } catch (org.springframework.web.client.ResourceAccessException e) {

            // 네트워크 오류: 결과 미확정
            refund.changeStatus(RefundStatus.UNKNOWN);
            payment.changeStatus(PaymentStatus.REFUND_UNKNOWN);

        } catch (org.springframework.web.client.HttpClientErrorException e) {

            // HTTP 오류는 응답 내용을 확인하여
            // 확정 실패인지 기존 요청 처리 중인지 구분해야 함
            refund.changeStatus(RefundStatus.UNKNOWN);
            payment.changeStatus(PaymentStatus.REFUND_UNKNOWN);
        }
    }
}
