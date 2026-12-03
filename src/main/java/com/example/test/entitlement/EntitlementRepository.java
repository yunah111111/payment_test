package com.example.test.entitlement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EntitlementRepository
        extends JpaRepository<Entitlement, Long> {

    // 결제 ID로 이용권 조회
    @Query("""
        SELECT e FROM Entitlement e
        WHERE e.paymentId = :paymentId
    """)
    Optional<Entitlement> findByPaymentId(
            @Param("paymentId") String paymentId
    );

    // 사용자 ID로 이용권 목록 조회
    @Query("""
        SELECT e FROM Entitlement e
        WHERE e.testUserId = :testUserId
    """)
    List<Entitlement> findAllByTestUserId(
            @Param("testUserId") Long testUserId
    );
}
