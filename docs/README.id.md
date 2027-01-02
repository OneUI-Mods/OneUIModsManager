# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · Bahasa Indonesia · [Türkçe](README.tr.md) · [Español](README.es.md)

OneUI Mods Manager adalah aplikasi Android untuk menelusuri, memasang, dan memperbarui aplikasi OneUI-Mods langsung dari GitHub Releases. Katalog publik saat ini mencakup **30 aplikasi**, termasuk **Galaxy Codec Tools**.

## Fitur

- Cari seluruh 30 aplikasi katalog (termasuk `Galaxy Codec Tools`) berdasarkan nama, deskripsi, atau nama paket, serta filter menurut status pemasangan.
- Periksa pembaruan secara paralel (hingga 4 aplikasi sekaligus, atau hingga 6 dengan token GitHub).
- Baca catatan rilis lalu perbarui aplikasi satu per satu atau sekaligus.
- Mendukung verifikasi otomatis `release-metadata.json` dan memeriksa nama paket, sertifikat penandatanganan, SHA-256, serta `versionCode` APK sebelum pemasangan.
- Antarmuka 10 bahasa (pemilih bahasa dalam aplikasi & pengaturan bahasa per aplikasi Android), tema terang/gelap, serta Material You.

## Persyaratan

Manager berjalan di Android 15 (API 35) atau lebih baru (`targetSdk 37`) tanpa root maupun Vector. Periksa README masing-masing aplikasi untuk syarat OS dan pemasangan. Jika APK yang diunduh memerlukan versi Android lebih baru, Manager akan menandainya sebagai tidak kompatibel.

## Bahasa yang didukung

Antarmuka aplikasi mendukung **10 bahasa**:

- English (`en`), 日本語 (`ja`), 한국어 (`ko`), 简体中文 (`zh-CN`), 繁體中文 (`zh-TW`), Русский (`ru`), Português (Brasil) (`pt-BR`), Bahasa Indonesia (`id`), Türkçe (`tr`), dan Español (`es`).

Secara default aplikasi mengikuti bahasa perangkat. Anda dapat mengganti bahasa khusus untuk Manager melalui menu **Bahasa** di sudut kanan atas atau lewat **Setelan → Aplikasi → OneUI Mods Manager → Bahasa** di Android 13+.

## Pemasangan dan pembaruan

Pasang `*-release.apk` bertanda tangan terbaru (tanda tangan V2/V3) dari [GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest). OneUI Mods Manager dan sebagian besar aplikasi OneUI-Mods berfokus pada rilis stabil.

[Repositori F-Droid khusus OneUI Mods](https://oneui-mods.github.io/fdroid/) menyediakan cermin APK dengan tanda tangan yang sama seperti rilis GitHub. Sinkronisasi mungkin membutuhkan waktu, jadi gunakan OneUI Mods Manager atau GitHub Releases tiap aplikasi untuk versi terbaru secepat mungkin.

- **Pasang atau perbarui satu aplikasi**: pilih dari tab **Aplikasi**, tinjau catatan rilis, lalu unduh dan pasang APK.
- **Perbarui banyak aplikasi sekaligus**: pada tab **Pembaruan**, ketuk **Unduh semua pembaruan**, lalu ketuk **Pasang pembaruan siap secara berurutan** setelah selesai.

### Memilih pemasang

Pilih metode pemasangan di **Setelan → Pemasang**:

- **Default** memakai pemasang bawaan Android. Aktifkan **Izinkan dari sumber ini** di setelan Android saat pertama kali digunakan.
- **Shizuku, root, atau Sui** memverifikasi izin sebelum menyimpan pilihan; Shizuku/Sui hanya tampil jika terdeteksi. Pembaruan massal biasanya terpasang otomatis berurutan tanpa konfirmasi tiap aplikasi.
- **Pemasang pihak ketiga** memungkinkan memilih aplikasi tertentu atau memilih setiap kali memasang.

### Langkah khusus aplikasi

- Untuk **Galaxy Shutter Mute**, pilih root, Shizuku, atau Sui pada layar konfirmasi. Setelah pemasangan berhasil, Manager otomatis memberikan izin perubahan setelan sistem pada profil yang sama. Jika sudah terpasang namun izin kurang, ketuk **Berikan izin yang diperlukan** di halaman detail.
- **Modul dengan nama paket baru** menampilkan peringatan jika versi lama masih terpasang. Nonaktifkan modul lama di Vector sebelum memasang versi baru, pastikan versi baru berjalan baik, lalu ketuk **Hapus versi lama**.

Ikuti petunjuk masing-masing aplikasi untuk memuat ulang modul setelah pembaruan. Manager tidak pernah memulai ulang perangkat secara otomatis.

## Setelan

- **Setelan → Sertakan rilis pratinjau** aktif secara default. Matikan untuk hanya melihat kandidat rilis stabil. Manager tidak pernah menurunkan versi pratinjau yang sudah terpasang ke versi stabil yang lebih lama secara otomatis.
- **Setelan → Tampilan → Material You** menggunakan Material 3 Dynamic Color sesuai wallpaper (aktif default pada perangkat yang mendukung). Jika dimatikan atau tidak didukung, tema biru standar digunakan.
- **Setelan → Lisensi** menampilkan lisensi aplikasi dan pustaka sumber terbuka dalam satu tempat dengan fitur pencarian dan salin teks lengkap.

## Katalog dan pemeriksaan pembaruan

Katalog publik [`catalog/apps.json`](../catalog/apps.json) mencatat seluruh 30 aplikasi (termasuk `Galaxy Codec Tools`) beserta nama, nama paket, repositori, dan sidik jari SHA-256 sertifikat penandatanganan. Aplikasi baru dan perubahan nama paket muncul tanpa harus memperbarui Manager.

Ketuk **Periksa pembaruan** untuk menyegarkan katalog dan membandingkan versi terpasang dengan GitHub Releases. Jika `release-metadata.json` terlampir, Manager otomatis memverifikasi `versionCode`, sertifikat penandatanganan, dan SHA-256. Pengecekan ETag (HTTP 304) menggunakan kembali data cache bila tidak ada perubahan.

Pemeriksaan otomatis saat membuka aplikasi berjalan bila sudah berlalu minimal 6 jam sejak pemeriksaan sukses terakhir (dapat dimatikan di **Setelan → Periksa saat membuka aplikasi**). Tidak ada pemeriksaan berkala di latar belakang.

## Jaringan dan privasi

Manager hanya mengambil katalog publik, info rilis, dan APK dari GitHub tanpa perlu login. Untuk menaikkan batas API, Anda dapat menambahkan token akses pribadi dengan izin baca repositori publik di **Setelan → Token GitHub**.

Pengecekan aplikasi terpasang dilakukan secara lokal; daftar aplikasi dan setelan tidak pernah dikirim. Tidak ada analitik maupun iklan.

## Batasan

- Hanya mendukung aplikasi yang terdaftar di katalog OneUI-Mods.
- Rilis tanpa satu APK terverifikasi yang jelas akan dilewati.
- APK yang SHA-256-nya tidak dapat diverifikasi atau sertifikatnya tidak cocok tidak dapat dipasang.
- Unduhan yang terhenti akan dimulai ulang dari awal.
- Dengan `release-metadata.json`, pembaruan terdeteksi lewat `versionCode` meski `versionName` sama; rilis lama tanpa metadata dibandingkan lewat tag. Setiap APK yang diunduh selalu diverifikasi ulang secara lokal untuk nama paket, sertifikat, SHA-256, dan `versionCode` sebenarnya.
- Beberapa perangkat atau pemasang mungkin meminta konfirmasi tambahan.

## Pengembangan dan lisensi

Build rilis menggunakan penyusutan kode & sumber daya R8, `localeFilters` untuk 10 bahasa yang didukung, penonaktifan tanda tangan V1 (khusus V2/V3), serta penghapusan metadata tidak perlu agar ukuran APK tetap ringkas.

[Panduan pengembang (Jepang)](development.md) · [Menambahkan aplikasi ke katalog (Jepang)](development.md#カタログ) · [Lingkungan build](build-environment.md) · [Panduan rilis (Jepang)](releasing.md)

Dirilis di bawah [MIT License](../LICENSE).

## Dukung pengembangan

Jika proyek ini bermanfaat bagi Anda, Anda bisa mendukung pengembangannya melalui [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Dukung pengembangan](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
