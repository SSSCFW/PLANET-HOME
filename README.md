# PLANET-HOME

Termuxが前面のときだけGboard、それ以外はSimeji。Android 16以降（API 36+）。

## セットアップ

1. `PLANET-HOME.apk` をインストールします。
2. Androidのキーボード設定でGboardとSimejiを有効にします。
3. PLANET-HOMEの「ユーザー補助」から同名サービスを有効にして、「自動切替」をオンにします。

root・Tasker・ADB権限付与は不要です。Termuxのシェルをバックグラウンドに残しても、前面アプリで切り替わります。

標準のTermuxアプリ（`com.termux`）と全画面での切替を対象にしています。画面内容の取得なし、通信権限なし。アプリ内で自動切替をオフにするとSimejiへ戻ります。サービスを強制終了した場合は、Androidの設定で戻してください。

## ビルド

JDK、Android SDK Platform 36、SDK Build Tools（aapt2・d8・zipalign・apksigner）、zipを使います。環境変数 `ANDROID_JAR`、`ANDROID_BUILD_TOOLS`、`APK_KEYSTORE`、`APK_KEY_ALIAS`、`APK_KEYSTORE_PASSWORD` を設定し、Bashで `bash build-apk.sh` を実行します。成果物は `build/PLANET-HOME.apk` です。署名鍵はリポジトリには含めません。
