# OneUI Mods Manager

[日本語](README.md) · English

An Android app for browsing OneUI-Mods apps and updating them from GitHub Releases.

When a module has migrated to a new package name and the previous package is still installed, the Manager shows **Move to the new app** or **Previous app still installed**. Disable the previous module in Vector before installing, verify the new app, then uninstall the old app from its details screen.

## Features

- Search and filter installed and uninstalled apps.
- Check multiple apps in parallel (up to 4 unauthenticated, or up to 6 with a GitHub token) and skip unchanged releases via ETag / 304 responses while comparing installed versions with public GitHub releases.
- Switch between stable releases and prereleases with **Include preview releases**.
- Read release notes, download APKs, and install or update using your chosen installer (Android's default installer, Shizuku, root, Sui, or third-party APK installers).
- Prepare multiple updates and install them one at a time (or automatically in sequence when using root, Shizuku, or Sui).
- Verify package names, signing certificates, SHA-256 hashes, and versions.
- Optionally configure a GitHub personal access token to increase the GitHub API rate limit.
- Japanese and English UI, light and dark themes, and an in-app license list.
- Fetch additions and changes from the public catalog without updating the manager itself.

## Requirements

Manager runs on Android 15 or later and does not require root or Vector. Each app has its own OS and installation requirements. Manager reports an OS incompatibility when a downloaded APK requires a newer version of Android.

## Installation and updates

Install the signed `*-release.apk` from [Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases). The first time you install an update through this app, Android requires **Allow from this source**.

Choose an app under **Apps**, read its release notes, and download it. Under **Updates**, you can prepare all available updates together. Under **Settings → Installer**, you can choose Android's default installer, Shizuku, root, Sui, or a third-party APK installer (a specific app or choose each time). Unavailable Shizuku/Sui brokers are hidden from the choices, and root, Shizuku, or Sui permissions are verified immediately when selected before saving. After updating a module, follow that app's instructions for reloading its target processes. The manager never automatically restarts the device.

For Galaxy Shutter Mute, confirm setup using root, Shizuku, or Sui. After installation succeeds, the manager automatically grants the required system settings permission in the same profile. If the app is already installed and lacks the permission, use **Grant required permission** on its details screen.

You can also install and update APKs with the same signing identity through the [OneUI Mods F-Droid repository](https://oneui-mods.github.io/fdroid/). This is a separate distribution source from submissions to the official F-Droid repository.

Prereleases are included by default. Turn the setting off to show only stable candidates. An installed prerelease is never automatically downgraded to an older stable release.

## App catalog updates

Catalog entries contain the app name, package name, repository, and public signing certificates. Versions, release notes, publication dates, prerelease status, and APKs come directly from each repository's GitHub Releases. The catalog does not need editing for every release.

The manager fetches [`catalog/apps.json`](catalog/apps.json) from this repository. You do not need to reinstall the manager when an app is added or its package name changes. **Check for updates** fetches the latest catalog and release information, as does the automatic startup check.

When offline, the manager uses the last downloaded catalog. Before the first successful fetch, it uses the bundled catalog. Catalog registration is documented in the [developer guide (Japanese)](docs/development.md#カタログ).

## Network access and privacy

The app downloads only the public GitHub catalog, release information, and APKs. GitHub login is not required. You can optionally add a personal access token (read access to public repositories) under **Settings → GitHub token** to increase the GitHub API rate limit and parallel check concurrency. Installed-app detection happens on the device; app lists and settings are not uploaded. There are no analytics or ads.

The automatic startup check runs only when at least six hours have passed since the previous completed check. You can disable it in settings. It is not a periodic background polling service. When offline, cached information is shown. When GitHub's rate limit is reached, the app shows when another attempt is possible.

## Limitations

- Only apps registered in the OneUI-Mods catalog are supported.
- Releases are skipped when the downloadable, verifiable APK cannot be uniquely identified.
- Installation cannot proceed if an APK's SHA-256 cannot be verified or its signing certificate does not match.
- An interrupted download starts again from the beginning.
- When build metadata accompanies an APK, updates with the same display version can also be compared. Older releases without metadata are compared by tag; unusual version formats may leave the result undecided.
- Some devices and installers may require additional confirmation steps in this early version.

## Development and license

This README covers usage. Implementation and verification details are in the [developer guide (Japanese)](docs/development.md), and distribution steps are in the [release guide (Japanese)](docs/releasing.md).

The app is licensed under the MIT License. Dependency licenses are available under **Settings → Licenses**.

## String compatibility

Handling of certain whitespace and empty strings in search, release information, and version comparison has been aligned with the previous behavior.

[Build environment / ビルド環境](docs/build-environment.md)
