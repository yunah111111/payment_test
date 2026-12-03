package com.example.test.payment.provider;

import com.example.test.payment.PaymentProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class KakaoPaymentProvider implements PaymentProvider {

    @Value("${portone.channel.kakao}")
    private String channelKey;

    @Override
    public String getProviderName() {
        return "KAKAO";
    }

    @Override
    public String getChannelKey() {
        return channelKey;
    }
}
