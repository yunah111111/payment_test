package com.example.test.entitlement;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntitlementService {

    private final EntitlementRepository entitlementRepository;
    private final EntitlementGrantRepository grantRepository;

    public EntitlementService(
            EntitlementRepository entitlementRepository,
            EntitlementGrantRepository grantRepository
    ) {
        this.entitlementRepository = entitlementRepository;
        this.grantRepository = grantRepository;
    }

    // 30일 이용권 지급
    @Transactional
    public void grant(Long testUserId, String paymentId) {

        // 검증용 사용자 ID는 1번으로 고정
        Long fixedUserId = 1L;

        // 이미 지급 이력이 있으면 중복 지급 방지
        if (grantRepository.findByPaymentIdAndAction(
                paymentId,
                EntitlementAction.GRANT
        ).isPresent()) {
            return;
        }

        // 결제 ID로 기존 이용권 확인
        if (entitlementRepository.findByPaymentId(paymentId).isPresent()) {
            return;
        }

        Entitlement entitlement = new Entitlement(fixedUserId, paymentId);

        entitlementRepository.save(entitlement);

        grantRepository.save(
                new EntitlementGrant(
                        paymentId,
                        EntitlementAction.GRANT
                )
        );
    }

    // 환불 성공 시 이용권 회수
    @Transactional
    public void revoke(String paymentId) {

        // 이미 회수 이력이 있으면 중복 회수 방지
        if (grantRepository.findByPaymentIdAndAction(
                paymentId,
                EntitlementAction.REVOKE
        ).isPresent()) {
            return;
        }

        Entitlement entitlement =
                entitlementRepository.findByPaymentId(paymentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "이용권을 찾을 수 없습니다."
                                ));

        entitlement.revoke();

        grantRepository.save(
                new EntitlementGrant(
                        paymentId,
                        EntitlementAction.REVOKE
                )
        );
    }
}
