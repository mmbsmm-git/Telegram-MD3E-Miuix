# Telegram MD3E / Miuix

基于 [pixelGram](https://github.com/JettaXP/pixelGram-android) 的分支：一个用 Kotlin + Jetpack Compose 从零写、基于 **TDLib** 的完整 Telegram 客户端，本身已经是 **Material 3 Expressive**（`MaterialExpressiveTheme` + `MotionScheme.expressive()`）。本分支只改外观层，不改页面结构与布局。

## 相对上游的改动

- **界面风格切换**：设置 → 外观 → 界面风格，MD3E / Miuix 一键切换
  - MD3E：`MaterialExpressiveTheme`（material3 1.5.0-rc01，Expressive 形状/排版/动效）
  - Miuix：`MiuixTheme` + `ThemeController`（miuix 0.9.2，HyperOS Monet 观感），并把 Miuix 的配色映射回 Material 3 `ColorScheme`，所有原有屏幕无需改写即可换肤
- **莫奈取色**：Android 12+ 跟随壁纸（MD3E `dynamicLight/DarkColorScheme`；Miuix `MonetSystem`）
- **7 套内置配色**：奶油蓝、樱花粉、抹茶绿、海盐蓝、橘子汽水、薰衣草、燕麦极简。MD3E 走 `chatScheme(seed, dark)` 的 M3 色板，Miuix 走 `keyColor` 种子
- 风格、配色名、种子色用 DataStore 持久化，随外观设置备份/恢复
- CI：支持 `API_ID` / `API_HASH` secrets；失败自动开 issue 贴 build.log

会话列表、聊天、媒体、通话、贴纸、机器人、通知、设置树等全部沿用上游实现，**布局与导航不变**。

## 登录（重要）

Telegram 要求第三方客户端使用自己的 `api_id` / `api_hash`（从 https://my.telegram.org 获取）。

- 本地构建：在项目根目录 `local.properties` 写
  ```
  API_ID=123456
  API_HASH=0123456789abcdef0123456789abcdef
  ```
- GitHub Actions：仓库 Settings → Secrets and variables → Actions 加 `API_ID`、`API_HASH`（或沿用上游的 `KEYS` secret 写入完整 local.properties）。
- 没配凭据时 APK 仍能编译，但**无法登录**（`BuildConfig.API_ID` 为 0），CI 会给出 warning。这不是客户端缺陷，是 Telegram 的硬性要求。

`GOOGLE_SERVICES_JSON`（FCM 推送）、`KEYSTORE`（固定签名）、`LASTFM_API_KEY`、`KEYS` 都是可选的。

## 构建

CI 会自动编译 TDLib（commit 固定在 `TDLIB_COMMIT`，产物有缓存）并产出 release APK 与 arm64 单 ABI 包。

本地：`./gradlew :app:assembleDebug`，需要先把编译好的 TDLib `.so` 放到 `tdlib/src/main/jniLibs/<abi>/`，详见上游 README。

## 许可

GPL-3.0（沿用 pixelGram）。TDLib 为 Boost 1.0，miuix 为 Apache-2.0。非官方客户端，需使用自己的 API 凭据，不得冒用 Telegram 名称与图标。
