package com.swiftpay.gateway.controller;

import com.swiftpay.common.Dto.PaymentRequest;
import com.swiftpay.gateway.service.PaymentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public String pay(@RequestBody PaymentRequest req) {
        return service.process(req);
    }
}