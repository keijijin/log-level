package com.example.camel.route;

import com.example.camel.model.Order;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * 注文処理ルート
 * 
 * このルートは以下の監視対象ログを出力します：
 * - Route started/stopped (INFO - 監視対象)
 * - RedeliveryPolicy (WARN - 静観対象)
 * - ErrorHandler (ERROR - 監視対象)
 */
@Component
public class OrderProcessingRoute extends RouteBuilder {
    
    @Override
    public void configure() throws Exception {
        
        // ===================================
        // グローバルエラーハンドラー設定
        // ===================================
        errorHandler(defaultErrorHandler()
            .maximumRedeliveries(3)
            .redeliveryDelay(2000)
            .retryAttemptedLogLevel(LoggingLevel.WARN)
            .retriesExhaustedLogLevel(LoggingLevel.ERROR)
            .logRetryAttempted(true)
            .logExhausted(true)
            .logHandled(false)
        );
        
        // ===================================
        // メインルート：注文処理
        // ===================================
        from("timer:orderGenerator?period=5000&delay=3000")
            .routeId("order-processing-route")
            .log(LoggingLevel.DEBUG, "Generating new order...")
            .bean("orderGenerator", "generateOrder")
            .to("direct:processOrder");
        
        // 注文処理パイプライン
        from("direct:processOrder")
            .routeId("order-pipeline-route")
            .log(LoggingLevel.INFO, "Received order: ${body.orderId}")
            
            // バリデーション
            .to("bean:orderValidator")
            .log(LoggingLevel.DEBUG, "Order validated: ${body.orderId}")
            
            // 処理
            .to("bean:orderProcessor")
            
            // 非同期キューへ送信（JMS代替にSEDAを使用）
            .to("seda:processed-orders")
            .log(LoggingLevel.INFO, "Order sent to queue: ${body.orderId}");
        
        // ===================================
        // サブルート：決済処理
        // ===================================
        from("timer:paymentGenerator?period=8000&delay=5000")
            .routeId("payment-route")
            .log(LoggingLevel.DEBUG, "Generating payment transaction...")
            .bean("paymentProcessor", "processPayment")
            .to("seda:payments");
        
        // ===================================
        // SEDA コンシューマールート（JMS代替）
        // ===================================
        from("seda:processed-orders?concurrentConsumers=2")
            .routeId("order-consumer-route")
            .log(LoggingLevel.INFO, "Consuming processed order: ${body.orderId}")
            .to("bean:orderArchiver");
        
        from("seda:payments?concurrentConsumers=1")
            .routeId("payment-consumer-route")
            .log(LoggingLevel.DEBUG, "Consuming payment: ${body.paymentId}");
    }
}

