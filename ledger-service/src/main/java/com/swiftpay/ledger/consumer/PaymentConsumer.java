package com.swiftpay.ledger.consumer;

import com.swiftpay.common.events.PaymentInitiatedEvent;
import com.swiftpay.ledger.service.LedgerService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentConsumer {

    private final LedgerService ledgerService;

    public PaymentConsumer(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @KafkaListener(topics = "payment-initiated", groupId = "ledger-group")
    public void consume(PaymentInitiatedEvent event) {
        ledgerService.process(event);
    }
}