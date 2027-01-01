# MD3E / Miuix 改造说明

## 为什么换基线

之前两条路线各有硬伤：

1. 官方 `Telegram-Android` 源码 fork：是纯 View/Java + `.attheme`，只能在主题层做 MD3 配色，无法把 UI 换成 Compose 的 MD3E / Miuix；CI 用占位 API 凭据编译出的 debug 包也无法登录。
2. 自写 Compose 客户端：能双主题，但功能只是骨架，不是官方客户端的等价替代。

用户要的是「布局与页面结构照官方客户端、只重写 UI 外观」，且明确允许用现成第三方 MD3 客户端改。于是选 **pixelGram**：Kotlin + Compose + TDLib，已是 Material 3 Expressive，页面结构（会话列表 / 聊天 / 设置树 / 抽屉）完整，GPL-3.0 可 fork。

参考的第三方 MD3 工作：TeleCat（M3 tonal 主题生成）、exteraGram 13.5（M3 Monet 重建）、Telegram-Monet / Telemone（语义令牌）、Cherrygram（a1/a2/a3/n1/n2 色阶）、pixelGram 自身的 `schemeFromSeed` 与 `AppearanceStore`。

## 改动清单

| 文件 | 改动 |
|---|---|
| `ui/theme/Theme.kt` | 按 `UiStyle` 分支：MD3E 直接 `MaterialExpressiveTheme`；Miuix 外层 `MiuixTheme(ThemeController)`，内层把 `MiuixTheme.colorScheme` 映射成 M3 `ColorScheme` |
| `ui/theme/StylePalettes.kt` | 7 套预设色与种子 |
| `settings/AppearanceSettings.kt` | `UiStyle` 枚举、`uiStyle` / `paletteName` 字段与 DataStore 读写、导入导出 |
| `ui/theme/Locals.kt` | `LocalUiStyle` |
| `feature/settings/ChatSettings.kt` | 外观设置里加「界面风格」切换与内置配色 chips |
| `gradle/libs.versions.toml`、`app/build.gradle.kts` | miuix 0.9.2 |
| `.github/workflows/build.yml` | API 凭据 secrets、失败日志 issue |

## 关键点

「布局不改」靠的是把外观决策集中在 `PixelTheme` 这一层：所有屏幕仍调用 `MaterialExpressiveTheme`/`MaterialTheme.colorScheme`，Miuix 只替换传入的 `ColorScheme` 与外层主题容器，不动任何页面、导航与组件树。

## 登录

CI 从 `API_ID` / `API_HASH`（或 `KEYS`）secrets 写 `local.properties`，Gradle 读进 `BuildConfig.API_ID` / `API_HASH`。没有凭据时包能编译但不能登录——必须填自己的 my.telegram.org 凭据，这是 Telegram 对第三方客户端的硬性要求。

## 顺带保留：不显示广告 / 高级版推广

`ui/UiCleaner.kt` 里两个显示层开关：`HIDE_PREMIUM_PROMO`（隐藏设置页 Premium / Stars / Business 推广组）与 `HIDE_ADS`（上游本身没有 sponsored message 渲染器，保留开关占位）。只隐藏 UI 入口，不动 TDLib、服务端状态或权益校验。改 `false` 即可恢复。
