# クイックスタートガイド

## 最速で動かす方法

### 1. プロジェクトディレクトリに移動

```bash
cd camel-sample
```

### 2. 起動（方法A：起動スクリプト使用）

**Linux/Mac:**
```bash
chmod +x run.sh
./run.sh
```

**Windows:**
```cmd
run.bat
```

### 3. 起動（方法B：Mavenコマンド直接実行）

```bash
mvn clean spring-boot:run
```

## 何が起こるか

起動すると、以下の動作が自動的に開始されます：

1. **CamelContext起動ログ**（INFO - 監視対象）
```
INFO  org.apache.camel.impl.engine.DefaultCamelContext - Apache Camel 4.2.0 (camel-log-sample) is starting
INFO  org.apache.camel.impl.engine.DefaultCamelContext - CamelContext: camel-log-sample started in X.XXXs
```

2. **ルート起動ログ**（INFO - 監視対象）
```
INFO  org.apache.camel.impl.engine.AbstractCamelContext - Route: order-processing-route started
INFO  org.apache.camel.impl.engine.AbstractCamelContext - Route: payment-route started
INFO  org.apache.camel.impl.engine.AbstractCamelContext - Route: order-consumer-route started
```

3. **5秒ごとに注文処理が実行される**
```
INFO  order-processing-route - Received order: ORD-xxxxxxxx
INFO  order-processing-route - Order processed successfully: ORD-xxxxxxxx
INFO  order-consumer-route - Consuming processed order: ORD-xxxxxxxx
```

4. **20%の確率でエラーが発生**（ERROR - 監視対象）
```
ERROR com.example.camel.processor.OrderProcessor - Database connection timeout while processing order: ORD-xxxxxxxx
ERROR com.example.camel.processor.OrderProcessor - Payment processing failed for order: ORD-xxxxxxxx
```

5. **エラー発生時にリトライが実行される**（WARN - 静観対象）
```
WARN  org.apache.camel.processor.RedeliveryPolicy - On delivery attempt: 2 of 3 for Exchange[...]
WARN  org.apache.camel.processor.RedeliveryPolicy - On delivery attempt: 3 of 3 for Exchange[...]
```

## ログの確認方法

### コンソール出力
起動したターミナルに直接表示されます。

### ログファイル
```bash
tail -f logs/camel-sample.log
```

## 停止方法

ターミナルで `Ctrl + C` を押します。

停止時にも以下のログが出力されます（INFO - 監視対象）：

```
INFO  org.apache.camel.impl.engine.AbstractCamelContext - Route: order-processing-route is stopping
INFO  org.apache.camel.impl.engine.AbstractCamelContext - Route: order-processing-route stopped
INFO  org.apache.camel.impl.engine.DefaultCamelContext - CamelContext: camel-log-sample is stopping
INFO  org.apache.camel.impl.engine.DefaultCamelContext - CamelContext: camel-log-sample stopped
```

## 設定の変更

### エラー発生率を変更したい

`src/main/resources/application.yml`の以下を変更：

```yaml
app:
  order:
    simulate-error-rate: 0.5  # 0.0〜1.0（0%〜100%）
```

変更後は再起動が必要です。

### ログレベルを変更したい

`src/main/resources/application.yml`の以下を変更：

```yaml
logging:
  level:
    com.example.camel: INFO  # DEBUG, INFO, WARN, ERROR
    org.apache.camel: WARN
```

## よくある質問

**Q: ログがたくさん出すぎる**
A: `application.yml`で`logging.level.root: WARN`に変更してください

**Q: エラーが出ない**
A: `app.order.simulate-error-rate: 1.0`に設定すると100%エラーになります

**Q: ポート8080が使えない**
A: `application.yml`の`server.port: 8081`などに変更してください

**Q: どのログが監視対象？**
A: 以下を参照してください：
- ERROR全般 → 監視対象
- WARN（RouteController, FatalFallbackErrorHandler） → 監視対象
- WARN（RedeliveryPolicy, JMS, Artemis） → 静観対象
- INFO（CamelContext/Route started/stopped） → 条件付き監視対象

詳細は`../log_level.md`および`README.md`を参照してください。

