package com.swiftpay.common.events;

import java.time.Instant;

public record PaymentResultEvent(
        String transactionId,
        String status,
        String reason,
        Instant timestamp
) {}