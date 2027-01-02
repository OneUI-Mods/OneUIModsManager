# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · Español

OneUI Mods Manager es una aplicación de Android para explorar, instalar y actualizar las apps de OneUI-Mods directamente desde GitHub Releases. El catálogo público reúne actualmente **30 aplicaciones**, incluido **Galaxy Codec Tools**.

## Funciones

- Busca entre las 30 aplicaciones del catálogo (incluido `Galaxy Codec Tools`) por nombre, descripción o nombre de paquete y filtra por estado de instalación.
- Comprueba actualizaciones en paralelo (hasta 4 apps a la vez, o hasta 6 con un token de GitHub).
- Consulta las notas de la versión y actualiza de forma individual o por lotes.
- Verificación automática mediante `release-metadata.json`, comprobando el nombre de paquete, certificado de firma, SHA-256 y `versionCode` de cada APK antes de instalarlo.
- Interfaz en 10 idiomas (selector integrado en la app y ajuste de idioma por aplicación de Android), modo claro/oscuro y Material You.

## Requisitos

Manager funciona en Android 15 (API 35) o posterior (`targetSdk 37`) sin root ni Vector. Consulta el README de cada aplicación para conocer sus requisitos de sistema e instalación. Si un APK descargado exige una versión más reciente de Android, Manager lo marca como incompatible.

## Idiomas compatibles

La interfaz está disponible en **10 idiomas**:

- English (`en`), 日本語 (`ja`), 한국어 (`ko`), 简体中文 (`zh-CN`), 繁體中文 (`zh-TW`), Русский (`ru`), Português (Brasil) (`pt-BR`), Bahasa Indonesia (`id`), Türkçe (`tr`) y Español (`es`).

De forma predeterminada sigue el idioma del dispositivo. Puedes cambiar solo el idioma de Manager desde el menú **Idioma** en la esquina superior derecha o en **Ajustes → Aplicaciones → OneUI Mods Manager → Idioma** en Android 13+.

## Instalación y actualizaciones

Instala el último `*-release.apk` firmado (firma V2/V3) desde [GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest). OneUI Mods Manager y la mayoría de las apps de OneUI-Mods publican principalmente versiones estables.

El [repositorio F-Droid dedicado de OneUI Mods](https://oneui-mods.github.io/fdroid/) replica los APK con las mismas firmas originales de GitHub. La sincronización puede demorarse; para obtener las novedades al instante, utiliza OneUI Mods Manager o el GitHub Releases de cada app.

- **Instalar o actualizar una app**: selecciónala en **Apps**, revisa las notas de la versión, descarga e instala el APK.
- **Actualizar varias apps**: en **Actualizaciones**, pulsa **Descargar todas las actualizaciones** y, al terminar, **Instalar actualizaciones listas en orden**.

### Selección de instalador

Configura el método en **Ajustes → Instalador**:

- **Predeterminado** usa el instalador integrado de Android. La primera vez, activa **Permitir desde esta fuente** en los ajustes del sistema.
- **Shizuku, root o Sui** comprueban los permisos antes de guardar la opción; Shizuku y Sui solo aparecen si se detectan. En actualizaciones por lotes, normalmente se instalan en orden sin confirmación individual.
- **Instaladores de terceros** permiten fijar una app específica o elegir una cada vez.

### Pasos específicos por aplicación

- Para **Galaxy Shutter Mute**, elige root, Shizuku o Sui en la pantalla de confirmación. Al completarse la instalación, Manager concede automáticamente el permiso para modificar ajustes del sistema en el mismo perfil. Si ya está instalada pero falta el permiso, pulsa **Conceder permiso necesario** en su ficha.
- **Los módulos con nuevo nombre de paquete** muestran un aviso si permanece la versión anterior. Desactiva el módulo antiguo en Vector antes de instalar el nuevo, verifica su funcionamiento y después pulsa **Desinstalar versión anterior**.

Sigue las indicaciones de cada módulo para recargarlo tras actualizar. Manager nunca reinicia el dispositivo automáticamente.

## Ajustes

- **Ajustes → Incluir versiones preliminares** está activado de forma predeterminada. Desactívalo para ver solo candidatos estables. Manager nunca degrada automáticamente una versión preliminar instalada a una estable anterior.
- **Ajustes → Apariencia → Material You** aplica Material 3 Dynamic Color según tu fondo de pantalla (activado por defecto en dispositivos compatibles). Si está desactivado o no es compatible, se usa el tema azul estándar.
- **Ajustes → Licencias** muestra las licencias de Manager y de sus bibliotecas de código abierto con búsqueda y copia del texto completo.

## Catálogo y comprobación de actualizaciones

El catálogo público [`catalog/apps.json`](../catalog/apps.json) incluye las 30 apps (entre ellas `Galaxy Codec Tools`) con nombre, paquete, repositorio y huella SHA-256 del certificado de firma. Las apps nuevas y cambios de paquete se reflejan sin actualizar Manager.

Pulsa **Comprobar actualizaciones** para refrescar el catálogo y comparar las versiones instaladas con GitHub Releases. Cuando se adjunta `release-metadata.json`, Manager valida automáticamente `versionCode`, certificado de firma y SHA-256. Con ETag (HTTP 304) se reutiliza la caché local.

La comprobación automática al abrir ocurre si han pasado al menos 6 horas desde la última comprobación correcta (desactivable en **Ajustes → Comprobar al abrir la app**). No realiza sondeos periódicos en segundo plano.

## Red y privacidad

Manager descarga de GitHub solo el catálogo público, datos de lanzamientos y APK, sin necesidad de iniciar sesión. Para ampliar el límite de la API, puedes añadir un token personal con permiso de solo lectura para repositorios públicos en **Ajustes → Token de GitHub**.

La detección de apps instaladas es totalmente local y nunca se envían tu lista de apps ni tus ajustes. No hay analíticas ni anuncios.

## Limitaciones

- Solo se admiten aplicaciones incluidas en el catálogo de OneUI-Mods.
- Se omiten los lanzamientos en los que no pueda identificarse un único APK verificable.
- No se pueden instalar APK cuyo SHA-256 no pueda verificarse o cuyo certificado no coincida.
- Las descargas interrumpidas se reinician desde el principio.
- Con `release-metadata.json`, las actualizaciones se detectan mediante `versionCode` aunque `versionName` no cambie; los lanzamientos antiguos sin metadatos se comparan por etiqueta. Todo APK descargado se vuelve a verificar localmente por paquete, certificado, SHA-256 y `versionCode` real.
- Algunos dispositivos o instaladores pueden requerir pasos de confirmación adicionales.

## Desarrollo y licencia

Las compilaciones de lanzamiento utilizan R8 para reducir código y recursos, `localeFilters` limitado a los 10 idiomas compatibles, firma V1 desactivada (solo V2/V3) y eliminación de metadatos innecesarios.

[Guía de desarrollo (japonés)](development.md) · [Añadir apps al catálogo (japonés)](development.md#カタログ) · [Entorno de compilación](build-environment.md) · [Guía de publicación (japonés)](releasing.md)

Disponible bajo la [MIT License](../LICENSE).

## Apoya el desarrollo

Si este proyecto te resulta útil, puedes apoyar mi trabajo a través de [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoya el desarrollo](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
