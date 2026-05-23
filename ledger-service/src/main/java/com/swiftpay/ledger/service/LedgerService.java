package com.swiftpay.ledger.service;

import com.swiftpay.common.events.PaymentInitiatedEvent;
import com.swiftpay.ledger.entity.Account;
import com.swiftpay.ledger.entity.Payment;
import com.swiftpay.ledger.repository.AccountRepository;
import com.swiftpay.ledger.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class LedgerService {

    private final AccountRepository accountRepository;
    private final PaymentRepository paymentRepository;

    public LedgerService(AccountRepository accountRepository,
                         PaymentRepository paymentRepository) {
        this.accountRepository = accountRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public void process(PaymentInitiatedEvent event) {

        System.out.println("Processing transaction: " + event.transactionId());

        Account sender = accountRepository.findById(String.valueOf(event.senderId()))
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        Account receiver = accountRepository.findById(String.valueOf(event.receiverId()))
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        if (sender.getBalance().compareTo(event.amount()) < 0) {
            paymentRepository.save(new Payment(
                    event.transactionId(),
                    event.senderId(),
                    event.receiverId(),
                    event.amount(),
                    event.currency(),
                    "FAILED"
            ));
            throw new RuntimeException("Insufficient funds");
        }

        // debit
        sender.setBalance(sender.getBalance().subtract(event.amount()));

        // credit
        receiver.setBalance(receiver.getBalance().add(event.amount()));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        paymentRepository.save(new Payment(
                event.transactionId(),
                event.senderId(),
                event.receiverId(),
                event.amount(),
                event.currency(),
                "SUCCESS"
        ));
    }
}