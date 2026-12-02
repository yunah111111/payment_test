package com.example.test.payment;

import lombok.Data;

public class PaymentProvider {

    // 1단계 : 결제 건 생성 요청 {amount : 5000}
    @Data
    public static class PrepareDto {
        private Integer amount;

        public void validate() {
            if (amount == null || amount < 1000) {
                throw new IllegalArgumentException("최소 충전 금액은 1,000 포인트입니다");
            }
            if (amount > 100000) {
                throw new IllegalArgumentException("최대 충전 금액은 100,000 포인트입니다");
            }
        }
    }
}
