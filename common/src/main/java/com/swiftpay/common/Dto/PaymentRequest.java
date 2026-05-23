package com.swiftpay.common.Dto;

import java.math.BigDecimal;

public record PaymentRequest(
        String transactionId,
        String senderId,
        String receiverId,
        BigDecimal amount,
        String currency
) {}