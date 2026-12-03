package com.example.test.payment.provider;

import com.example.test.payment.PaymentProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TossPaymentProvider implements PaymentProvider {

    @Value("${portone.channel.toss}")
    private String channelKey;

    @Override
    public String getProviderName() {
        return "TOSS";
    }

    @Override
    public String getChannelKey() {
        return channelKey;
    }
}
