package com.example.test.payment;

public record PaymentPrepareResponse(
        String paymentId,
        String storeId,
        String channelKey,
        String orderName,
        Long amount,
        String provider
) {}
