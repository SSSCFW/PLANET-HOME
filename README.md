# PLANET-HOME

Termuxが前面のときだけGboard、それ以外はSimeji。Android 16以降（API 36+）。

## セットアップ

GboardとSimejiをAndroidのキーボード設定で有効にしてから、WindowsのPowerShellで実行します。

```powershell
adb -d install .\PLANET-HOME.apk
adb -d shell pm grant io.ssscfw.planethome android.permission.WRITE_SECURE_SETTINGS
```

PLANET-HOMEを開き、**ユーザー補助**の行からPLANET-HOMEを有効にして、アプリに戻り**自動切替**をオンにします。初回以降はPC不要です。Termuxを終了する必要はありません。

標準のTermuxアプリ（`com.termux`）と全画面での切替を対象にしています。画面内容の取得なし、通信権限なし。自動切替をオフにするとSimejiへ戻ります。

## ビルド

JDK、Android SDK Platform 36、SDK Build Tools（aapt2・d8・zipalign・apksigner）、zipを使います。環境変数 `ANDROID_JAR`、`ANDROID_BUILD_TOOLS`、`APK_KEYSTORE`、`APK_KEY_ALIAS`、`APK_KEYSTORE_PASSWORD` を設定し、Bashで `bash build-apk.sh` を実行します。成果物は `build/PLANET-HOME.apk` です。署名鍵はリポジトリには含めません。
