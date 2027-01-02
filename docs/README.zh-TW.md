# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · 繁體中文 · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

OneUI Mods Manager 是一款用於瀏覽、安裝及更新 OneUI-Mods 應用程式的 Android 工具，可直接從各專案的 GitHub Releases 取得安裝檔。公開目錄目前已收錄包含 **Galaxy Codec Tools** 在內共 **30 款應用程式**。

## 主要功能

- 依應用程式名稱、說明或套件名稱搜尋目錄中的全部 30 款應用程式（含 `Galaxy Codec Tools`），並依安裝狀態篩選
- 平行檢查更新（預設最多 4 項，設定 GitHub 權杖後最多 6 項）
- 檢視更新內容，選擇單獨更新或批次更新
- 支援 `release-metadata.json` 自動驗證，安裝前核對 APK 的套件名稱、簽署憑證、SHA-256 與 `versionCode`
- 支援 10 種語言介面（內建語言選擇器與 Android 單一應用程式語言設定）、淺色／深色模式與 Material You

## 支援環境

Manager 適用於 Android 15（API 35）以上裝置（`targetSdk 37`），本身不需要 root 或 Vector。各應用程式的系統需求與啟用條件請參閱各自的 README。若下載的 APK 需要較新的 Android 版本，會顯示為系統不支援。

## 支援語言

應用程式介面支援以下 **10 種語言**：

- English (`en`)、日本語 (`ja`)、한국어 (`ko`)、简体中文 (`zh-CN`)、繁體中文 (`zh-TW`)、Русский (`ru`)、Português (Brasil) (`pt-BR`)、Bahasa Indonesia (`id`)、Türkçe (`tr`)、Español (`es`)

預設會跟隨系統語言。你可以透過右上角選單的 **語言** 選擇器，或在 Android 13 以上的 **設定 → 應用程式 → OneUI Mods Manager → 語言** 個別切換本應用程式的顯示語言。

## 安裝與更新

請從 [GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest) 安裝最新的已簽署 `*-release.apk`（V2/V3 簽署）。OneUI Mods Manager 及多數 OneUI-Mods 應用程式皆以穩定版發佈為主。

[OneUI Mods 專用 F-Droid 儲存庫](https://oneui-mods.github.io/fdroid/) 提供與 GitHub 版本相同簽署的鏡像 APK。由於鏡像同步可能需要時間，若想第一時間取得最新版，請使用 OneUI Mods Manager 或各應用程式的 GitHub Releases。

- **個別安裝或更新**：於 **應用程式** 分頁選取目標，確認更新內容後下載並安裝 APK。
- **批次更新**：於 **更新** 分頁點選 **批次下載更新**，完成後再點選 **依序安裝已就緒的更新**。

### 選擇安裝程式

可在 **設定 → 安裝程式** 中選擇安裝方式：

- **預設** 使用 Android 內建安裝程式。首次使用請在 Android 設定中開啟 **允許來自此來源的應用程式**。
- **Shizuku／root／Sui** 會先確認權限再儲存設定；未偵測到的 Shizuku／Sui 不會顯示。批次更新通常會略過逐一確認畫面並依序自動安裝。
- **第三方安裝程式** 可指定特定應用程式，或於每次安裝時選擇。

### 特定應用程式步驟

- 安裝 **Galaxy Shutter Mute** 時，請於確認畫面選擇 root、Shizuku 或 Sui。安裝成功後會在同一設定檔中自動授予修改系統設定所需權限；若已安裝但缺少權限，請在詳細畫面點選 **授予必要權限**。
- **更換套件名稱的模組** 若仍留有舊版，會顯示 **遷移至新版** 或 **舊版仍存在**。安裝新版前請先在 Vector 停用舊模組，確認新版運作正常後再於詳細畫面點選 **解除安裝舊版**。

模組更新後所需的重新載入步驟請依各應用程式說明操作。Manager 不會自動重新啟動裝置。

## 設定

- **設定 → 包含預覽版更新** 預設開啟。關閉後僅會顯示穩定版更新候選；已安裝的預覽版不會被自動降級回舊穩定版。
- **設定 → 外觀 → Material You** 開啟後可透過 Material 3 Dynamic Color 依桌布套用動態色彩（支援裝置預設開啟）；關閉或不支援時使用標準藍色主題。
- **設定 → 授權條款** 可一次搜尋並檢視、複製本應用程式與各開放原始碼函式庫的授權全文。

## 目錄與更新檢查

公開目錄 [`catalog/apps.json`](../catalog/apps.json) 登錄了包含 `Galaxy Codec Tools` 在內全部 30 款應用程式的名稱、套件名稱、儲存庫與簽署憑證 SHA-256。新增應用程式或變更套件名稱無須更新 Manager 即可套用。

點選 **檢查更新** 會更新目錄，並比對本機已安裝版本與各專案的 GitHub Releases，取得版本、更新日誌、發佈日期、預覽版標記、APK 與 `release-metadata.json`。當發佈附帶 `release-metadata.json` 時，會自動驗證 `versionCode`、簽署憑證與 SHA-256 以準確判斷更新。透過 ETag 確認無變更時（HTTP 304）會沿用快取資料。

開啟應用程式時，若距上次成功檢查已超過 6 小時會自動檢查更新，可於 **設定 → 開啟時檢查更新** 關閉。不進行背景定時輪詢；離線時使用快取資料，初次下載前顯示內建目錄。

## 網路與隱私

僅從 GitHub 下載公開目錄、發佈資訊與 APK，無須登入 GitHub。若要提高 API 速率限制，可於 **設定 → GitHub 權杖** 填入僅具公開儲存庫讀取權限的個人存取權杖；達上限時會顯示可重試時間。

已安裝應用程式檢查完全於裝置本機進行，不會上傳清單或設定，亦無任何分析追蹤或廣告。

## 限制

- 僅支援收錄於 OneUI-Mods 目錄的應用程式。
- 無法唯一辨識可驗證 APK 的發佈版本會略過處理。
- 無法確認 SHA-256 或簽署憑證不符的 APK 無法安裝。
- 中斷的下載會重新開始。
- 附帶 `release-metadata.json` 的發佈即使 `versionName` 相同，也能透過 `versionCode` 偵測更新；無中繼資料的舊版仍以標籤比對，特殊格式可能保留判定。下載後的 APK 一律會在裝置端重新驗證套件名稱、簽署憑證、SHA-256 與實際 `versionCode`。
- 依裝置或安裝程式規格，可能需要額外確認操作。

## 開發與授權

正式版建置透過 R8 縮減程式碼與資源、`localeFilters` 僅保留支援的 10 種語言、停用 V1 簽署（僅 V2/V3 簽署）並移除多餘中繼資料以縮減 APK 大小。

[開發者文件（日文）](development.md) · [加入目錄（日文）](development.md#カタログ) · [建置環境](build-environment.md) · [發佈指南（日文）](releasing.md)

本程式採用 [MIT License](../LICENSE) 釋出。

## 支持開發

如果這個專案對你有幫助，歡迎透過 [GitHub Sponsors](https://github.com/sponsors/ryuya0124) 支持我的開發工作。

[![支持開發](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
