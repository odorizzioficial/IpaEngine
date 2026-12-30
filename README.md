<div align="center">

<img src="docs/images/logo.svg" width="128" alt="Logo do IpaEngine">

# IpaEngine Beta

**Português (Brasil)** · [English](README.en.md)

**Rode apps de iOS no Android. Um toque, um app, cerca de 1,2 GB.**

Importe um `.ipa`, toque nele, e ele abre como qualquer app de Android.<br>
**Sem o iOS inteiro. Sem emulador. Sem fazenda de aparelhos. Sem TestFlight.** Só as partes do iOS que o seu app usa, rodando direto no seu celular.

### [Baixar o APK da beta](https://github.com/odorizzioficial/IpaEngine/releases/latest)

Versão beta não oficial, modificada por odorizzioficial.<br>
Projeto original: [IpaEngine, de Ma7moud3ly](https://github.com/Ma7moud3ly/IpaEngine).

[![Licença](https://img.shields.io/badge/licen%C3%A7a-GPL--3.0--or--later-blue.svg)](LICENSE)
![Plataforma](https://img.shields.io/badge/plataforma-Android%20arm64-3DDC84?logo=android&logoColor=white)
[![Baseado no iDroid](https://img.shields.io/badge/baseado%20no-iDroid%20v0.11.0-34C470)](https://github.com/tiann/iDroid)

<img src="docs/images/screen-install.png" width="23%" alt="Baixando o iOS do servidor da Apple: 33%, faltam cerca de 5 minutos">&nbsp;
<img src="docs/images/screen-empty.png" width="23%" alt="A tela inicial depois de instalar o iOS: motor desligado, 1,2 GB de armazenamento, nenhum app ainda">&nbsp;
<img src="docs/images/screen-home.png" width="23%" alt="A tela inicial: memória, processador, processos e armazenamento do motor, e dois apps importados">&nbsp;
<img src="docs/images/screen-app.png" width="23%" alt="Wonderous, um app Flutter para iPhone, rodando num Poco X3 NFC">

</div>

---

## Conteúdo

- [Instalar](#install)
- [O que a beta muda](#beta)
- [O problema](#problema)
- [O que muda em relação ao iDroid](#idroid)
- [Como o IpaEngine funciona](#como-funciona)
- [Recursos](#recursos)
- [Requisitos](#requirements)
- [Celulares testados](#testados)
- [Apps testados](#apps-testados)
- [Problemas conhecidos](#known-issues)
- [Estrutura](#estrutura)
- [Compilar](#compilar)
- [Documentação](#documentacao)
- [Créditos e licença](#creditos)

---

<a id="install"></a>

## Instalar

1. Baixe o APK em [Releases](https://github.com/odorizzioficial/IpaEngine/releases/latest) no seu celular Android e abra.
2. Abra a IpaEngine Beta e toque em **Baixar o iOS**. São 1,5 GB do servidor da Apple, então use Wi-Fi. Isso é feito uma vez só.
3. Toque em **Importar IPA**, escolha o seu `.ipa` e toque no app para abrir.

Não precisa de computador. Confira antes os [requisitos](#requirements). Em celulares mais simples, a instalação do iOS e
dos apps demora mais.

A beta instala ao lado do IpaEngine original, com os próprios apps e dados.

<a id="beta"></a>

## O que a beta muda

- **Português do Brasil** no app.
- **Permissão de notificação:** a pergunta aparece, e apps como o WhatsApp passam dessa tela.
- **Som nos jogos** com o celular no vibrar ou no silencioso, no volume de mídia.
- **Menos calor:** 60 Hz por padrão, com opção de 30, 120 e 144 Hz nas telas que têm essas taxas.
- **Baixar o iOS completo** nas configurações, para travar menos durante o uso.
- **Voltar duas vezes** seguidas sai do app.
- **Links** abrem no Android.
- **Espaço livre:** os apps recebem o valor certo.
- **Extensões dos apps** (em teste): o serviço do iOS que as inicia fica disponível.

Problema na beta? Fale com [odorizzioficial](https://github.com/odorizzioficial), não com o autor original.

<a id="problema"></a>

## O problema

Você cria apps para iOS, nativos, com Flutter, Kotlin Multiplatform ou React Native, mas não tem um Mac ou um iPhone para
testar. O IpaEngine roda o seu `.ipa` descriptografado num celular Android, até num antigo e com pouco espaço:
**sem o iOS inteiro, sem emulador, sem fazenda de aparelhos, sem TestFlight.**

O [iDroid](https://github.com/tiann/iDroid) roda o iOS inteiro no Android: ótimo para ter um iPhone completo, demais para
um app só. O IpaEngine roda apenas o seu app e as partes do iOS de que ele precisa:

- **Download menor:** 1,5 GB, não 11 GB
- **Menos espaço:** 3 GB livres, não 50 GB. O iOS em si ocupa 1,2 GB
- **Processadores mais antigos:** Armv8.0, como o Snapdragon 680, que o iDroid não aceita
- **Kernels mais antigos:** Linux 4.14, não 4.19
- **Abre mais rápido:** 7 segundos, não 55, no mesmo celular
- **Instala mais rápido:** 2 a 4 segundos por app, não um minuto

<a id="idroid"></a>

## O que muda em relação ao iDroid

O IpaEngine mantém o kernel do iDroid, o `ikernel`, e o trabalho dele com a placa de vídeo, e muda o que roda por cima.

| | iDroid | IpaEngine |
| --- | --- | --- |
| **Download** | ~11 GB | 1,5 GB, e depois pequenas partes quando um app as usa pela primeira vez |
| **Armazenamento** | 50 GB livres | 1,2 GB com o iOS instalado, 1,5 GB com dois apps, 1,8 GB com três apps e páginas da web |
| **iOS no celular** | o sistema inteiro, extraído antes da primeira abertura | só as partes que o iOS já usou, baixadas no primeiro acesso |
| **O que é iniciado** | o iOS inteiro | o seu app e os serviços de que ele precisa: cerca de 30 processos com um app aberto, 34 com uma página da web |
| **Limite do Android de 32 processos filhos** | removido na configuração | pode continuar ligado: no S23 Ultra nada fechou com até 40; a tela inicial avisa, porque outros celulares podem ser mais rígidos |
| **Memória** | 6 GB de RAM, 8 GB recomendados | 4 GB ou mais (4 GB ainda não foi testado) |
| **Tempo até o app abrir** (com o iOS parado) | 54,7 s, depois do SpringBoard | 7,1 s, com o ipa-board |
| **Instalar um app** (com o iOS rodando) | cerca de um minuto: o iOS registra todos os apps de novo | 2 a 4 s: o iOS registra só o app novo |
| **Apps Flutter** (Wonderous, rolando a tela) | 8 quadros por segundo, em cores amplas | 25 a 32, ou 42 com os gráficos em Rápido |
| **Modelos de voz da Siri** | baixados em segundo plano (~700 MB) | nunca são baixados |
| **Idiomas do iOS** | todos | inglês |
| **Abrir um app** | pela Tela de Início dentro do iOS | por uma lista de apps no Android, ou por um atalho próprio na tela inicial do Android |
| **Processador** | Armv8.1 ou mais novo (LSE atomics) | Armv8.0 ou mais novo: as instruções que faltam são [feitas por software](docs/lse.md) |
| **Kernel** | Linux 4.19 ou mais novo (sem autenticação de ponteiros) | Linux 4.14 ou mais novo (sem autenticação de ponteiros) |

Download, armazenamento e processos foram medidos pelo autor original num Galaxy S23 Ultra, depois de uma instalação nova; o
armazenamento é o tamanho que o Android mostra e cresce um pouco conforme os apps usam novas partes do iOS. Tempos e quadros
foram medidos num Poco X3 NFC (Snapdragon 732G, Adreno 618, Linux 4.14); no S23 Ultra, um app mostra a primeira imagem 4,8 s
depois de o iOS iniciar. Os tempos de instalação são de apps de 0,2 a 60 MB, com o instalador do iDroid e com o nosso no
mesmo iOS; logo depois de o iOS iniciar, o nosso demora mais (16 a 40 s).

Como cada coisa foi feita, com os números: [Otimizações](docs/optimizations.md) (em inglês).

<a id="como-funciona"></a>

## Como o IpaEngine funciona

```mermaid
flowchart LR
    A["App Android<br/>lista de apps · instalador · atalhos"] --> B["ikernel<br/>o substituto do XNU, do iDroid"]
    B --> C["ipa-board<br/>no lugar do SpringBoard"]
    C --> D["Seu app de iOS"]
    B -- "acessa uma parte que falta" --> E["Lazy store"]
    E -- "baixa uma vez e guarda" --> F["Arquivos do iOS<br/>no celular"]
    F --> B
```

1. **Instala um iOS quase vazio.** O app baixa só as partes que os apps comprovadamente usam, direto do servidor da Apple. O
   resto do iOS fica no celular como espaços vazios em arquivos esparsos, ou como nomes numa lista. Outros idiomas, a Siri e
   arquivos que nenhum app usou ficam de fora.
2. **Baixa no primeiro uso.** Quando o iOS lê ou mapeia uma parte que ainda não está lá, o `ikernel` pausa aquela thread, e o
   lazy store baixa o pedaço (16 KB a 256 KB, arquivos pequenos inteiros), grava no arquivo, e o iOS continua. Cada parte é
   baixada uma vez e guardada. Enquanto o iOS inicia, um perfil gravado de usos reais é baixado em segundo plano, então o iOS
   raramente espera.
3. **Inicia só o necessário.** Ficam 36 serviços do iOS, e a maioria só inicia quando um app pede. Siri, widgets, papéis de
   parede e o resto ficam desligados, e os auxiliares sem nada para fazer são encerrados.
4. **Abre o app direto.** O `ipa-board`, um pequeno app de sistema próprio, fica no lugar do SpringBoard. Ele dá ao seu app a
   cena, a tela e os toques, e o abre assim que o iOS está pronto. Nenhuma Tela de Início é montada.
5. **Junta tudo no Android.** O app Android lista os seus apps de iOS, instala e desinstala, fixa atalhos, mostra as perguntas
   de permissão do iOS e para o iOS.

As notas de projeto de cada etapa estão em [docs/lazy-store.md](docs/lazy-store.md),
[docs/ipa-board.md](docs/ipa-board.md) e [docs/fast-launch.md](docs/fast-launch.md), em inglês.

<a id="recursos"></a>

## Recursos

- **Download pequeno.** Toque em **Baixar o iOS**: o app busca só as partes de que precisa no servidor da Apple, 1,5 GB, com
  progresso e pausa. Não precisa de computador.
- **Instale um `.ipa`** com **Importar IPA**, ou compartilhe um com o app. Uma janela mostra o progresso de cada app, e
  **Cancelar** interrompe uma instalação que o iOS ainda não começou.
- **Instalação rápida** (não existe no iDroid). Uma pequena biblioteca no instalador, o `ipa-register`, registra só o app que
  você importa. Se isso falhar, o iOS registra todos os apps, como no iDroid.
- **Apps Flutter mais rápidos** (não existe no iDroid). O Flutter desenha em cores normais em vez de cores amplas, 3 a 5 vezes
  mais rápido num Poco X3 NFC ([como](docs/optimizations.md#6-faster-graphics-in-flutter-apps)).
- **Páginas e vídeos da web** dentro dos apps. A parte do iOS para isso, 76 MB, é baixada em segundo plano quando um app que
  usa páginas da web abre no Wi-Fi.
- **Leve quando parado.** Com um app aberto e sem uso, o iOS gasta cerca de um décimo de um núcleo do processador num Poco X3 NFC.
- **Processadores mais antigos** (não existe no iDroid). O iOS precisa de instruções que os processadores Armv8.0, como o
  Snapdragon 680, não têm. O IpaEngine as faz por software, por cerca de 1 a 2% do tempo do processador enquanto um app rola a
  tela ([como](docs/lse.md)). Testado num celular, o Huawei nova 9 SE.
- **Seus apps de iOS numa lista do Android.** Toque num para abrir. O menu dele fixa na tela inicial do Android ou desinstala,
  com os dados.
- **O motor num relance.** A tela inicial mostra memória, processador, processos e armazenamento em uso, e qual app está
  rodando. Você pode fechar esse app ou parar o iOS. Uma pequena etiqueta sobre o app mostra quando o iOS baixa arquivos.
- **Atalhos na tela inicial** abrem direto no app.
- **Apps em paisagem** abrem em paisagem. Os outros giram com o celular, quando aceitam isso e a rotação do Android não está
  bloqueada.
- **Perguntas de permissão.** Quando um app pede a câmera ou as suas fotos, a pergunta do iOS aparece como uma janela do Android.
- **O voltar do Android** volta primeiro dentro do app de iOS. Na primeira tela do app, ele leva à sua lista de apps.
- **Pare o iOS** pela tela inicial ou pela notificação quando terminar, para economizar bateria e memória.
- **Grave registros** de um app (não existe no iDroid). O menu dele grava o que o app pede ao iOS e o que ele imprime, para
  relatar uma tela branca, um fechamento ou um botão que não faz nada ([como](docs/logging.md)).
- **Configurações:** tema claro ou escuro, idioma em inglês, árabe ou português do Brasil, gráficos nítidos ou rápidos, taxa de
  atualização, otimização de bateria, parar o iOS e compartilhar registros.

<a id="requirements"></a>

## Requisitos

| Requisito | Detalhes |
| --- | --- |
| **Android** | Android 8 ou mais novo, de 64 bits |
| **Processador** | Só ARM de 64 bits (arm64): Armv8.0 ou mais novo. Não funciona em Intel ou AMD (x86), em celular de 32 bits nem em emulador de Android no PC. Os que não têm LSE atomics ou FP16 são [novidade e foram testados num celular só](docs/lse.md). |
| **Kernel** | Linux 4.14 ou mais novo, sem autenticação de ponteiros (PAC). Com ela, Linux 5.13 ou mais novo, ou um kernel adaptado pelo fabricante com o controle das chaves PAC (como no iDroid). |
| **RAM** | 4 GB ou mais. Com 6 GB é mais seguro: 4 GB ainda não foi testado. |
| **Espaço livre** | 3 GB, mais os seus apps. Baixar o iOS completo é opcional e ocupa cerca de 7,7 GB. |
| **Placa de vídeo** | Precisa ser compatível com o iDroid ([lista em inglês](https://github.com/tiann/iDroid/blob/main/KNOWN-ISSUES.md#gpu)). Na Adreno 610, escolha Rápido em Configurações > Gráficos para apps Flutter. |
| **Apps** | Arquivos `.ipa` sem criptografia. Os baixados da App Store são criptografados e não abrem. Um app em que só as extensões são criptografadas é instalado sem elas. |
| **Firmware** | iOS 27.2.1 do iPhone 14 (software da Apple, sob a licença da Apple) |

Cumprir os requisitos não garante que todo celular ou app funcione. O app confere o processador, o kernel, a RAM e o espaço na
primeira abertura.

<a id="testados"></a>

## Celulares testados

| Celular | Processador | RAM | Android | Kernel | Resultado | Testado por |
| --- | --- | --- | --- | --- | --- | --- |
| Galaxy S25 | Snapdragon 8 Elite | 12 GB | 17 | 6.6 | Apps e jogos abrem | odorizzioficial |
| Galaxy A16 (SM-A165M/DS) | MediaTek Helio G99 | 8 GB | 17 (One UI 9) | 6.12 | Instalou e abriu um app. A instalação do iOS e dos apps é demorada | odorizzioficial |
| Galaxy S23 Ultra | Snapdragon 8 Gen 2 | 12 GB | 17 | | Funciona | Ma7moud3ly |
| Poco X3 NFC | Snapdragon 732G | 6 GB | 12 | 4.14 | Funciona | Ma7moud3ly |
| Huawei nova 9 SE | Snapdragon 680 | | 11 | 4.19 | Funciona, mas vídeos da web não tocam | Ma7moud3ly |

Exynos e Tensor ainda não foram testados.

<a id="apps-testados"></a>

## Apps testados

| App | Celular | Resultado | Testado por |
| --- | --- | --- | --- |
| [Aura Browser](https://github.com/vikrant-project/AuraBrowser) | Galaxy A16 | Abre | odorizzioficial |
| [Reynard](https://github.com/minh-ton/reynard-browser) | Galaxy A16 | Abre, mas as páginas ficam em branco | odorizzioficial |

<a id="known-issues"></a>

## Problemas conhecidos

- Vídeos da web não tocam no Huawei nova 9 SE: o player abre e depois fica em branco.
- Uma página da web aberta no primeiro meio minuto de um app pode ficar em branco enquanto os arquivos dela são baixados. Abra de novo.
- O iOS e o teclado dele ficam só em inglês. O seu app mantém os próprios idiomas.
- O login do Google pode falhar em apps modificados. Entrar por páginas da web é experimental.
- Ainda não testados: tirar uma foto com a câmera, posição do GPS, compras dentro do app e celulares com 4 GB de RAM.

<a id="estrutura"></a>

## Estrutura

```
upstream/idroid/    iDroid v0.11.0, sem mudanças (submódulo do git)
overlay/            arquivos do IpaEngine, colocados sobre o iDroid na compilação (overlay.lock registra o que eles substituem)
  app/              o app Android: lista de apps, instalador, configurações, cliente do lazy store
  kernel/           ikernel: falhas e leituras que esperam o lazy store, processadores mais antigos
  guest/board/      ipa-board, o app de sistema no lugar do SpringBoard
  guest/applaunch/  ipa-launch, a alternativa para uma compilação sem o ipa-board
  guest/installer/  ipa-register, que registra um app depois de importado
  tools/fwprep/     preparação do firmware: o store, trechos do IPSW, Siri e tarefas do modo app
tools/              compilação (overlay/, apk-builder/), iOS reduzido (slim/), medições (measure/), phone/, brand/
docs/               notas de projeto
```

Cada arquivo está descrito em [docs/structure.md](docs/structure.md), em inglês. O código da beta fica na branch
[`beta`](https://github.com/odorizzioficial/IpaEngine/tree/beta).

<a id="compilar"></a>

## Compilar

No Git Bash, com o Docker:

```
git clone -b beta https://github.com/odorizzioficial/IpaEngine.git
cd IpaEngine
git submodule update --init
docker build -t ipa-apk-builder tools/apk-builder
sh tools/overlay/prebuilt.sh caminho/do/iDroid-v0.11.0.apk
sh tools/overlay/build.sh
```

O `prebuilt.sh` pega as partes feitas no Mac e as da placa de vídeo do APK da versão do iDroid usada aqui, que você baixa na
página de releases do iDroid no GitHub. O `build.sh` gera o `out/ipa-engine.apk`. Instale, abra e toque em **Baixar o iOS**.

<a id="documentacao"></a>

## Documentação

Os documentos estão em inglês.

| Documento | Assunto |
| --- | --- |
| [docs/structure.md](docs/structure.md) | cada pasta e arquivo, e onde mudar o quê |
| [docs/optimizations.md](docs/optimizations.md) | o que é menor e mais rápido que no iDroid, como e quanto |
| [docs/lse.md](docs/lse.md) | processadores mais antigos (Armv8.0): como rodam as instruções que faltam, testes e velocidade |
| [docs/logging.md](docs/logging.md) | gravar registros de um app: compartilhar, dados pessoais, como ler |
| [docs/building.md](docs/building.md) | compilar o APK, o modo app, `fwprep ranges` |
| [docs/slim-ios.md](docs/slim-ios.md) | para desenvolvedores: criar um iOS reduzido no computador e colocar no celular |
| [docs/overlay.md](docs/overlay.md) | como o overlay fica sobre o iDroid, cada substituição, como mudar para uma nova versão do iDroid |
| [docs/lazy-store.md](docs/lazy-store.md) | baixar o iOS no primeiro uso: falhas, leituras, o store, perfis |
| [docs/ipa-board.md](docs/ipa-board.md) | o app de sistema no lugar do SpringBoard |
| [docs/fast-launch.md](docs/fast-launch.md) | medir e reduzir o tempo até o app abrir |

<a id="creditos"></a>

## Créditos e licença

A IpaEngine Beta é uma versão modificada do [IpaEngine](https://github.com/Ma7moud3ly/IpaEngine), criado por Ma7moud3ly. O
crédito do projeto original é dele. A beta não é feita nem aprovada por ele.

O IpaEngine é baseado no [iDroid](https://github.com/tiann/iDroid), de tiann e colaboradores, e como ele é software livre sob a
GNU GPL, versão 3 ou posterior ([LICENSE](LICENSE)). Não é feito nem aprovado pelo projeto iDroid, pela Apple ou pelo Google.

O [IpaBox](https://github.com/wkbin/IpaBox) é um projeto separado, também baseado no iDroid. Desde a
[v0.33.0](https://github.com/wkbin/IpaBox/releases/tag/v0.33.0) ele inclui estes recursos do IpaEngine, e dá o crédito:

- o download de 1,5 GB, com o resto do iOS baixado no primeiro uso (o lazy store)
- arquivos de páginas da web baixados em segundo plano, e a etiqueta que mostra os downloads
- o `ipa-board` no lugar do SpringBoard, com cerca de 36 serviços do iOS
- as perguntas de permissão do iOS como janelas do Android
- encerrar auxiliares parados, e deixar de fora os modelos de voz da Siri
- instalar um app registrando só ele (`ipa-register`)
- o gesto de voltar do Android dentro dos apps de iOS
- apps Flutter mais rápidos, desenhados em cores normais
- o autoteste de criptografia do iOS feito por completo só uma vez

O robô do Android no logo é reproduzido ou modificado a partir de trabalho criado e compartilhado pelo Google e usado conforme os
termos da [Licença Creative Commons 3.0 Atribuição](https://creativecommons.org/licenses/by/3.0/).

O IpaEngine não contém software da Apple. iOS, iPhone e TestFlight são marcas da Apple Inc.; Android é uma marca do Google LLC.
