@echo off
REM Camel Log Sample 起動スクリプト (Windows)

echo ======================================
echo Camel 4 ログサンプル起動スクリプト
echo ======================================
echo.

REM Javaバージョンチェック
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Javaがインストールされていません
    echo Java 17以上をインストールしてください
    pause
    exit /b 1
)

echo [OK] Java がインストールされています
java -version
echo.

REM Mavenチェック
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Mavenがインストールされていません
    echo Maven 3.6以上をインストールしてください
    pause
    exit /b 1
)

echo [OK] Maven がインストールされています
mvn -version | findstr "Apache Maven"
echo.

REM logsディレクトリ作成
if not exist logs mkdir logs

REM ビルドと起動
echo ======================================
echo アプリケーションをビルドしています...
echo ======================================
call mvn clean package -DskipTests

if %errorlevel% equ 0 (
    echo.
    echo ======================================
    echo アプリケーションを起動しています...
    echo ======================================
    echo.
    echo ※ログは以下で確認できます：
    echo   - コンソール出力
    echo   - logs\camel-sample.log
    echo.
    echo ※終了する場合は Ctrl+C を押してください
    echo.
    
    java -jar target\camel-log-sample-1.0.0.jar
) else (
    echo.
    echo [ERROR] ビルドに失敗しました
    pause
    exit /b 1
)

