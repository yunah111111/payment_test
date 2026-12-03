package com.example.test.payment;

public record PaymentPrepareRequest(
        String orderName,
        Long amount,
        String provider
) {}
