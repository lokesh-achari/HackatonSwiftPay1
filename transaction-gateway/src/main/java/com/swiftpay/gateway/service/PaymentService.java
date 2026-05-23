package com.swiftpay.gateway.service;

import com.swiftpay.common.Dto.PaymentRequest;
import com.swiftpay.common.events.PaymentInitiatedEvent;
import com.swiftpay.gateway.entity.Payment;
import com.swiftpay.gateway.repository.PaymentRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class PaymentService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisTemplate<String, String> redisTemplate;
    private final PaymentRepository repo;

    public PaymentService(KafkaTemplate<String, Object> kafkaTemplate,
                          RedisTemplate<String, String> redisTemplate,
                          PaymentRepository repo) {
        this.kafkaTemplate = kafkaTemplate;
        this.redisTemplate = redisTemplate;
        this.repo = repo;
    }

    public String process(PaymentRequest req) {

        String key = "tx:" + req.transactionId();

        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            return "Duplicate transaction";
        }

        redisTemplate.opsForValue().set(key, "done", Duration.ofHours(24));

        Payment payment = new Payment();
        payment.setTransactionId(req.transactionId());
        payment.setSenderId(req.senderId());
        payment.setReceiverId(req.receiverId());
        payment.setAmount(req.amount());
        payment.setCurrency(req.currency());
        payment.setStatus("PENDING");

        repo.save(payment);

        kafkaTemplate.send("payment-initiated",
                new PaymentInitiatedEvent(
                        req.transactionId(),
                        req.senderId(),
                        req.receiverId(),
                        req.amount(),
                        req.currency(),
                        Instant.now()
                ));

        return "Payment initiated";
    }
}