package com.example.test.payment;

import com.example.test.payment.provider.KakaoPaymentProvider;
import com.example.test.payment.provider.TossPaymentProvider;
import com.example.test.entitlement.EntitlementService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.Map;

@Service
public class PaymentService {

    // 기술 검증용 사용자 ID 고정
    private static final Long TEST_USER_ID = 1L;

    private final PaymentRepository paymentRepository;
    private final PortOneClient portOneClient;
    private final TossPaymentProvider tossProvider;
    private final KakaoPaymentProvider kakaoProvider;
    private final EntitlementService entitlementService;

    @Value("${portone.store-id}")
    private String storeId;

    public PaymentService(
            PaymentRepository paymentRepository,
            PortOneClient portOneClient,
            TossPaymentProvider tossProvider,
            KakaoPaymentProvider kakaoProvider,
            EntitlementService entitlementService
    ) {
        this.paymentRepository = paymentRepository;
        this.portOneClient = portOneClient;
        this.tossProvider = tossProvider;
        this.kakaoProvider = kakaoProvider;
        this.entitlementService = entitlementService;
    }

    // 결제 준비
    @Transactional
    public PaymentPrepareResponse prepare(PaymentPrepareRequest request) {

        if (request.amount() == null || request.amount() <= 0) {
            throw new IllegalArgumentException("결제 금액이 올바르지 않습니다.");
        }

        PaymentProvider provider = getProvider(request.provider());

        String paymentId = "payment-" + UUID.randomUUID();

        Payment payment = new Payment(
                paymentId,
                TEST_USER_ID,
                request.orderName(),
                request.amount(),
                provider.getProviderName()
        );

        paymentRepository.save(payment);

        return new PaymentPrepareResponse(
                paymentId,
                storeId,
                provider.getChannelKey(),
                request.orderName(),
                request.amount(),
                provider.getProviderName()
        );
    }

    // 결제 승인 검증
    @Transactional
    public void complete(PaymentCompleteRequest request) {

        Payment payment = paymentRepository
                .findByPaymentId(request.paymentId())
                .orElseThrow(() ->
                        new IllegalArgumentException("결제 정보가 없습니다."));

        // 이미 지급된 결제는 재처리하지 않음
        if (payment.getStatus() == PaymentStatus.PAID) {
            return;
        }

        if (payment.getStatus() != PaymentStatus.READY
                && payment.getStatus() != PaymentStatus.PROCESSING) {
            throw new IllegalStateException("승인할 수 없는 결제 상태입니다.");
        }

        // 결제 데이터의 사용자 ID 검증
        if (!TEST_USER_ID.equals(payment.getTestUserId())) {
            throw new IllegalStateException("검증용 사용자 ID가 올바르지 않습니다.");
        }

        payment.changeStatus(PaymentStatus.PROCESSING);

        Map result = portOneClient.getPayment(payment.getPaymentId());

        String status = String.valueOf(result.get("status"));

        Object amountObject = result.get("amount");

        if (!(amountObject instanceof Map<?, ?> amountMap)) {
            throw new IllegalStateException("결제 금액 정보가 없습니다.");
        }

        Object totalObject = amountMap.get("total");

        if (!"PAID".equals(status)) {
            payment.changeStatus(PaymentStatus.FAILED);
            throw new IllegalStateException("결제가 승인되지 않았습니다.");
        }

        if (!(totalObject instanceof Number total)
                || total.longValue() != payment.getAmount()) {
            throw new IllegalStateException("결제 금액이 일치하지 않습니다.");
        }

        payment.complete();

        // 1번 사용자에게 30일 이용권 지급
        entitlementService.grant(
                TEST_USER_ID,
                payment.getPaymentId()
        );
    }

    private PaymentProvider getProvider(String provider) {

        if (provider == null) {
            throw new IllegalArgumentException("결제사를 선택해 주세요.");
        }

        return switch (provider.toUpperCase()) {
            case "TOSS" -> tossProvider;
            case "KAKAO" -> kakaoProvider;
            default -> throw new IllegalArgumentException(
                    "지원하지 않는 결제사입니다."
            );
        };
    }
}
