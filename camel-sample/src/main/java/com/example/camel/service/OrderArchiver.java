package com.example.camel.service;

import com.example.camel.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 注文アーカイブサービス
 */
@Component("orderArchiver")
public class OrderArchiver {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderArchiver.class);
    
    public void archive(Order order) {
        logger.info("Archiving order: {} - Status: {}", order.getOrderId(), order.getStatus());
        
        // アーカイブ処理（実際のDBへの保存などをシミュレート）
        logger.debug("Order archived successfully: {}", order.getOrderId());
    }
}

