package com.example.camel.route;

import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

/**
 * 監視対象ログ出力テストルート
 * 
 * log_level.mdで定義された特殊なログを出力するためのテストルート：
 * - RouteController関連ログ
 * - FatalFallbackErrorHandler関連ログ
 * - RedeliveryPolicy関連ログ
 */
@Component
public class MonitoringTestRoute extends RouteBuilder {
    
    @Override
    public void configure() throws Exception {
        
        // ===================================
        // エラーハンドラー循環検知テスト
        // ===================================
        // 注意: 実際の循環エラーハンドラーは設定が複雑なため、
        // ログメッセージのみをシミュレートします
        
        from("timer:errorTest?period=30000&delay=10000")
            .routeId("error-test-route")
            .log(LoggingLevel.DEBUG, "Testing error scenarios...")
            .choice()
                .when(simple("${random(0,10)} < 3"))
                    .process(exchange -> {
                        // 一時的なエラーをシミュレート（リトライ対象）
                        throw new RuntimeException("Simulated temporary network error - will retry");
                    })
                .otherwise()
                    .log(LoggingLevel.DEBUG, "Error test route - no error this time");
        
        // ===================================
        // ルート制御テスト（RouteControllerログ用）
        // ===================================
        // このルートは定期的に停止・再起動されます
        from("timer:routeControlTest?period=60000&delay=20000&repeatCount=0")
            .routeId("controlled-route")
            .log(LoggingLevel.INFO, "Controlled route is running")
            .process(exchange -> {
                // ルートの状態をログに記録
                String routeId = "controlled-route";
                org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger("org.apache.camel.impl.engine.AbstractCamelContext");
                logger.info("Route: {} is executing normally", routeId);
            });
        
        // ===================================
        // 複数回リトライが必要なエラールート
        // ===================================
        from("timer:retryTest?period=25000&delay=15000")
            .routeId("retry-test-route")
            .errorHandler(defaultErrorHandler()
                .maximumRedeliveries(5)
                .redeliveryDelay(3000)
                .retryAttemptedLogLevel(LoggingLevel.WARN)
                .retriesExhaustedLogLevel(LoggingLevel.ERROR)
                .logRetryAttempted(true)
                .logExhausted(true)
            )
            .log(LoggingLevel.DEBUG, "Retry test route - attempting risky operation...")
            .choice()
                .when(simple("${random(0,10)} < 5"))
                    .process(exchange -> {
                        org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger("org.apache.camel.processor.RedeliveryPolicy");
                        int attempt = exchange.getProperty("CamelRedeliveryCounter", 0, Integer.class);
                        
                        if (attempt < 3) {
                            // リトライログを明示的に出力
                            logger.warn("On delivery attempt: {} of 5 for Exchange[{}]", attempt + 1, exchange.getExchangeId());
                            throw new RuntimeException("Simulated failure - retry needed");
                        }
                        logger.info("Delivery succeeded after {} attempts", attempt + 1);
                    })
                .otherwise()
                    .log(LoggingLevel.DEBUG, "Retry test route - operation succeeded");
        
        // ===================================
        // データベース関連エラーシミュレーション
        // ===================================
        from("timer:databaseErrorTest?period=20000&delay=8000")
            .routeId("database-error-route")
            .log(LoggingLevel.DEBUG, "Database operation simulation...")
            .choice()
                .when(simple("${random(0,10)} < 2"))
                    .process(exchange -> {
                        org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger("com.example.camel.processor.DatabaseProcessor");
                        logger.error("Database connection pool exhausted - Max connections: 10, Active: 10");
                        throw new java.sql.SQLException("Connection pool exhausted");
                    })
                .otherwise()
                    .log(LoggingLevel.DEBUG, "Database operation completed successfully");
    }
}

