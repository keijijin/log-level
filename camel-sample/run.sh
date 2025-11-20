#!/bin/bash

# Camel Log Sample 起動スクリプト

echo "======================================"
echo "Camel 4 ログサンプル起動スクリプト"
echo "======================================"
echo ""

# Javaバージョンチェック
if ! command -v java &> /dev/null; then
    echo "❌ Javaがインストールされていません"
    echo "Java 17以上をインストールしてください"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java 17以上が必要です（現在: Java $JAVA_VERSION）"
    exit 1
fi

echo "✓ Java version: $(java -version 2>&1 | head -n 1)"
echo ""

# Mavenチェック
if ! command -v mvn &> /dev/null; then
    echo "❌ Mavenがインストールされていません"
    echo "Maven 3.6以上をインストールしてください"
    exit 1
fi

echo "✓ Maven version: $(mvn -version | head -n 1)"
echo ""

# logsディレクトリ作成
mkdir -p logs

# ビルドと起動
echo "======================================"
echo "アプリケーションをビルドしています..."
echo "======================================"
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "======================================"
    echo "アプリケーションを起動しています..."
    echo "======================================"
    echo ""
    echo "※ログは以下で確認できます："
    echo "  - コンソール出力"
    echo "  - logs/camel-sample.log"
    echo ""
    echo "※終了する場合は Ctrl+C を押してください"
    echo ""
    
    java -jar target/camel-log-sample-1.0.0.jar
else
    echo ""
    echo "❌ ビルドに失敗しました"
    exit 1
fi

