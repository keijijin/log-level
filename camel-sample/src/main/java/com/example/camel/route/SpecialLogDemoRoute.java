package com.example.camel.route;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.spi.SupervisingRouteController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 特殊なログを出力するためのデモルート
 * 
 * log_level.mdで定義された以下の特殊ログを出力：
 * - RouteController のルート再起動ログ (WARN - 監視対象)
 * - FatalFallbackErrorHandler の循環エラー検知ログ (WARN - 監視対象)
 */
@Component
public class SpecialLogDemoRoute extends RouteBuilder {
    
    private static final Logger logger = LoggerFactory.getLogger(SpecialLogDemoRoute.class);
    
    @Override
    public void configure() throws Exception {
        
        // ===================================
        // 例外ハンドリング設定（ルート定義の前に配置必須）
        // ===================================
        onException(IllegalStateException.class)
            .maximumRedeliveries(3)
            .redeliveryDelay(1000)
            .retryAttemptedLogLevel(LoggingLevel.WARN)
            .retriesExhaustedLogLevel(LoggingLevel.ERROR)
            .logRetryAttempted(true)
            .logExhausted(true)
            .handled(true)
            .log(LoggingLevel.INFO, "Handling IllegalStateException after retries");
        
        // ===================================
        // RouteController デモルート
        // ===================================
        // 一時的に失敗してRouteControllerが介入する状況をシミュレート
        from("timer:flakyService?period=60000&delay=10000")
            .routeId("flaky-service-route")
            .log(LoggingLevel.DEBUG, "Flaky service route triggered")
            .process(exchange -> {
                // 50%の確率で失敗
                if (Math.random() < 0.5) {
                    logger.warn("Simulating service unavailability - This may trigger RouteController intervention");
                    throw new Exception("Service temporarily unavailable");
                }
                logger.info("Flaky service executed successfully");
            });
        
        // ===================================
        // エラーハンドラー循環検知デモルート
        // ===================================
        // 意図的に複雑なエラーハンドリングを設定してメッセージを表示
        from("timer:complexErrorDemo?period=120000&delay=20000&repeatCount=1")
            .routeId("complex-error-route")
            .log(LoggingLevel.INFO, "Demonstrating complex error handling scenario")
            .process(exchange -> {
                logger.info("Processing complex error scenario...");
                // 実際に循環を起こすのは危険なので、ログメッセージのみ表示
                logger.warn("Note: In production, circular error-handler patterns should be avoided. " +
                           "FatalFallbackErrorHandler would detect such issues.");
            });
        
        // ===================================
        // RedeliveryPolicy デモルート（確実にリトライを発生させる）
        // ===================================        
        from("timer:retryDemo?period=30000&delay=15000")
            .routeId("retry-demo-route")
            .log(LoggingLevel.DEBUG, "Retry demo route triggered")
            .process(exchange -> {
                // 70%の確率でエラー発生（リトライを確実に発生させる）
                if (Math.random() < 0.7) {
                    logger.warn("Triggering retriable error for demonstration");
                    throw new IllegalStateException("Temporary state error - will retry");
                }
                logger.info("Retry demo completed successfully");
            });
        
        // ===================================
        // Message History デモ
        // ===================================
        from("timer:historyDemo?period=45000&delay=25000")
            .routeId("message-history-demo-route")
            .log(LoggingLevel.DEBUG, "Message history demo triggered")
            .to("direct:step1")
            .to("direct:step2")
            .to("direct:step3")
            .log(LoggingLevel.INFO, "Message history demo completed");
        
        from("direct:step1")
            .routeId("history-step1")
            .log(LoggingLevel.DEBUG, "Step 1 processing");
        
        from("direct:step2")
            .routeId("history-step2")
            .log(LoggingLevel.DEBUG, "Step 2 processing")
            .process(exchange -> {
                // 30%の確率でエラー（Message Historyが出力される）
                if (Math.random() < 0.3) {
                    throw new RuntimeException("Error in step 2 - Message History will be logged");
                }
            });
        
        from("direct:step3")
            .routeId("history-step3")
            .log(LoggingLevel.DEBUG, "Step 3 processing");
        
        // ===================================
        // ルート動的起動停止デモ（RouteControllerログ用）
        // ===================================
        from("timer:routeControlDemo?period=90000&delay=30000&repeatCount=2")
            .routeId("route-control-demo")
            .log(LoggingLevel.INFO, "Demonstrating route lifecycle management")
            .process(exchange -> {
                logger.info("Route control demo - simulating route management scenarios");
                logger.info("In production, RouteController logs appear when routes are automatically restarted");
                logger.info("Example: 'Route: xxx is being stopped and restarted due to supervisor policy'");
            });
    }
}

