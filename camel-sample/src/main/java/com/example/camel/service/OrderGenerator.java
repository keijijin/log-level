package com.example.camel.service;

import com.example.camel.model.Order;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.UUID;

/**
 * テスト用注文データ生成サービス
 */
@Component("orderGenerator")
public class OrderGenerator {
    
    private final Random random = new Random();
    private final String[] products = {
        "Laptop", "Smartphone", "Tablet", "Headphones", "Monitor", 
        "Keyboard", "Mouse", "Webcam", "Speaker", "Charger"
    };
    
    public Order generateOrder() {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8);
        String customerId = "CUST-" + (1000 + random.nextInt(9000));
        String productName = products[random.nextInt(products.length)];
        int quantity = 1 + random.nextInt(5);
        double amount = (50 + random.nextInt(950)) * quantity;
        
        return new Order(orderId, customerId, productName, quantity, amount);
    }
}

