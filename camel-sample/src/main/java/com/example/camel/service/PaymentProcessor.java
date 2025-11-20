package com.example.camel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 決済処理サービス
 */
@Component("paymentProcessor")
public class PaymentProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentProcessor.class);
    private final Random random = new Random();
    
    public Map<String, Object> processPayment() {
        String paymentId = "PAY-" + System.currentTimeMillis();
        double amount = 100 + random.nextDouble() * 900;
        
        Map<String, Object> payment = new HashMap<>();
        payment.put("paymentId", paymentId);
        payment.put("amount", amount);
        payment.put("status", "PROCESSED");
        
        logger.debug("Payment processed: {} - Amount: {}", paymentId, amount);
        
        return payment;
    }
}

