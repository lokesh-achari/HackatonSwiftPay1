package com.swiftpay.ledger.repository;

import com.swiftpay.ledger.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, String> {}