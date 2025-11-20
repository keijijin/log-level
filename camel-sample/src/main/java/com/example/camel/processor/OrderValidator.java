package com.example.camel.processor;

import com.example.camel.model.Order;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 注文バリデーションプロセッサー
 */
@Component("orderValidator")
public class OrderValidator implements Processor {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderValidator.class);
    
    @Override
    public void process(Exchange exchange) throws Exception {
        Order order = exchange.getIn().getBody(Order.class);
        
        logger.debug("Validating order: {}", order.getOrderId());
        
        // バリデーションチェック
        if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
            logger.error("Order validation failed: Order ID is missing");
            throw new IllegalArgumentException("Order ID is required");
        }
        
        if (order.getAmount() <= 0) {
            logger.error("Order validation failed: Invalid amount {} for order {}", 
                       order.getAmount(), order.getOrderId());
            throw new IllegalArgumentException("Order amount must be positive");
        }
        
        if (order.getQuantity() <= 0) {
            logger.error("Order validation failed: Invalid quantity {} for order {}", 
                       order.getQuantity(), order.getOrderId());
            throw new IllegalArgumentException("Order quantity must be positive");
        }
        
        logger.debug("Order validation passed: {}", order.getOrderId());
    }
}

