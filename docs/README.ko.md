# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](../README.md) · [English](../README.en.md) · 한국어 · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

OneUI Mods Manager는 OneUI-Mods 앱 목록을 확인하고 각 앱의 GitHub Releases에서 바로 설치·업데이트할 수 있는 Android 앱입니다. 공개 카탈로그에는 **Galaxy Codec Tools**를 포함해 총 **30개 앱**이 등록되어 있습니다.

## 주요 기능

- 공개 카탈로그에 등록된 30개 앱(`Galaxy Codec Tools` 포함)을 이름·설명·패키지명으로 검색하고 설치 여부로 필터링
- 여러 앱의 업데이트를 병렬로 확인(기본 최대 4개, GitHub 토큰 설정 시 최대 6개)
- 변경 내역을 확인하고 개별 업데이트 또는 일괄 업데이트 선택
- `release-metadata.json` 자동 검증을 지원하며, 설치 전 APK의 패키지명·서명 인증서·SHA-256·`versionCode` 확인
- 10개 언어 UI(앱 내 언어 선택기 및 Android 앱별 언어 설정 지원), 라이트/다크 모드 및 Material You 지원

## 지원 환경

Manager는 Android 15(API 35) 이상(`targetSdk 37`)에서 동작하며 root나 Vector가 필요하지 않습니다. 각 앱의 지원 OS 및 설치 조건은 개별 README를 확인하세요. 다운로드한 APK가 기기보다 높은 Android 버전을 요구하면 OS 미지원으로 표시됩니다.

## 지원 언어

앱 UI는 다음 **10개 언어**를 지원합니다.

- English (`en`), 日本語 (`ja`), 한국어 (`ko`), 简体中文 (`zh-CN`), 繁體中文 (`zh-TW`), Русский (`ru`), Português (Brasil) (`pt-BR`), Bahasa Indonesia (`id`), Türkçe (`tr`), Español (`es`)

기본값은 기기 언어를 따릅니다. 앱 오른쪽 상단 메뉴의 **언어** 선택기 또는 Android 13 이상 **설정 → 애플리케이션 → OneUI Mods Manager → 언어**에서 앱 단독 언어를 변경할 수 있습니다.

## 설치 및 업데이트

[GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)에서 최신 서명된 `*-release.apk`(V2/V3 서명)를 설치하세요. OneUI Mods Manager와 대부분의 OneUI-Mods 앱은 안정 버전을 중심으로 배포됩니다.

[OneUI Mods 전용 F-Droid 저장소](https://oneui-mods.github.io/fdroid/)는 GitHub 릴리스와 동일한 서명의 APK를 제공하는 미러입니다. 동기화에 시간이 걸릴 수 있으므로 최신 버전을 가장 빠르게 받으려면 OneUI Mods Manager 또는 각 앱의 GitHub Releases를 이용하세요.

- **개별 설치·업데이트**: **앱** 탭에서 대상을 선택해 변경 내역을 확인한 뒤 APK를 다운로드하여 설치합니다.
- **일괄 업데이트**: **업데이트** 탭에서 **모든 업데이트 다운로드**를 누르고, 완료 후 **준비된 업데이트 순서대로 설치**를 누릅니다.

### 설치 프로그램 선택

**설정 → 설치 프로그램**에서 설치 방식을 고를 수 있습니다.

- **기본값**은 Android 기본 설치 프로그램을 사용합니다. 처음 사용할 때 Android 설정에서 **이 출처 허용**을 켜세요.
- **Shizuku / root / Sui**는 권한을 확인한 뒤 설정을 저장합니다. 감지되지 않은 Shizuku/Sui는 표시되지 않습니다. 일괄 업데이트 시 보통 앱별 확인 화면 없이 순서대로 자동 설치합니다.
- **서드파티 설치 프로그램**은 특정 앱을 지정하거나 설치할 때마다 선택할 수 있습니다.

### 앱별 추가 절차

- **Galaxy Shutter Mute** 설치 시 확인 화면에서 root, Shizuku, Sui 중 하나를 선택합니다. 설치에 성공하면 같은 프로필에서 시스템 설정 변경 권한을 자동으로 부여합니다. 이미 설치되어 있고 권한만 부족하다면 상세 화면의 **필요한 권한 부여**를 누르세요.
- **패키지명이 변경된 모듈**의 구버전이 남아 있으면 **새 앱으로 전환** 또는 **이전 버전 남아 있음**이 표시됩니다. 새 버전을 설치하기 전에 Vector에서 구버전 모듈을 비활성화하고, 새 버전 동작을 확인한 뒤 상세 화면의 **이전 버전 제거**를 누르세요.

모듈 업데이트 후 필요한 재로드는 해당 앱의 안내를 따르세요. Manager가 기기를 자동으로 재부팅하지는 않습니다.

## 설정

- **설정 → 프리뷰 릴리스 포함**은 기본 켜짐입니다. 끄면 안정 버전만 업데이트 후보로 표시됩니다. 이미 설치된 프리뷰 버전을 이전 안정 버전으로 자동 다운그레이드하지는 않습니다.
- **설정 → 외관 → Material You**를 켜면 Material 3 Dynamic Color로 배경화면에 맞춘 동적 색상이 적용됩니다. 지원 기기에서는 기본 켜짐이며, 끄거나 미지원 기기에서는 기본 블루 테마를 사용합니다.
- **설정 → 라이선스**에서 앱 본체와 오픈소스 라이브러리 라이선스를 한곳에서 검색하고 전문을 열람·복사할 수 있습니다.

## 앱 목록 및 업데이트 확인

공개 카탈로그 [`catalog/apps.json`](../catalog/apps.json)에는 `Galaxy Codec Tools`를 포함한 30개 앱의 이름, 패키지명, 저장소, 서명 인증서 SHA-256이 등록되어 있습니다. 새 앱 추가나 패키지명 변경은 Manager 업데이트 없이 반영됩니다.

**업데이트 확인**을 누르면 카탈로그를 갱신하고 각 앱의 GitHub Releases와 설치된 버전을 비교합니다. 버전, 변경 내역, 공개일, 프리뷰 여부, APK, `release-metadata.json`을 각 릴리스에서 가져옵니다. `release-metadata.json`이 첨부된 릴리스는 `versionCode`·서명 인증서·SHA-256을 자동 검증해 정확히 업데이트를 판별합니다. ETag 확인 결과 변경이 없으면(HTTP 304) 저장된 정보를 재사용합니다.

앱 실행 시 마지막 정상 확인으로부터 6시간 이상 지났으면 자동으로 업데이트를 확인합니다(**설정 → 앱 열 때 업데이트 확인**에서 끌 수 있음). 백그라운드 주기 확인은 하지 않으며, 오프라인에서는 캐시된 정보를 표시합니다.

## 네트워크 및 개인정보

GitHub에서 공개 카탈로그·릴리스 정보·APK를 내려받습니다. GitHub 로그인은 필요하지 않으며, API 한도를 높이려면 **설정 → GitHub 토큰**에 공개 저장소 읽기 전용 개인 액세스 토큰을 등록할 수 있습니다. 한도에 도달하면 재시도 가능 시각을 표시합니다.

설치된 앱 판별은 기기 내부에서만 수행하며 앱 목록이나 설정을 외부로 전송하지 않습니다. 분석 도구나 광고도 없습니다.

## 제한 사항

- OneUI-Mods 카탈로그에 등록된 앱만 지원합니다.
- 검증 가능한 단일 APK를 특정할 수 없는 릴리스는 건너뜁니다.
- SHA-256을 확인할 수 없거나 서명 인증서가 일치하지 않는 APK는 설치할 수 없습니다.
- 중단된 다운로드는 처음부터 다시 시작합니다.
- `release-metadata.json`이 첨부된 경우 표시 버전(`versionName`)이 같아도 `versionCode`로 업데이트를 감지합니다. 메타데이터가 없는 구 릴리스는 태그로 비교하며 특수 표기는 판정을 보류할 수 있습니다. 다운로드한 APK는 항상 기기 내에서 패키지명·서명 인증서·SHA-256·실제 `versionCode`를 재검증합니다.
- 기기나 설치 프로그램 정책에 따라 추가 확인 단계가 필요할 수 있습니다.

## 개발 및 라이선스

릴리스 빌드는 R8 코드·리소스 축소, `localeFilters`(10개 언어 한정), V1 서명 비활성화(V2/V3 전용), 불필요한 메타데이터 제거를 적용해 APK 크기를 줄였습니다.

[개발자 가이드 (일본어)](development.md) · [카탈로그 등록 (일본어)](development.md#カタログ) · [빌드 환경](build-environment.md) · [릴리스 가이드 (일본어)](releasing.md)

본 앱은 [MIT License](../LICENSE)로 배포됩니다.

## 개발 후원하기

이 프로젝트가 도움이 되었다면 [GitHub Sponsors](https://github.com/sponsors/ryuya0124)를 통해 개발을 후원해 주세요.

[![개발 후원하기](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
