package com.example.camel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Camel 4 ログレベル監視サンプルアプリケーション
 * 
 * このアプリケーションは、log_level.mdで定義された監視対象ログを
 * 実際に出力するためのサンプルです。
 */
@SpringBootApplication
public class CamelLogSampleApplication {

    public static void main(String[] args) {
        SpringApplication.run(CamelLogSampleApplication.class, args);
    }
}

