package com.example.test.payment.refund;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefundRepository
        extends JpaRepository<RefundRequest, Long> {

    @Query("""
        SELECT r FROM RefundRequest r
        WHERE r.requestKey = :requestKey
    """)
    Optional<RefundRequest> findByRequestKey(
            @Param("requestKey") String requestKey);
}
