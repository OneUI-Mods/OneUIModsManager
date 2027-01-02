# OneUI Mods Manager

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/OneUIModsManager?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/OneUIModsManager/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/OneUIModsManager/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/OneUIModsManager/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/OneUIModsManager?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest)
![Android 15+](https://img.shields.io/badge/Android-15%2B-168454?style=flat-square&logo=android&logoColor=white)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · Português (Brasil) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

O OneUI Mods Manager é um aplicativo Android para navegar, instalar e atualizar os aplicativos do OneUI-Mods diretamente pelo GitHub Releases. O catálogo público reúne atualmente **30 aplicativos**, incluindo o **Galaxy Codec Tools**.

## Recursos

- Pesquise todos os 30 aplicativos do catálogo (incluindo `Galaxy Codec Tools`) por nome, descrição ou nome do pacote e filtre por status de instalação.
- Verifique atualizações em paralelo (até 4 apps por vez, ou até 6 com um token do GitHub).
- Leia as notas de lançamento e atualize aplicativos individualmente ou em lote.
- Verificação automática via `release-metadata.json`, conferindo nome do pacote, certificado de assinatura, SHA-256 e `versionCode` antes da instalação.
- Interface em 10 idiomas (seletor interno no app e configuração por aplicativo do Android), tema claro/escuro e Material You.

## Requisitos

O Manager funciona no Android 15 (API 35) ou superior (`targetSdk 37`) sem root nem Vector. Consulte o README de cada aplicativo para ver seus requisitos de sistema e instalação. Se um APK exigir uma versão mais recente do Android, o Manager sinaliza a incompatibilidade.

## Idiomas suportados

A interface oferece suporte a **10 idiomas**:

- English (`en`), 日本語 (`ja`), 한국어 (`ko`), 简体中文 (`zh-CN`), 繁體中文 (`zh-TW`), Русский (`ru`), Português (Brasil) (`pt-BR`), Bahasa Indonesia (`id`), Türkçe (`tr`) e Español (`es`).

Por padrão, o app segue o idioma do dispositivo. Você pode alterar apenas o idioma do Manager pelo menu **Idioma** no canto superior direito ou em **Configurações → Aplicativos → OneUI Mods Manager → Idioma** no Android 13+.

## Instalação e atualizações

Instale o `*-release.apk` assinado mais recente (assinatura V2/V3) em [GitHub Releases](https://github.com/OneUI-Mods/OneUIModsManager/releases/latest). O OneUI Mods Manager e a maioria dos apps do OneUI-Mods são distribuídos principalmente em versões estáveis.

O [repositório F-Droid dedicado do OneUI Mods](https://oneui-mods.github.io/fdroid/) espelha os APKs com as mesmas assinaturas do GitHub. Como a sincronização pode levar algum tempo, use o OneUI Mods Manager ou o GitHub Releases de cada app para obter novidades imediatamente.

- **Instalar ou atualizar um app**: selecione-o em **Apps**, leia as notas da versão, baixe e instale o APK.
- **Atualizar vários apps**: em **Atualizações**, toque em **Baixar todas as atualizações** e, ao concluir, toque em **Instalar atualizações prontas em ordem**.

### Escolha do instalador

Escolha o método em **Configurações → Instalador**:

- **Padrão** usa o instalador nativo do Android. Na primeira vez, ative **Permitir desta fonte** nas configurações do sistema.
- **Shizuku, root ou Sui** verificam a permissão antes de salvar a opção; Shizuku e Sui só aparecem quando detectados. Em atualizações em lote, a instalação costuma ocorrer em sequência sem confirmações por app.
- **Instaladores de terceiros** permitem escolher um app específico ou selecionar a cada instalação.

### Etapas específicas por app

- Para o **Galaxy Shutter Mute**, escolha root, Shizuku ou Sui na tela de confirmação. Após a instalação, o Manager concede automaticamente a permissão para alterar configurações do sistema no mesmo perfil. Se já estiver instalado sem essa permissão, toque em **Conceder permissão necessária** na tela de detalhes.
- **Módulos com novo nome de pacote** exibem aviso se a versão antiga ainda estiver instalada. Desative o módulo antigo no Vector antes de instalar o novo, confirme o funcionamento e depois toque em **Desinstalar versão anterior**.

Siga as instruções de cada módulo para recarregar processos após atualizar. O Manager nunca reinicia o dispositivo automaticamente.

## Configurações

- **Configurações → Incluir versões de prévia** fica ativada por padrão. Desative para ver apenas versões estáveis. O Manager nunca faz downgrade automático de uma prévia instalada para uma versão estável mais antiga.
- **Configurações → Aparência → Material You** aplica o Material 3 Dynamic Color com base no papel de parede (ativado por padrão em dispositivos compatíveis). Quando desativado ou indisponível, usa o tema azul padrão.
- **Configurações → Licenças** reúne as licenças do app e das bibliotecas de código aberto com busca e cópia do texto completo.

## Catálogo e verificação de atualizações

O catálogo público [`catalog/apps.json`](../catalog/apps.json) lista todos os 30 aplicativos (incluindo `Galaxy Codec Tools`) com nome, pacote, repositório e impressão digital SHA-256 do certificado de assinatura. Novos apps e trocas de pacote chegam sem precisar atualizar o Manager.

Toque em **Verificar atualizações** para atualizar o catálogo e comparar as versões instaladas com o GitHub Releases. Quando `release-metadata.json` está anexado à release, o Manager valida automaticamente `versionCode`, certificado de assinatura e SHA-256. Com ETag (HTTP 304), os dados em cache são reaproveitados.

A verificação automática na abertura ocorre quando passam pelo menos 6 horas desde a última verificação bem-sucedida (pode ser desativada em **Configurações → Verificar ao abrir o app**). Não há verificações periódicas em segundo plano.

## Rede e privacidade

O app baixa do GitHub apenas o catálogo público, informações de releases e APKs, sem exigir login. Para aumentar o limite da API, é possível informar um token pessoal somente leitura para repositórios públicos em **Configurações → Token do GitHub**.

A verificação de apps instalados ocorre localmente; nenhuma lista de apps ou configuração é enviada. Não há telemetria nem anúncios.

## Limitações

- Apenas aplicativos registrados no catálogo do OneUI-Mods são suportados.
- Releases sem um único APK verificável são ignoradas.
- APKs sem SHA-256 verificável ou com certificado incompatível não podem ser instalados.
- Downloads interrompidos reiniciam do início.
- Com `release-metadata.json`, atualizações são detectadas por `versionCode` mesmo sem mudar `versionName`; releases antigas sem metadados usam comparação de tags. Todo APK baixado é revalidado localmente quanto a pacote, certificado, SHA-256 e `versionCode` real.
- Alguns dispositivos ou instaladores podem exigir confirmações extras.

## Desenvolvimento e licença

As compilações de lançamento usam R8 para reduzir código e recursos, `localeFilters` limitado aos 10 idiomas suportados, assinatura V1 desativada (apenas V2/V3) e remoção de metadados desnecessários.

[Guia de desenvolvimento (japonês)](development.md) · [Adicionar apps ao catálogo (japonês)](development.md#カタログ) · [Ambiente de build](build-environment.md) · [Guia de release (japonês)](releasing.md)

Distribuído sob a [MIT License](../LICENSE).

## Apoie o desenvolvimento

Se este projeto é útil para você, considere apoiar meu trabalho pelo [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoie o desenvolvimento](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
