# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · 简体中文 · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

OneUI Mods Manager 是一款用于浏览、安装和更新 OneUI-Mods 应用的 Android 管理工具，直接从各项目的 GitHub Releases 获取安装包。公开目录现已收录包括 **Galaxy Codec Tools** 在内的共 **30 款应用**。

## 主要功能

- 按应用名称、简介或包名搜索目录中的全部 30 款应用（含 `Galaxy Codec Tools`），并按安装状态筛选
- 并行检查更新（默认最多 4 项并发，配置 GitHub 令牌后最多 6 项）
- 查看更新日志，自由选择单个更新或批量更新
- 支持 `release-metadata.json` 自动校验，安装前核对 APK 的包名、签名证书、SHA-256 与 `versionCode`
- 支持 10 种界面语言（内置语言选择器与 Android 单应用语言设置）、浅色/深色模式及 Material You

## 运行环境

Manager 支持 Android 15（API 35）及以上系统（`targetSdk 37`），本身无需 root 或 Vector。各应用的系统要求与启用条件请参阅对应项目的 README。若下载的 APK 要求更高版本的 Android，应用会提示系统不兼容。

## 支持语言

应用界面支持以下 **10 种语言**：

- English (`en`)、日本語 (`ja`)、한국어 (`ko`)、简体中文 (`zh-CN`)、繁體中文 (`zh-TW`)、Русский (`ru`)、Português (Brasil) (`pt-BR`)、Bahasa Indonesia (`id`)、Türkçe (`tr`)、Español (`es`)

默认跟随系统语言。你可以通过右上角菜单中的 **语言** 选项，或在 Android 13 及以上系统的 **设置 → 应用 → OneUI Mods Manager → 语言** 中单独切换本应用的显示语言。

## 安装与更新

请前往 [GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest) 下载并安装最新的已签名 `*-release.apk`（V2/V3 签名）。OneUI Mods Manager 及多数 OneUI-Mods 应用均以稳定版发布为主。

[OneUI Mods 专用 F-Droid 仓库](https://oneui-mods.github.io/fdroid/) 提供与 GitHub 发布版相同签名的镜像 APK。镜像同步可能存在延迟，如需第一时间获取最新版本，请使用 OneUI Mods Manager 或各应用的 GitHub Releases。

- **单独安装或更新**：在 **应用** 标签中选择目标，查看更新日志后下载并安装 APK。
- **批量更新**：在 **更新** 标签中点击 **批量下载更新**，完成后点击 **按顺序安装已就绪的更新**。

### 选择安装器

可在 **设置 → 安装器** 中选择安装方式：

- **默认** 使用 Android 系统安装器。首次使用时请在系统设置中开启 **允许来自此来源的应用**。
- **Shizuku / root / Sui** 在保存前会先验证权限；未检测到的 Shizuku/Sui 不会显示。批量更新时通常会跳过逐个确认界面并按顺序自动安装。
- **第三方安装器** 可指定固定应用，或在每次安装时手动选择。

### 特定应用说明

- 安装 **Galaxy Shutter Mute** 时，在确认界面选择 root、Shizuku 或 Sui；安装成功后会在同一配置文件中自动授予修改系统设置所需权限。若已安装但缺少权限，请在详情页点击 **授予所需权限**。
- **更换过包名的模块** 若仍保留旧版，会提示 **迁移到新版** 或 **旧版仍存在**。请在安装新版前先于 Vector 中停用旧模块，确认新版正常后再于详情页点击 **卸载旧版**。

模块更新后的重载步骤请遵照各应用说明。Manager 不会自动重启设备。

## 设置项

- **设置 → 包含预览版更新** 默认开启。关闭后仅显示稳定版更新候选；已安装的预览版不会被自动降级至旧稳定版。
- **设置 → 外观 → Material You** 开启后可通过 Material 3 Dynamic Color 随壁纸变化主题色（支持设备默认开启）。关闭或设备不支持时使用默认蓝色主题。
- **设置 → 许可证** 集中展示本应用与第三方开源库许可证，支持按名称、许可证或 ID 搜索并查看、复制全文。

## 目录与更新检查

公开目录 [`catalog/apps.json`](../catalog/apps.json) 收录了含 `Galaxy Codec Tools` 在内的全部 30 款应用的名称、包名、仓库及签名证书 SHA-256。新增应用或变更包名无需更新 Manager 即可生效。

点击 **检查更新** 会刷新目录，并将本机已安装版本与各仓库的 GitHub Releases 对比，获取版本号、更新日志、发布日期、预览标记、APK 及 `release-metadata.json`。若发布附带 `release-metadata.json`，Manager 会自动校验 `versionCode`、签名证书和 SHA-256 以准确判断更新。通过 ETag 检查无变更时（HTTP 304）直接复用本地缓存。

启动应用时，若距离上次成功检查已超过 6 小时则自动检查更新，可在 **设置 → 启动时检查更新** 关闭。应用不会在后台定时轮询；离线时使用缓存数据，首次联网前显示内置目录。

## 网络与隐私

应用仅从 GitHub 获取公开目录、发布信息与 APK，无需登录 GitHub。如需提高 API 速率上限，可在 **设置 → GitHub 令牌** 中添加仅具备公开仓库只读权限的个人访问令牌；达到上限时会提示可重试时间。

已安装应用检测完全在本地进行，不会上传应用列表或设置，无任何统计分析或广告。

## 限制

- 仅支持 OneUI-Mods 目录中收录的应用。
- 若某个 Release 无法唯一确定可校验的 APK，将被跳过。
- 无法校验 SHA-256 或签名证书不匹配的 APK 无法安装。
- 中断的下载会重新开始。
- 附带 `release-metadata.json` 的发布即使 `versionName` 相同也能按 `versionCode` 识别更新；无元数据的旧发布仍按标签比较，特殊格式可能暂不判定。所有已下载 APK 在安装前都会在本地重新校验包名、签名证书、SHA-256 与实际 `versionCode`。
- 部分设备或安装器可能需要额外的确认操作。

## 开发与许可证

正式版启用了 R8 代码与资源缩减、`localeFilters`（仅保留 10 种支持语言）、关闭 V1 签名（仅保留 V2/V3 签名）并移除冗余元数据以减小 APK 体积。

[开发者文档（日语）](development.md) · [添加到目录（日语）](development.md#カタログ) · [构建环境](build-environment.md) · [发布指南（日语）](releasing.md)

本应用基于 [MIT License](../LICENSE) 开源。

## 支持开发

如果这个项目对你有帮助，欢迎通过 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的开发工作。

[![支持开发](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
