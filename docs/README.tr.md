# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · Türkçe · [Español](README.es.md)

OneUI Mods Manager, OneUI-Mods uygulamalarını listeleyen ve doğrudan GitHub Releases üzerinden yükleyip güncelleyen bir Android uygulamasıdır. Genel katalogda **Galaxy Codec Tools** dahil **30 uygulama** yer alır.

## Özellikler

- Katalogdaki tüm 30 uygulamayı (`Galaxy Codec Tools` dahil) ad, açıklama veya paket adına göre arama ve kurulum durumuna göre filtreleme
- Güncellemeleri paralel olarak denetleme (varsayılan en fazla 4, GitHub belirteciyle en fazla 6 eşzamanlı)
- Sürüm notlarını inceleyerek tekli veya toplu güncelleme yapma
- `release-metadata.json` otomatik doğrulaması ile yüklemeden önce APK paket adı, imza sertifikası, SHA-256 ve `versionCode` kontrolü
- 10 dilde arayüz (uygulama içi dil seçici ve Android uygulama bazlı dil ayarı), açık/koyu tema ve Material You desteği

## Gereksinimler

Manager, Android 15 (API 35) ve üzeri cihazlarda (`targetSdk 37`) root veya Vector gerektirmeden çalışır. Her uygulamanın OS ve kurulum gereksinimleri için kendi README dosyasına bakın. İndirilen APK cihazınızdan daha yeni bir Android sürümü gerektiriyorsa uyumsuzluk uyarısı gösterilir.

## Desteklenen diller

Uygulama arayüzü **10 dili** destekler:

- English (`en`), 日本語 (`ja`), 한국어 (`ko`), 简体中文 (`zh-CN`), 繁體中文 (`zh-TW`), Русский (`ru`), Português (Brasil) (`pt-BR`), Bahasa Indonesia (`id`), Türkçe (`tr`) ve Español (`es`).

Varsayılan olarak cihaz dili kullanılır. Yalnızca bu uygulamanın dilini değiştirmek için sağ üst menüdeki **Dil** seçeneğini veya Android 13+ **Ayarlar → Uygulamalar → OneUI Mods Manager → Dil** yolunu kullanabilirsiniz.

## Kurulum ve güncellemeler

[GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest) sayfasından en güncel imzalı `*-release.apk` (V2/V3 imzalı) dosyasını yükleyin. OneUI Mods Manager ve çoğu OneUI-Mods uygulaması ağırlıklı olarak kararlı sürümler yayımlar.

[OneUI Mods özel F-Droid deposu](https://oneui-mods.github.io/fdroid/), GitHub sürümüyle aynı imzaya sahip APK'ların yansısıdır. Eşitleme gecikebileceğinden en yeni sürümler için OneUI Mods Manager veya ilgili uygulamanın GitHub Releases sayfasını kullanın.

- **Tekil kurulum/güncelleme**: **Uygulamalar** sekmesinden hedefi seçin, sürüm notlarını okuyun ve APK'yı indirip yükleyin.
- **Toplu güncelleme**: **Güncellemeler** sekmesinde **Tüm güncellemeleri indir** düğmesine, ardından **Hazır güncellemeleri sırayla yükle** düğmesine dokunun.

### Yükleyici seçimi

**Ayarlar → Yükleyici** bölümünden kurulum yöntemini belirleyebilirsiniz:

- **Varsayılan**, Android'in yerleşik yükleyicisini kullanır. İlk kullanımda Android ayarlarından **Bu kaynaktan izin ver** seçeneğini açın.
- **Shizuku, root veya Sui** seçildiğinde izin doğrulaması yapılır; algılanmayan Shizuku/Sui gösterilmez. Toplu güncellemede uygulamalar genellikle ayrı onay ekranı olmadan sırayla yüklenir.
- **Üçüncü taraf yükleyiciler** ile belirli bir uygulama seçebilir veya her kurulumda seçim yapabilirsiniz.

### Uygulamaya özel adımlar

- **Galaxy Shutter Mute** kurulurken onay ekranında root, Shizuku veya Sui seçilir; kurulum başarılı olduğunda sistem ayarlarını değiştirme izni aynı profilde otomatik verilir. Yalnızca izin eksikse ayrıntılar ekranından **Gerekli izni ver** seçeneğine dokunun.
- **Paket adı değişen modüllerin** eski sürümü duruyorsa geçiş uyarısı gösterilir. Yeni sürümü yüklemeden önce Vector'da eski modülü devre dışı bırakın, yeni sürümü doğruladıktan sonra **Eski sürümü kaldır** düğmesini kullanın.

Modül güncellemeleri sonrası yeniden yükleme işlemleri için hedef uygulamanın yönergelerini izleyin. Manager cihazı asla otomatik yeniden başlatmaz.

## Ayarlar

- **Ayarlar → Önizleme sürümlerini dahil et** varsayılan olarak açıktır. Kapatıldığında yalnızca kararlı sürümler önerilir; kurulu bir önizleme sürümü otomatik olarak eski bir kararlı sürüme düşürülmez.
- **Ayarlar → Görünüm → Material You**, desteklenen cihazlarda duvar kağıdına göre Material 3 Dynamic Color uygular (varsayılan açık). Kapalıysa veya desteklenmiyorsa standart mavi tema kullanılır.
- **Ayarlar → Lisanslar**, uygulama ve açık kaynak kütüphane lisanslarını tek ekranda arayıp tam metni kopyalamanızı sağlar.

## Katalog ve güncelleme denetimi

Genel katalog [`catalog/apps.json`](../catalog/apps.json), `Galaxy Codec Tools` dahil tüm 30 uygulamanın adını, paket adını, deposunu ve imza sertifikası SHA-256 parmak izini içerir. Yeni uygulamalar ve paket değişiklikleri Manager güncellenmeden yansır.

**Güncellemeleri denetle** düğmesi kataloğu yeniler ve kurulu sürümleri GitHub Releases ile karşılaştırır. Sürümde `release-metadata.json` bulunuyorsa `versionCode`, imza sertifikası ve SHA-256 otomatik doğrulanır. ETag denetiminde değişiklik yoksa (HTTP 304) önbellekteki bilgiler yeniden kullanılır.

Son başarılı denetimden en az 6 saat geçtiyse açılışta otomatik kontrol yapılır (**Ayarlar → Açılışta güncelleme denetle** ile kapatılabilir). Arka planda periyodik kontrol yapılmaz.

## Ağ erişimi ve gizlilik

Uygulama yalnızca GitHub'dan genel kataloğu, sürüm bilgilerini ve APK'ları indirir; GitHub oturumu gerekmez. API sınırını artırmak için **Ayarlar → GitHub belirteci** altına yalnızca genel depo okuma izinli kişisel erişim belirteci ekleyebilirsiniz.

Kurulu uygulamaların kontrolü tamamen cihazda yapılır; uygulama listeniz veya ayarlarınız gönderilmez. Analitik veya reklam yoktur.

## Sınırlamalar

- Yalnızca OneUI-Mods kataloğundaki uygulamalar desteklenir.
- Doğrulanabilir tek bir APK'sı belirlenemeyen sürümler atlanır.
- SHA-256 doğrulanamayan veya sertifikası uyuşmayan APK'lar yüklenemez.
- Kesintiye uğrayan indirmeler baştan başlar.
- `release-metadata.json` içeren sürümlerde `versionName` aynı kalsa bile `versionCode` ile güncelleme algılanır; meta verisi olmayan eski sürümlerde etiket karşılaştırması yapılır. İndirilen her APK yerel olarak paket adı, sertifika, SHA-256 ve gerçek `versionCode` açısından yeniden doğrulanır.
- Bazı cihaz veya yükleyiciler ek onay adımları gerektirebilir.

## Geliştirme ve lisans

Yayın derlemeleri R8 kod/kaynak küçültme, 10 desteklenen dil için `localeFilters`, V1 imzasını devre dışı bırakma (yalnızca V2/V3) ve gereksiz meta verilerin kaldırılmasıyla APK boyutunu küçük tutar.

[Geliştirici kılavuzu (Japonca)](development.md) · [Kataloğa uygulama ekleme (Japonca)](development.md#カタログ) · [Derleme ortamı](build-environment.md) · [Yayın kılavuzu (Japonca)](releasing.md)

Uygulama [MIT License](../LICENSE) altında sunulmaktadır.

## Geliştirmeye destek olun

Bu projeyi yararlı bulduysanız çalışmalarıma [GitHub Sponsors](https://github.com/sponsors/ryuya0124) üzerinden destek olabilirsiniz.

[![Geliştirmeye destek olun](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
