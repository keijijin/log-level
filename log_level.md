# Camel 4 運用ログにおけるログレベルおよび静観可能メッセージについて

---

## ■ ログレベルの正式名称

Camel 4（Spring Boot＋SLF4J 2.0）のログレベルは以下の6種類です。

| レベル       | 説明                   |
| --------- | -------------------- |
| **ERROR** | 致命的なエラー。即時調査が必要。     |
| **WARN**  | 潜在的な問題。動作は継続可能。      |
| **INFO**  | アプリケーションの状態変化や進行を示す。 |
| **DEBUG** | 診断・デバッグ用の詳細情報。       |
| **TRACE** | 最も詳細な処理トレース。         |
| **OFF**   | ログ出力を無効化する特別なレベル。    |

> `FATAL` は Camel／SLF4J では定義されておらず、すべて `ERROR` として扱われます。
> よって、「ERROR、WARN、INFO、DEBUG、TRACE、(OFF)」で相違ありません。

監視設定上は、`FATAL` 監視を廃止し、`ERROR` に統一してください。

---

## ■ INFOレベルで注視すべきメッセージ

INFO ログの多くは情報目的であり、通常は監視対象としません。
ただし、以下の **アプリケーション状態変化を示す INFO** は監視対象とすることを推奨します。

| ロガー／メッセージ例                                                                                 | 監視理由                                                 |
| ------------------------------------------------------------------------------------------ | ---------------------------------------------------- |
| `org.apache.camel.impl.engine.DefaultCamelContext`<br>`CamelContext ... started / stopped` | デプロイ時間外で出現した場合、アプリケーションの予期せぬ再起動またはクラッシュからの復旧の可能性を示す。 |
| `Route: [route-id] started / stopped`                                                      | 個別ルートの予期しない再起動や停止を検知できる。                             |

> 上記ログは INFO でも **ERROR 同等の重要度** として監視してください。

---

## ■ WARN以上でも静観可能なメッセージ

以下の WARN／ERROR ログは、正常または想定内の動作であり、アラート不要です。

| ロガー／メッセージ例                                                                                            | 静観理由                                       |
| ----------------------------------------------------------------------------------------------------- | ------------------------------------------ |
| `org.apache.camel.processor.RedeliveryPolicy` – `On delivery attempt: N...`                           | 一時的な接続障害などに対する再送試行。自己回復中の正常動作。             |
| `org.apache.camel.component.jms.EndpointMessageListener` – `Execution of JMS message listener failed` | ErrorHandler が後続処理（リトライ／DLQ転送）を行うため、冗長な警告。 |
| `org.apache.activemq.artemis.core.server` – `Client connection cleanup/failure`                       | クライアント切断を正常処理したログであり、ブローカーの異常ではない。         |
| 強制シャットダウン時 – `Exchanges being rejected... due to forced shutdown`                                     | 計画停止に伴う想定内の警告。                             |
| `Message History` 出力                                                                                  | ERROR ログに付随する詳細情報。重複検知防止のため抑止可。            |

---

## ■ 既存（Fuse／Karaf）抑止設定の流用可否

| 旧抑止項目                                 | Camel 4（Spring Boot）での扱い                                           |
| ------------------------------------- | ------------------------------------------------------------------ |
| `fabric8`                             | **削除**（該当ログは出力されない）                                                |
| `org.apache.karaf.command.acl.fabric` | **削除**（Karaf環境が存在しないため）                                            |
| `AMQ-1-thread-1`                      | **削除**（スレッド名による抑止は不安定）                                             |
| `ActiveMQServiceFactory`              | **削除**（Artemis利用時は別カテゴリ）                                           |
| `Message History`                     | **継続可**。ただし `camel.main.message-history=false` により機能自体を無効化することを推奨。 |

---

## ■ 推奨監視・抑止設定（オンプレミス環境ベースライン）

### 【監視対象（アラート）】

| レベル       | ロガー／メッセージ                                                                                  | 理由                     |
| --------- | ------------------------------------------------------------------------------------------ | ---------------------- |
| **ERROR** | 全般                                                                                         | 致命的障害。即時調査対象。          |
| **WARN**  | `org.apache.camel.RouteController` – Route再起動関連                                            | 依存先の一時的障害を示す可能性。       |
| **WARN**  | `org.apache.camel.processor.FatalFallbackErrorHandler` – “Circular error-handler detected” | 無限ループ検知。意図的でなければ調査が必要。 |
| **INFO**  | `CamelContext ... started/stopped`（想定外出現時）                                                 | アプリケーション再起動検知。         |
| **INFO**  | `Route: ... started/stopped`（想定外出現時）                                                       | ルート再起動検知。              |

### 【静観・抑止対象】

| レベル             | ロガー／メッセージ                                                                | 理由                    |
| --------------- | ------------------------------------------------------------------------ | --------------------- |
| **WARN**        | `org.apache.camel.processor.RedeliveryPolicy` – `On delivery attempt...` | 自動リトライ試行中。            |
| **WARN**        | `org.apache.camel.component.jms.EndpointMessageListener`                 | 冗長なJMSコンポーネント警告。      |
| **WARN**        | `org.apache.activemq.artemis.core.server`                                | クライアント切断の正常処理。        |
| **INFO**        | `org.apache.camel.impl.*`                                                | 内部動作ログ。               |
| **INFO**        | `org.apache.camel.support.DefaultMessageHistory`                         | Message Historyの冗長出力。 |
| **DEBUG／TRACE** | 全般                                                                       | 本番では出力抑止推奨。           |

---

## ■ 結論

| 項目            | 方針                                                                                    |
| ------------- | ------------------------------------------------------------------------------------- |
| **ログレベル正式名称** | ERROR／WARN／INFO／DEBUG／TRACE／OFF（FATALはERROR扱い）                                        |
| **監視対象**      | ERROR・WARN全般＋重要INFO（CamelContext／Routeのstart・stop）                                    |
| **静観対象**      | Redelivery試行、JMS警告、強制停止、Message Historyなど                                             |
| **旧抑止設定**     | fabric8・Karaf・ActiveMQServiceFactory関連は削除                                             |
| **推奨設定**      | `camel.main.message-history=false` によりノイズを削減。<br>logback-spring.xml 等でロガーカテゴリ別にレベル調整。 |
