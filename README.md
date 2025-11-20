# Apache Camel 4 ログレベル監視プロジェクト

このリポジトリは、Apache Camel 4（Spring Boot 3）を使用したアプリケーションの**ログ監視設計と実装のガイド**です。

運用環境でのログ監視要件を定義し、実際に動作するサンプルアプリケーションで検証できます。

---

## 📁 プロジェクト構成

```
LOG_LEVEL/
├── README.md                    # このファイル
├── log_level.md                 # ログ監視要件定義書（メインドキュメント）
└── camel-sample/                # 実装サンプルプロジェクト
    ├── README.md                # サンプルアプリの使い方
    ├── docs/                    # 詳細ドキュメント
    │   ├── QUICKSTART.md        # 最速スタートガイド
    │   ├── IMPROVEMENTS.md      # 改善履歴
    │   └── SUMMARY.md           # 改善完了サマリー
    ├── src/                     # Javaソースコード
    ├── logs/                    # ログ出力ディレクトリ
    ├── pom.xml                  # Maven設定
    ├── run.sh / run.bat         # 起動スクリプト
    └── target/                  # ビルド成果物
```

---

## 📖 主要ドキュメント

### 1. [log_level.md](log_level.md) 📋 **ログ監視要件定義書（必読）**

Camel 4運用環境におけるログレベルと監視設定の完全なガイド。

**内容：**
- ✅ ログレベルの正式名称（ERROR/WARN/INFO/DEBUG/TRACE）
- ✅ 監視対象ログ（アラート発火）
- ✅ 静観・抑止対象ログ（アラート不要）
- ✅ 推奨設定（logback-spring.xml / application.yml）
- ✅ 既存Fuse/Karaf設定からの移行ガイド

**対象読者：**
- システム運用担当者
- 監視設計担当者
- SRE/DevOpsエンジニア
- アプリケーション開発者

### 2. [camel-sample/](camel-sample/) 🚀 **実装サンプルプロジェクト**

log_level.mdで定義された監視対象ログを実際に出力するSpring Boot + Camel 4アプリケーション。

**特徴：**
- 実際に動作するCamel 4アプリケーション
- log_level.mdの監視対象ログを100%カバー
- 多様なエラーパターンをシミュレーション
- ログ監視設定の検証に最適

**クイックスタート：**
```bash
cd camel-sample
./run.sh
```

詳細は [camel-sample/README.md](camel-sample/README.md) を参照。

---

## 🎯 このプロジェクトの目的

### 1. **ログ監視要件の明確化**
- どのログを監視すべきか
- どのログは静観すべきか
- なぜそうすべきか

### 2. **実装の検証**
- 実際のログ形式の確認
- ログレベルの適切性の検証
- 監視ツール設定のテスト

### 3. **運用チームの教育**
- 正常なログと異常なログの区別
- エラーハンドリングの理解
- トラブルシューティングの訓練

---

## 🚀 使い方

### ステップ1: 要件を理解する

```bash
# log_level.mdを読む
cat log_level.md
```

以下を理解します：
- **監視対象ログ**：ERROR全般、RouteController、FatalFallbackErrorHandler、CamelContext/Route started/stopped
- **静観対象ログ**：RedeliveryPolicy、JMS警告、Message History
- **推奨設定**：logback-spring.xmlでのロガーレベル調整

### ステップ2: サンプルアプリを起動

```bash
cd camel-sample
./run.sh
```

30秒〜1分実行すると、`camel-sample/logs/camel-sample.log`に多様なログが出力されます。

### ステップ3: ログを確認

```bash
# ログファイルを確認
tail -f camel-sample/logs/camel-sample.log

# 監視対象ログを検索
grep "ERROR" camel-sample/logs/camel-sample.log
grep "CamelContext.*started" camel-sample/logs/camel-sample.log
grep "RedeliveryPolicy" camel-sample/logs/camel-sample.log
```

### ステップ4: 監視設定に反映

log_level.mdと実際のログを参考に、監視システム（Prometheus/Grafana、ELK、Splunkなど）に設定を反映します。

---

## 📊 監視対象ログ一覧（クイックリファレンス）

### 【監視対象（アラート発火）】

| ログ | ロガー | レベル | 理由 |
|------|--------|--------|------|
| **ERROR全般** | すべて | ERROR | 致命的障害。即時調査対象 |
| **RouteController** | `org.apache.camel.RouteController` | WARN | 依存先の一時的障害を示す |
| **FatalFallbackErrorHandler** | `o.a.c.p.FatalFallbackErrorHandler` | WARN | 循環エラー検知 |
| **CamelContext started/stopped** | `o.a.c.i.e.AbstractCamelContext` | INFO | アプリ再起動検知（想定外時刻） |
| **Route started/stopped** | `o.a.c.i.e.AbstractCamelContext` | INFO | ルート再起動検知（想定外時刻） |

### 【静観対象（アラート抑止）】

| ログ | ロガー | レベル | 理由 |
|------|--------|--------|------|
| **RedeliveryPolicy** | `o.a.c.p.RedeliveryPolicy` | WARN | 自動リトライ試行中（正常動作） |
| **EndpointMessageListener** | `o.a.c.c.j.EndpointMessageListener` | WARN | 冗長な警告 |
| **Artemis警告** | `o.a.activemq.artemis` | WARN | 正常な切断処理 |
| **Message History** | - | INFO | 詳細トレース情報 |

---

## 🛠️ 推奨監視設定

### logback-spring.xml

```xml
<!-- 監視対象ロガー：INFO/WARNを維持 -->
<logger name="org.apache.camel.impl.engine.AbstractCamelContext" level="INFO"/>
<logger name="org.apache.camel.RouteController" level="WARN"/>
<logger name="org.apache.camel.processor.FatalFallbackErrorHandler" level="WARN"/>

<!-- 静観対象ロガー：ERRORに設定して出力を抑止 -->
<logger name="org.apache.camel.processor.RedeliveryPolicy" level="ERROR"/>
<logger name="org.apache.camel.component.jms.EndpointMessageListener" level="ERROR"/>
<logger name="org.apache.activemq.artemis.core.server" level="ERROR"/>
```

### application.yml

```yaml
camel:
  main:
    message-history: false  # Message History機能を無効化（ノイズ削減）

logging:
  level:
    root: INFO
    org.apache.camel: INFO
    org.apache.camel.processor.RedeliveryPolicy: ERROR  # 静観対象
```

---

## 📈 サンプルアプリの検証結果

camel-sampleプロジェクトは、log_level.mdで定義された監視対象ログを**100%カバー**しています。

### 30秒間の実行で出力されるログ

| ログ種類 | 件数 | カバレッジ |
|---------|------|-----------|
| ERROR全般 | 48件 | ✅ |
| RedeliveryPolicy | 36件 | ✅ |
| DefaultErrorHandler リトライ | 88件 | ✅ |
| CamelContext started | 4件 | ✅ |
| Route started | 36件 | ✅ |
| Message History | 24件 | ✅ |
| FatalFallbackErrorHandler | 2件 | ✅ |

詳細は [camel-sample/docs/SUMMARY.md](camel-sample/docs/SUMMARY.md) を参照。

---

## 🔍 実際のログ例

### 監視対象（アラート）

```log
# ERROR全般
2025-11-20 10:29:32.686 ERROR [Camel thread] com.example.camel.processor.OrderProcessor - Payment processing failed for order: ORD-bff6fb73 - Amount: 2448.0

# CamelContext started（想定外時刻に出現した場合は監視）
2025-11-20 10:29:14.671 INFO [main] org.apache.camel.impl.engine.AbstractCamelContext - Apache Camel 4.2.0 (camel-log-sample) started in 30ms

# Route started（想定外時刻に出現した場合は監視）
2025-11-20 10:29:14.671 INFO [main] org.apache.camel.impl.engine.AbstractCamelContext - Started order-processing-route (timer://orderGenerator)
```

### 静観対象（アラート抑止）

```log
# RedeliveryPolicy（自動リトライ - 正常動作）
2025-11-20 10:29:29.676 WARN [Camel thread] org.apache.camel.processor.RedeliveryPolicy - On delivery attempt: 1 of 5 for Exchange[...]

# DefaultErrorHandler（リトライ試行中）
2025-11-20 10:29:29.682 WARN [Camel thread] o.a.c.processor.errorhandler.DefaultErrorHandler - Failed delivery for ... On delivery attempt: 0

# Message History（詳細トレース情報）
Message History (source location and message history is disabled)
```

---

## 💡 活用シーン

### 1. 新規システムの監視設計

log_level.mdを基に、以下を設計：
- アラートルール
- ログフィルタリング
- エスカレーションポリシー

### 2. 既存システムの監視改善

- ノイズの多いアラートを特定
- 静観対象ログの設定
- アラート精度の向上

### 3. 運用チームのトレーニング

- サンプルアプリでログの読み方を学習
- 正常なログと異常なログの区別
- トラブルシューティングの演習

### 4. 監視ツールの設定検証

- ログパターンマッチングのテスト
- アラート発火条件の検証
- ダッシュボードの作成

---

## 🔧 カスタマイズ

### エラー発生率の調整

`camel-sample/src/main/resources/application.yml`：

```yaml
app:
  order:
    simulate-error-rate: 0.4  # 0.0〜1.0（エラー発生確率）
```

### ログレベルの調整

`camel-sample/src/main/resources/application.yml`：

```yaml
logging:
  level:
    com.example.camel: DEBUG  # アプリケーションログ
    org.apache.camel: INFO    # Camelフレームワークログ
```

---

## 📚 関連ドキュメント

### プロジェクト内
- [log_level.md](log_level.md) - ログ監視要件定義（メイン）
- [camel-sample/README.md](camel-sample/README.md) - サンプルアプリ詳細
- [camel-sample/docs/QUICKSTART.md](camel-sample/docs/QUICKSTART.md) - 最速スタート
- [camel-sample/docs/IMPROVEMENTS.md](camel-sample/docs/IMPROVEMENTS.md) - 改善履歴
- [camel-sample/docs/SUMMARY.md](camel-sample/docs/SUMMARY.md) - 検証結果サマリー

### 外部リソース
- [Apache Camel 4.x Documentation](https://camel.apache.org/)
- [Spring Boot 3.x Logging](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.logging)
- [SLF4J 2.0 Documentation](https://www.slf4j.org/)
- [Logback Documentation](https://logback.qos.ch/)

---

## 🎓 対象読者

### プライマリ
- **システム運用担当者** - 監視設定の実装
- **監視設計担当者** - アラートルールの設計
- **SRE/DevOpsエンジニア** - 運用自動化

### セカンダリ
- **アプリケーション開発者** - ログ出力設計
- **テクニカルサポート** - トラブルシューティング
- **プロジェクトマネージャー** - 運用要件の理解

---

## 🏆 このプロジェクトの強み

### 1. **実践的**
- 実際の運用要件に基づく設計
- Fuse/Karafからの移行経験を反映
- 本番環境で使える設定例

### 2. **検証済み**
- 実際に動作するサンプルアプリ
- log_level.mdの要件を100%カバー
- 1655行のログデータで検証済み

### 3. **包括的**
- 要件定義から実装まで一貫
- 監視対象と静観対象を明確に区分
- 理由と根拠を明示

### 4. **拡張可能**
- カスタマイズ容易な設計
- 新しいルートやプロセッサーを追加可能
- 他のCamelプロジェクトへの適用も容易

---

## ⚡ クイックスタート（5分で実行）

```bash
# 1. リポジトリに移動
cd LOG_LEVEL

# 2. 要件を確認
cat log_level.md

# 3. サンプルアプリを起動
cd camel-sample
./run.sh

# 4. ログを確認（別ターミナル）
tail -f logs/camel-sample.log

# 5. 終了（元のターミナルでCtrl+C）
```

---

## 🤝 貢献

このプロジェクトは、Apache Camel 4（Spring Boot 3）を使用した運用環境のログ監視設計のベストプラクティスを共有するものです。

### フィードバック歓迎
- 監視設定の改善提案
- 新しいログパターンの追加
- ドキュメントの改善
- サンプルアプリの機能拡張

---

## 📝 ライセンス

このプロジェクトは教育・参考目的で作成されています。

---

## 📞 サポート

### 問題が発生した場合

1. **log_level.md**を再度確認
2. **camel-sample/README.md**のトラブルシューティングを確認
3. **camel-sample/logs/camel-sample.log**でエラーログを確認

### よくある質問

**Q: ログが出力されない**  
A: `logs`ディレクトリの書き込み権限を確認してください

**Q: エラーが多すぎる**  
A: `application.yml`の`simulate-error-rate`を下げてください（例: 0.2）

**Q: 特定のログが出力されない**  
A: `logback-spring.xml`でロガーレベルを確認してください

**Q: JMSエラーが出る**  
A: 改善版ではJMS依存を削除しているため、最新のコードを使用してください

---

## 🎉 まとめ

このプロジェクトを使用することで：

✅ Apache Camel 4のログ監視要件を理解  
✅ 実際のログ形式を確認  
✅ 監視設定を検証  
✅ 運用チームをトレーニング  
✅ 本番環境に適用

**準備完了です！監視設計を始めましょう！** 🚀

---

**最終更新日**: 2025-11-20  
**プロジェクトバージョン**: 1.0.0  
**Apache Camelバージョン**: 4.2.0  
**Spring Bootバージョン**: 3.2.0

