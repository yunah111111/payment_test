package com.example.test.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class PortOneClient {

    private final RestClient restClient;

    public PortOneClient(
            @Value("${portone.api-secret}") String apiSecret
    ) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.portone.io")
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "PortOne " + apiSecret
                )
                .defaultHeader(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();
    }

    // 결제 정보 조회
    public Map getPayment(String paymentId) {
        return restClient.get()
                .uri("/payments/{paymentId}", paymentId)
                .retrieve()
                .body(Map.class);
    }

    // 전액 환불
    public Map cancelPayment(
            String paymentId,
            String reason,
            String requestKey
    ) {
        return restClient.post()
                .uri("/payments/{paymentId}/cancel", paymentId)
                .header(
                        "Idempotency-Key",
                        "\"" + requestKey + "\""
                )
                .body(Map.of("reason", reason))
                .retrieve()
                .body(Map.class);
    }
}
