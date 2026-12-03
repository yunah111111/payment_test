package com.example.test.entitlement;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entitlements")
public class EntitlementController {

    private static final Long TEST_USER_ID = 1L;

    private final EntitlementRepository entitlementRepository;

    public EntitlementController(
            EntitlementRepository entitlementRepository
    ) {
        this.entitlementRepository = entitlementRepository;
    }

    // 사용자 1번의 이용권 전체 조회
    @GetMapping
    public List<Entitlement> findAll() {
        return entitlementRepository.findAllByTestUserId(TEST_USER_ID);
    }

    // 결제 ID로 이용권 조회
    @GetMapping("/{paymentId}")
    public Entitlement findByPaymentId(
            @PathVariable String paymentId
    ) {
        Entitlement entitlement =
                entitlementRepository.findByPaymentId(paymentId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "이용권을 찾을 수 없습니다."
                                ));

        if (!TEST_USER_ID.equals(entitlement.getTestUserId())) {
            throw new IllegalArgumentException(
                    "조회할 수 없는 이용권입니다."
            );
        }

        return entitlement;
    }
}
