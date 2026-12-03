package com.example.test.entitlement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EntitlementGrantRepository
        extends JpaRepository<EntitlementGrant, Long> {

    @Query("""
        SELECT g FROM EntitlementGrant g
        WHERE g.paymentId = :paymentId
        AND g.action = :action
    """)
    Optional<EntitlementGrant> findByPaymentIdAndAction(
            @Param("paymentId") String paymentId,
            @Param("action") EntitlementAction action
    );
}
