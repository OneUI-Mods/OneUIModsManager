# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](README.md) · English · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

OneUI Mods Manager is an Android app for browsing, installing, and updating OneUI-Mods apps directly from GitHub Releases. The public catalog currently lists **30 apps**, including **Galaxy Codec Tools**.

## Features

- Search all 30 cataloged apps (including `Galaxy Codec Tools`) by app name, description, or package name and filter by installation status.
- Check up to 4 apps for updates in parallel, or up to 6 with a GitHub token.
- Read release notes and update apps individually or in batches.
- Automatically verify `release-metadata.json` and check each APK's package name, signing certificate, SHA-256 hash, and `versionCode` before installation.
- Use the app in 10 languages (via the in-app language picker or Android's per-app language settings), with light/dark themes and Material You support.

## Requirements

Manager runs on Android 15 (API 35) or later (`targetSdk 37`) without root or Vector. Check each app's README for its OS and installation requirements. Manager flags downloaded APKs that require a newer version of Android than your device runs.

## Supported languages

The app UI supports **10 locales**:

- English (`en`), 日本語 (`ja`), 한국어 (`ko`), 简体中文 (`zh-CN`), 繁體中文 (`zh-TW`), Русский (`ru`), Português (Brasil) (`pt-BR`), Bahasa Indonesia (`id`), Türkçe (`tr`), and Español (`es`).

By default, the app follows your device language. You can change the language for Manager alone from the in-app **Language** menu in the top-right toolbar or via Android 13+ **Settings → Apps → OneUI Mods Manager → Language**.

## Installation and updates

Install the latest signed `*-release.apk` (V2/V3 signed) from [GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest). OneUI Mods Manager and most OneUI-Mods apps publish primarily stable releases.

The [OneUI Mods F-Droid repository](https://oneui-mods.github.io/fdroid/) mirrors APKs with their original GitHub release signatures. The mirror may take time to sync. For the latest releases as soon as they're available, use OneUI Mods Manager or each app's GitHub Releases.

- **Install or update one app** by selecting it under **Apps**, reading the release notes, then downloading and installing the APK.
- **Update multiple apps** under **Updates**. Tap **Download all updates**, then **Install ready updates in order** once the downloads finish.

### Choosing an installer

Choose an installation method under **Settings → Installer**.

- **Default (Android)** uses Android's built-in installer. Enable **Allow from this source** in Android settings the first time you use it.
- **Shizuku, root, or Sui** require a permission check before Manager saves your choice. Shizuku and Sui appear only when detected. Batch updates normally install automatically in sequence without prompting for each app.
- **Third-party installers** let you pick a specific app or choose one each time.

### App-specific steps

- For **Galaxy Shutter Mute**, choose root, Shizuku, or Sui on the confirmation screen. After installation succeeds, Manager automatically grants permission to change system settings in the same profile. If the app is already installed but lacks this permission, tap **Grant required permission** on its details screen.
- **Modules with a new package name** show **Move to the new app** or **Previous app still installed** if the old package is still present. Disable the old module in Vector before installing the new one. Verify that the new module works, then tap **Uninstall previous app** on the details screen.

After updating a module, follow that app's instructions for reloading it. Manager never restarts your device automatically.

## Settings

- **Settings → Include preview releases** is on by default. Turn it off to see only stable update candidates. Manager never automatically downgrades an installed prerelease to an older stable version.
- **Settings → Appearance → Material You** uses Material 3 Dynamic Color to match the app's colors to your wallpaper. It's on by default on supported devices. Manager uses the standard blue theme when the switch is off or the device doesn't support dynamic color.
- **Settings → Licenses** lists licenses for Manager and its open-source libraries in one place. Search by name, license, or ID, then open an entry to read or copy the license text.

## Catalog and update checks

The public catalog at [`catalog/apps.json`](catalog/apps.json) lists all 30 apps—including `Galaxy Codec Tools`—along with their names, package names, repositories, and SHA-256 signing certificate fingerprints. New apps and package name changes appear without an update to Manager.

Tap **Check updates** to refresh the catalog and compare installed versions with each app's GitHub Releases. Each release supplies the version, release notes, publication date, prerelease status, APK, and `release-metadata.json`. When `release-metadata.json` is attached, Manager automatically verifies `versionCode`, signing certificate, and SHA-256 to detect updates accurately. Manager uses ETags to check for changes and reuses cached release information when GitHub returns HTTP 304.

Manager checks for updates at startup if at least six hours have passed since the last successful check. You can turn this off under **Settings → Check when opening the app**. Manager does not poll in the background. When offline, it uses cached information. Until the first successful download, it shows the bundled catalog.

## Network access and privacy

Manager downloads the public catalog, release information, and APKs from GitHub. No GitHub login is required. To raise the API rate limit, you can add a personal access token with read-only access to public repositories under **Settings → GitHub token**. If you reach the limit, Manager shows when you can try again.

Manager checks installed apps locally and does not upload your app list or settings. There are no analytics or ads.

## Limitations

- Only apps in the OneUI-Mods catalog are supported.
- Manager skips releases unless it can identify a single verifiable APK.
- Installation cannot proceed if the APK's SHA-256 cannot be verified or its signing certificate does not match.
- Interrupted downloads restart from the beginning.
- When `release-metadata.json` accompanies a release, Manager can detect updates by `versionCode` even if the displayed `versionName` is unchanged. For older releases without metadata, Manager compares tags; unusual version formats may prevent a comparison. Every downloaded APK is re-verified locally for package name, signing certificate, SHA-256, and actual `versionCode`.
- Some devices or installers may require additional confirmation steps.

## Development and license

To keep the APK small, release builds shrink code and resources with R8, filter locales to the 10 supported languages via `localeFilters`, disable V1 signing (V2/V3 only), and exclude unnecessary metadata.

[Developer guide (Japanese)](docs/development.md) · [Adding apps to the catalog (Japanese)](docs/development.md#カタログ) · [Build environment](docs/build-environment.md) · [Release guide (Japanese)](docs/releasing.md)

Manager is available under the [MIT License](LICENSE).

## Support development

If this project helps you, consider supporting my work on [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Support development](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
