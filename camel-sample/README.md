# Camel 4 ログレベル監視サンプルプロジェクト

このプロジェクトは、Apache Camel 4 + Spring Boot 3を使用した実際のログ出力サンプルです。
[`log_level.md`](../log_level.md)で定義された監視対象および静観対象のログを実際に確認できます。

> 📚 **詳細ドキュメント**: [`docs/`](docs/)ディレクトリを参照してください

## 前提条件

- Java 17以上
- Maven 3.6以上

## プロジェクト構成

```
camel-sample/
├── pom.xml                           # Maven設定
├── src/
│   └── main/
│       ├── java/com/example/camel/
│       │   ├── CamelLogSampleApplication.java    # メインアプリケーション
│       │   ├── config/
│       │   │   └── JmsConfig.java                # JMS設定
│       │   ├── model/
│       │   │   └── Order.java                    # 注文データモデル
│       │   ├── processor/
│       │   │   ├── OrderProcessor.java           # 注文処理（エラーシミュレーション含む）
│       │   │   └── OrderValidator.java           # 注文バリデーション
│       │   ├── route/
│       │   │   └── OrderProcessingRoute.java     # Camelルート定義
│       │   └── service/
│       │       ├── OrderGenerator.java           # テストデータ生成
│       │       ├── PaymentProcessor.java         # 決済処理
│       │       └── OrderArchiver.java            # アーカイブ処理
│       └── resources/
│           ├── application.yml                    # アプリケーション設定
│           └── logback-spring.xml                 # ログ設定
└── logs/                              # ログ出力ディレクトリ（自動生成）
```

## 機能

このサンプルアプリケーションは、以下の機能を提供します：

### 1. 自動注文生成と処理
- 5秒ごとに注文を自動生成
- バリデーション → 処理 → JMSキュー送信のパイプライン

### 2. エラーシミュレーション
- 20%の確率でエラーを発生（設定可変）
- データベース接続エラー
- 在庫不足エラー
- 決済エラー
- 一時的なネットワークエラー（リトライ対象）

### 3. 自動リトライ機能
- 最大3回まで自動リトライ
- 2秒の遅延を設定
- RedeliveryPolicyログを出力（静観対象）

### 4. JMSメッセージング
- 組み込みActiveMQ Artemisブローカー使用
- 非同期メッセージ処理
- JMS関連ログを出力

## 起動方法

### Maven経由で起動

```bash
cd camel-sample
mvn clean install
mvn spring-boot:run
```

### JARから起動

```bash
cd camel-sample
mvn clean package
java -jar target/camel-log-sample-1.0.0.jar
```

## 設定のカスタマイズ

### エラー発生率の変更

`application.yml`で調整可能：

```yaml
app:
  order:
    simulate-error-rate: 0.2  # 0.0〜1.0（0%〜100%）
```

### ログレベルの変更

`application.yml`または`logback-spring.xml`で調整：

```yaml
logging:
  level:
    com.example.camel: DEBUG  # アプリケーションログ
    org.apache.camel: INFO    # Camelフレームワークログ
```

## 出力されるログの種類

### 【監視対象ログ】

#### 1. CamelContext起動・停止（INFO）
```
INFO  [main] org.apache.camel.impl.engine.DefaultCamelContext - Apache Camel 4.2.0 (camel-log-sample) is starting
INFO  [main] org.apache.camel.impl.engine.DefaultCamelContext - CamelContext: camel-log-sample started in 2.345s
```

#### 2. Route起動・停止（INFO）
```
INFO  [main] org.apache.camel.impl.engine.AbstractCamelContext - Route: order-processing-route started and consuming from: timer://orderGenerator
INFO  [main] org.apache.camel.impl.engine.AbstractCamelContext - Route: payment-route started and consuming from: timer://paymentGenerator
```

#### 3. ErrorHandlerログ（ERROR）
```
ERROR [Camel thread] org.apache.camel.processor.DefaultErrorHandler - Failed to process exchange: Exchange[ID-xxx]
ERROR [Camel thread] com.example.camel.processor.OrderProcessor - Database connection timeout while processing order: ORD-12345678
```

#### 4. RouteControllerログ（WARN）
※このサンプルでは明示的に出力していませんが、ルートの自動再起動が発生した際に出力されます。

### 【静観対象ログ】

#### 1. RedeliveryPolicyログ（WARN）
```
WARN  [Camel thread] org.apache.camel.processor.RedeliveryPolicy - On delivery attempt: 2 of 3 for Exchange[ID-xxx]
WARN  [Camel thread] org.apache.camel.processor.RedeliveryPolicy - On delivery attempt: 3 of 3 for Exchange[ID-xxx]. Will redeliver in 2000ms
```

#### 2. Message History（INFO）
```
INFO  [Camel thread] org.apache.camel.support.DefaultMessageHistory - Message History [...route details...]
```

※本番環境では`camel.main.message-history=false`で無効化推奨

## 確認方法

### 1. コンソール出力
起動すると、コンソールに各種ログが出力されます。

### 2. ログファイル
`logs/camel-sample.log`に同じ内容が記録されます。

### 3. Actuatorエンドポイント
アプリケーション起動後、以下のエンドポイントで状態を確認できます：

- ヘルスチェック: http://localhost:8080/actuator/health
- Camelルート情報: http://localhost:8080/actuator/camelroutes
- メトリクス: http://localhost:8080/actuator/metrics

### 4. H2コンソール（オプション）
http://localhost:8080/h2-console にアクセスして、データベース状態を確認可能です。

## アプリケーションの停止

`Ctrl + C`で停止します。以下のような停止ログが出力されます：

```
INFO  [main] org.apache.camel.impl.engine.AbstractCamelContext - Route: order-processing-route is stopping
INFO  [main] org.apache.camel.impl.engine.AbstractCamelContext - Route: order-processing-route stopped
INFO  [main] org.apache.camel.impl.engine.DefaultCamelContext - CamelContext: camel-log-sample is stopping
INFO  [main] org.apache.camel.impl.engine.DefaultCamelContext - CamelContext: camel-log-sample stopped
```

## ログ監視設定のポイント

### 本番環境での推奨設定

`logback-spring.xml`で以下のロガーを調整：

```xml
<!-- 静観対象ロガー：ERRORレベルに設定して出力を抑止 -->
<logger name="org.apache.camel.processor.RedeliveryPolicy" level="ERROR"/>
<logger name="org.apache.camel.component.jms.EndpointMessageListener" level="ERROR"/>
<logger name="org.apache.activemq.artemis.core.server" level="ERROR"/>
```

`application.yml`で機能を無効化：

```yaml
camel:
  main:
    message-history: false  # Message History機能を無効化
```

### 監視システムでの設定例

- **ERROR全般** → アラート発火
- **WARN（org.apache.camel.RouteController）** → アラート発火
- **WARN（org.apache.camel.processor.FatalFallbackErrorHandler）** → アラート発火
- **INFO（CamelContext started/stopped）** → デプロイ時間外ならアラート発火
- **INFO（Route started/stopped）** → デプロイ時間外ならアラート発火
- **WARN（RedeliveryPolicy）** → 抑止
- **WARN（EndpointMessageListener）** → 抑止
- **WARN（artemis.core.server）** → 抑止

## トラブルシューティング

### ポート8080が既に使用されている場合

`application.yml`で変更：

```yaml
server:
  port: 8081
```

### ログが出力されない場合

1. `logs`ディレクトリの書き込み権限を確認
2. `logback-spring.xml`のログレベルを`DEBUG`に変更して詳細確認

### JMSエラーが発生する場合

組み込みArtemisブローカーの起動を確認してください。エラーが継続する場合は、
`JmsConfig.java`の設定を確認してください。

## 参考資料

- [Apache Camel 4.x Documentation](https://camel.apache.org/)
- [Spring Boot 3.x Documentation](https://spring.io/projects/spring-boot)
- [ActiveMQ Artemis Documentation](https://activemq.apache.org/components/artemis/)
- [SLF4J + Logback Documentation](https://logback.qos.ch/)

## ライセンス

このサンプルプロジェクトは教育目的で作成されています。

