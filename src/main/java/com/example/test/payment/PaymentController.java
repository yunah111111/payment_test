
package com.example.test.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class PaymentController {

    private final PortOnePaymentService portOnePaymentService;


}
