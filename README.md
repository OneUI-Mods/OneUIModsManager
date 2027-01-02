# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

日本語 · [English](README.en.md) · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

OneUI-Modsのアプリを一覧で確認し、各アプリのGitHub Releasesからインストール・更新できるAndroidアプリです。公開カタログには **`Galaxy Codec Tools`** を含む全30アプリを登録しています。

## できること

- 公開カタログに登録された全30アプリ（`Galaxy Codec Tools` ほか）をアプリ名・説明・パッケージ名で検索し、インストール済み／未インストールで絞り込み
- アプリの更新を並列で確認（通常は最大4件、GitHubトークン設定時は最大6件）
- 変更内容を確認して、個別更新またはまとめ更新を選択
- `release-metadata.json` の自動検証に対応し、インストール前にAPKのパッケージ名・署名証明書・SHA-256・`versionCode` を照合
- 10言語のUI（アプリ内言語ピッカー・Androidのアプリ別言語設定に対応）とライト／ダークモード・Material Youに対応

## 対応環境

ManagerはAndroid 15（API 35）以降で使えます（`targetSdk 37`）。root・Vectorは不要です。各アプリの対応OSと導入条件は、それぞれのREADMEを確認してください。ダウンロードしたAPKが端末より新しいAndroidを必要とする場合は、OS非対応と表示します。

## 対応言語

アプリUIは以下の **10言語** に対応しています。

- English (`en`) / 日本語 (`ja`) / 한국어 (`ko`) / 简体中文 (`zh-CN`) / 繁體中文 (`zh-TW`) / Русский (`ru`) / Português (Brasil) (`pt-BR`) / Bahasa Indonesia (`id`) / Türkçe (`tr`) / Español (`es`)

初期設定では端末の言語に従います。画面右上のメニュー **「言語」** のアプリ内ピッカー、または Android 13 以降の **システム設定 → アプリ → OneUI Mods Manager → 言語** から、アプリ単位で表示言語を切り替えられます。

## 導入と更新

[GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)から最新の署名済み `*-release.apk`（V2/V3署名）をインストールしてください。OneUI Mods ManagerおよびOneUI-Modsの多くのアプリは安定版を中心に配布しています。

[OneUI Mods専用F-Droidリポジトリ](https://oneui-mods.github.io/fdroid/)は、GitHub版と同じ署名のAPKを配布するミラーです。同期に時間がかかる場合があるため、最新版をいち早く入手するにはOneUI Mods Managerまたは各アプリのGitHub Releasesをご利用ください。

- **個別に導入・更新する場合**は、「アプリ」で対象を選び、変更内容を確認してAPKをダウンロードし、インストールします。
- **まとめて更新する場合**は、「更新」で「更新をまとめてダウンロード」を押し、完了後に「準備済みの更新を順にインストール」を押します。

### インストーラーの選択

「設定 → インストーラー」でインストール方法を選べます。

- **デフォルト**ではAndroid標準のインストーラーを使います。初回はAndroidの設定で「この提供元を許可」をオンにしてください。
- **Shizuku／root／Sui** を選ぶと、権限を確認してから設定を保存します。未検出のShizuku／Suiは表示されません。まとめ更新では通常、アプリごとの確認画面を省いて順に自動インストールします。
- **サードパーティ製インストーラー**は、特定のアプリを指定するか、インストールのたびに選択できます。

### 個別の導入手順

- **Galaxy Shutter Mute** のインストール時は、確認画面でroot・Shizuku・Suiのいずれかを選びます。インストールに成功すると、同じプロファイルでシステム設定の変更に必要な権限を自動で付与します。導入済みで権限だけが不足している場合は、詳細画面の「必要な権限を付与」を押してください。
- **パッケージ名が変わったモジュール**の旧版が残っていると、「新版へ移行」または「旧版が残っています」と表示されます。新版の導入前にVectorで旧モジュールを無効にし、新版の動作確認後に詳細画面の「旧版をアンインストール」を押してください。

モジュールの更新後に必要な再読み込みは、対象アプリの案内に従ってください。Managerが端末を自動で再起動することはありません。

## 設定

- **設定 → 実験版の更新を含める**は既定でオンです。オフにすると、安定版だけが更新候補になります。導入済みの実験版を古い安定版へ自動で戻すことはありません。
- **設定 → 外観 → Material You** をオンにすると、Material 3 Dynamic Colorで壁紙に合わせたダイナミックカラーを使えます。対応端末では既定でオンです。オフにした場合や非対応端末では標準のブルーテーマを使います。
- **設定 → ライセンス**では、アプリ本体と使用しているオープンソースライブラリのライセンスをまとめて確認できます。名前・ライセンス・IDで検索し、本文を閲覧・コピーできます。

## アプリ一覧と更新確認

公開カタログ[`catalog/apps.json`](catalog/apps.json)には、`Galaxy Codec Tools` を含む全30アプリのアプリ名、パッケージ名、リポジトリ、署名証明書のSHA-256などを登録しています。アプリの追加やパッケージ名の変更は、Managerを更新せずに反映されます。

「更新を確認」を押すと、カタログを更新し、各アプリのGitHub Releasesとインストール済みのバージョンを比較します。バージョン、変更内容、公開日、実験版の区分、APK、`release-metadata.json` は各リリースから取得します。リリースに `release-metadata.json` が添付されている場合は、`versionCode`・署名証明書・SHA-256を自動検証して更新を正確に判定します。ETagを使った確認で変更がない場合（HTTP 304）は、保存済みのリリース情報を再利用します。

起動時の自動確認は、前回の確認が正常に完了してから6時間以上経過したときに行います。「設定 → 起動時に更新を確認」でオフにできます。バックグラウンドでの定期確認は行いません。オフライン時は前回取得した情報を使い、初回の取得前は同梱のカタログを表示します。

## 通信とプライバシー

GitHubから公開カタログ・リリース情報・APKを取得します。GitHubへのログインは不要です。APIの利用上限を引き上げたい場合は、「設定 → GitHubトークン」に個人アクセストークン（公開リポジトリの読み取り権限のみ）を設定できます。上限に達した場合は再試行できる時刻を表示します。

インストール済みアプリの判定は端末内で行い、アプリ一覧や設定は送信しません。利用状況の解析・広告はありません。

## 制限

- OneUI-Modsのカタログに登録されたアプリが対象です。
- 検証可能なAPKを1つに特定できないリリースは対象外です。
- SHA-256を確認できないAPKや、署名証明書が一致しないAPKはインストールできません。
- 中断したダウンロードは最初からやり直します。
- `release-metadata.json` が添付されたリリースでは、表示バージョン（`versionName`）が同じでも `versionCode` で更新を判定できます。メタデータがない旧リリースはタグで比較し、特殊な表記では判定を保留する場合があります。ダウンロード後は常に端末内でパッケージ名・署名証明書・SHA-256・実際の `versionCode` を再検証します。
- 端末やインストーラーの仕様により、追加の確認操作が必要な場合があります。

## 開発・ライセンス

リリースビルドでは、R8でコードとリソースを縮小し、`localeFilters` で対応10ロケールのみを収録、V1署名を無効化（V2/V3署名のみ）して不要なメタデータを除外することで配布APKを軽量化しています。

[開発者向けドキュメント](docs/development.md) · [カタログへの登録](docs/development.md#カタログ) · [ビルド環境](docs/build-environment.md) · [リリース手順](docs/releasing.md)

本体は[MIT License](LICENSE)で公開しています。

## 開発を応援する

このプロジェクトが役に立ったら、[GitHub Sponsors](https://github.com/sponsors/ryuya0124) で開発を応援していただけるとうれしいです。

[![開発を応援する](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
