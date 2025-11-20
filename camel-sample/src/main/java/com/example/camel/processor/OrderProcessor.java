package com.example.camel.processor;

import com.example.camel.model.Order;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * 注文処理プロセッサー
 * エラーシミュレーションを含む
 */
@Component("orderProcessor")
public class OrderProcessor implements Processor {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderProcessor.class);
    private final Random random = new Random();
    
    @Value("${app.order.simulate-error-rate:0.2}")
    private double errorRate;
    
    @Override
    public void process(Exchange exchange) throws Exception {
        Order order = exchange.getIn().getBody(Order.class);
        
        logger.debug("Processing order: {}", order.getOrderId());
        
        // エラーシミュレーション（確実に動作するように改善）
        double errorCheck = random.nextDouble();
        logger.trace("Error check value: {} (threshold: {})", errorCheck, errorRate);
        
        if (errorCheck < errorRate) {
            order.setStatus(Order.OrderStatus.FAILED);
            
            // さまざまなエラーパターンをシミュレート
            int errorType = random.nextInt(4);
            logger.debug("Simulating error type: {}", errorType);
            
            switch (errorType) {
                case 0:
                    // データベース接続エラー
                    logger.error("Database connection timeout while processing order: {}", order.getOrderId());
                    throw new RuntimeException("Database connection timeout");
                    
                case 1:
                    // 在庫不足エラー
                    logger.error("Insufficient stock for order: {} - Product: {}", 
                               order.getOrderId(), order.getProductName());
                    throw new IllegalStateException("Insufficient stock for product: " + order.getProductName());
                    
                case 2:
                    // 決済エラー
                    logger.error("Payment processing failed for order: {} - Amount: {}", 
                               order.getOrderId(), order.getAmount());
                    throw new RuntimeException("Payment gateway error: Transaction declined");
                    
                default:
                    // 一時的なネットワークエラー（リトライ可能）
                    logger.warn("Temporary network error for order: {} - Will retry", order.getOrderId());
                    throw new RuntimeException("Temporary network error: Connection timeout");
            }
        }
        
        // 正常処理
        order.setStatus(Order.OrderStatus.COMPLETED);
        logger.info("Order processed successfully: {} - Customer: {} - Amount: {}", 
                   order.getOrderId(), order.getCustomerId(), order.getAmount());
        
        exchange.getIn().setBody(order);
    }
    
    private boolean shouldSimulateError() {
        return random.nextDouble() < errorRate;
    }
}

