# Doubtini

Assistente personale alla scelta di bevande, alimentato dalle proprie esperienze di consumo. Aiuta a ricordare cosa è piaciuto, cosa evitare e in quali locali una bevanda è stata apprezzata maggiormente.

- Nome provvisorio: Doubtini
- Package Android: `it.dos.doubtini`
- Piattaforma iniziale: Android nativo
- Perimetro: versione 1.0, utilizzo personale, dati locali, senza account o server
- Repository GitHub: [Dazen89/Doubtini](https://github.com/Dazen89/Doubtini), visibilità pubblica verificata il 2026-12-04
- Licenza del codice e del marchio: da definire dal proprietario; font locali sotto OFL 1.1 con attribuzioni incluse
- Documentazione consolidata: 2026-12-04, revisione 1.1 (app v1.0 invariata)

## Repository pubblico e privacy

Il codice sorgente e la documentazione sono destinati a un repository pubblico. Le esperienze, le fotografie personali, le coordinate e i backup degli utenti rimangono privati e locali al dispositivo. La visibilità del repository non implica pubblicazione dell’APK sul Play Store, condivisione delle esperienze o autorizzazione generale al riutilizzo del codice: la licenza sarà decisa separatamente. Non includere dati reali, segreti o chiavi di firma nei commit, negli esempi e negli allegati pubblici.

## Documentazione

| File | Contenuto |
|---|---|
| [AGENTS.md](AGENTS.md) | Istruzioni operative per Codex e altri agenti |
| [PROJECT.md](docs/PROJECT.md) | Visione e perimetro del prodotto |
| [FUNCTIONAL.md](docs/FUNCTIONAL.md) | Requisiti funzionali numerati |
| [UI-UX.md](docs/UI-UX.md) | Navigazione, schermate e interazioni |
| [BRAND.md](docs/BRAND.md) | Identità visiva, palette e direzione del logo |
| [DATABASE.md](docs/DATABASE.md) | Modello dati e integrità |
| [TECHNICAL.md](docs/TECHNICAL.md) | Stack, architettura e strategie tecniche |
| [ROADMAP.md](docs/ROADMAP.md) | Sequenza di implementazione e criteri di verifica |
| [DECISIONS.md](docs/DECISIONS.md) | Decisioni, proposte e questioni aperte |
| [PHASE5-GALAXY-CHECKLIST.md](docs/PHASE5-GALAXY-CHECKLIST.md) | Collaudo geografico, attestazione complessiva ricevuta dal proprietario |
| [ASSET-NOTICES.md](docs/ASSET-NOTICES.md) | Font, licenze, provenienza e vettori di produzione |
| [PHASE51-GALAXY-CHECKLIST.md](docs/PHASE51-GALAXY-CHECKLIST.md) | Collaudo visivo del restyling sul Galaxy, da eseguire |

## Stato

**Fasi 0–5 e 5.1 implementate e verificate automaticamente.** Midnight Amber/Speakeasy su tutte le schermate, font locali e logo vettoriale, con funzionalità e archivio conservati. Build debug/release, 54 unitari e 113 strumentali finali riusciti; lint zero errori e 23 avvisi documentati in fondo. Il proprietario comunica «checklist fatta» della fase 5 sul Galaxy A54; il collaudo visivo 5.1 resta da svolgere. Fasi 6–7 non avviate. Nessun dato dimostrativo permanente, servizio remoto o backup manuale. Tema chiaro proposto, approvazione visiva pendente.

Prima di intervenire, leggere `AGENTS.md` e tutta la documentazione collegata. Le osservazioni seguenti descrivono lo stato effettivo; non modificano le decisioni approvate.

## Struttura del progetto

Un solo modulo applicativo `:app`, configurazione Gradle Kotlin DSL e catalogo versioni in `gradle/libs.versions.toml`. Namespace, application ID e package dei sorgenti sono `it.dos.doubtini`; versione applicativa `1.0`, codice `1`.

- `app/src/main/`: manifest, `MainActivity`, shell in `ui/DoubtiniApp.kt`, navigazione, ViewModel, modulo/dettaglio esperienza, cataloghi, Diario, Home contestuale e design system Midnight Amber; logo/icona vettoriali, font locali e licenze.
- `app/src/main/java/it/dos/doubtini/domain/`: modelli, validazione e contratti repository/foto; `data/`: Room, vincoli, repository e storage fotografico privato.
- `app/src/test/`: test JUnit su modulo, validazione, ricerca/filtri, matching geografico, tema, palette e contrasto.
- `app/src/androidTest/`: test su persistenza, modifiche, foto, aggregazioni, posizione/preferenze, stato, privacy e UI tramite `AndroidJUnitRunner`; conteggi finali nelle sezioni delle fasi.
- `app/schemas/`: snapshot strutturale Room versione 1, senza dati personali.
- `gradle/wrapper/`, `gradlew`, `gradlew.bat`: Wrapper tracciato nel repository.
- `docs/`: requisiti, architettura, decisioni e verifiche effettive.

## Versioni e compatibilità della toolchain

| Componente | Configurazione rilevata |
|---|---|
| Gradle Wrapper | 9.6.0; checksum della distribuzione configurato e confrontato con quello ufficiale |
| Android Gradle Plugin | 9.5.3 |
| Kotlin / plugin Compose Compiler | 2.2.10; supporto Kotlin integrato in AGP |
| JVM del daemon Gradle | Java 25, richiesta da `gradle/gradle-daemon-jvm.properties` |
| JDK utilizzato nella verifica | JetBrains Runtime 25.0.4.1 incluso in Android Studio |
| Target bytecode Java/Kotlin | 11; distinto dalla JVM necessaria a eseguire Gradle |
| Android SDK | min 24 (Android 7.0), compile/target 37 (Android 17) |
| SDK installato | Platform `android-37.0`, revisione 2; Build Tools 36.0.0 |
| Compose BOM | 2026.02.01; UI/runtime/foundation 1.10.4, Material 3 1.4.0 |
| Activity Compose | Dichiarata 1.8.0, risolta 1.8.2 nel runtime debug |
| Core KTX | Dichiarata 1.10.1, risolta 1.16.0 nel runtime debug |
| Lifecycle Runtime KTX | Dichiarata 2.6.1, risolta 2.9.4 nel runtime debug |
| Navigation Compose (fase 1) | 2.9.8 |
| Room runtime / compiler (fase 2) | 2.8.5 |
| KSP (fase 2) | 2.3.15 |
| Coroutine Android (fase 2) | 1.9.0, già presente nel grafo della UI e ora dichiarata direttamente |
| ExifInterface (fase 3) | 1.4.2 |
| Lifecycle Compose/runtime/saved-state (fase 3) | 2.9.4, dichiarazioni esplicite coerenti con il runtime già risolto |
| DataStore Preferences (fase 5) | 1.1.7, sola preferenza di riconoscimento geografico |
| Test dichiarati (fase 1) | JUnit 4.13.2, AndroidX JUnit 1.3.0, Espresso 3.7.0; test Compose governati dalla BOM |
| Resolver toolchain | Foojay convention plugin 1.0.0 |
| Android Studio rilevato | Build `AI-262.10968.63.2622.17032966` |

Le versioni effettive AndroidX differiscono da alcune dichiarazioni per la risoluzione delle dipendenze transitive. Non sono state aggiornate librerie o versioni Gradle/SDK durante la fase 0. La voce Kotlin 2.3.21 mostrata da `gradlew --version` appartiene a Gradle, non al compilatore dell'app.

La coppia AGP 9.5 / Gradle 9.6.0 e API 37 rispetta la [matrice Android ufficiale](https://developer.android.com/build/releases/agp-9-5-0-release-notes). Java 25 è eseguibile da Gradle 9.1 in poi secondo la [matrice Gradle](https://docs.gradle.org/current/userguide/compatibility.html). L'assenza del plugin `org.jetbrains.kotlin.android` è coerente con il [Kotlin integrato in AGP 9](https://developer.android.com/build/migrate-to-built-in-kotlin). La matrice generale di [Kotlin Gradle Plugin](https://kotlinlang.org/docs/gradle-configure-project.html) indica per 2.2.10 un intervallo di pieno supporto precedente a questa toolchain: la baseline va valutata anche tramite le build effettive, senza dedurne una compatibilità universale con futuri plugin.

## Compatibilità con l'architettura documentata

Kotlin, Compose, Material 3 e Navigation Compose restano alle versioni della fase 1. La fase 2 aggiunge Room e KSP, dominio e repository; la fase 3 collega ViewModel/UI e storage foto. La fase 5 introduce DataStore soltanto per l'interruttore geografico e le API Android di posizione in primo piano; il tema usa ancora Compose `rememberSaveable` fino alla fase 6. Nessun client remoto, account, sincronizzazione o servizio di tracking.

## Build e test riproducibili

Prerequisiti: JDK 25 selezionato anche per Gradle in Android Studio, SDK Platform 37 e Build Tools 36.0.0 installati, licenze SDK accettate. Il percorso dell'SDK deve essere configurato in `local.properties` (file locale escluso da Git), tramite Android Studio o `ANDROID_HOME`. Al primo utilizzo servono accesso ai repository Google/Maven Central/Gradle Plugin Portal e permessi di scrittura nella cache Gradle; l'uso offline dell'app è indipendente dai download necessari allo sviluppo.

Nella PowerShell usata per la verifica, Java non era nel `PATH` e `JAVA_HOME` non era impostata. È stato usato il JDK già installato, solo per il processo corrente:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat --version
.\gradlew.bat :app:tasks --all --console=plain
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --continue --console=plain
.\gradlew.bat :app:dependencies --configuration debugRuntimeClasspath :app:buildEnvironment --offline --console=plain
.\gradlew.bat :app:assembleRelease :app:connectedDebugAndroidTest --continue --console=plain
.\gradlew.bat :app:assembleRelease --offline --console=plain
.\gradlew.bat --no-configuration-cache connectedDebugAndroidTest
```

Adattare il percorso del JDK se Android Studio è installato altrove. Su Linux/macOS usare `./gradlew` e un JDK 25 locale. Il daemon è vincolato a Java 25 dal progetto anche se il minimo richiesto da AGP è 17. Non serve installare Gradle separatamente. La modalità `--offline` funziona soltanto se gli artefatti necessari sono già in cache.

L'APK debug è generato in `app/build/outputs/apk/debug/`; i report locali sono in `app/build/reports/` e `app/build/test-results/`. Questi output sono esclusi da Git e possono contenere percorsi o informazioni dell'ambiente: non allegarli automaticamente a contenuti pubblici. Non è configurata una firma di distribuzione release.

### Risultati automatici della fase 0

L'esito finale del task connected è stato comunicato dal proprietario dopo la risoluzione del problema ambientale descritto sotto; non è stato rieseguito dall'agente in questo aggiornamento documentale. Le altre verifiche automatiche sono quelle dell'ispezione iniziale.

| Verifica | Esito effettivo |
|---|---|
| Versione Wrapper e `:app:tasks --all` | Riusciti; task debug/release, unit test, lint e connected test presenti |
| `:app:assembleDebug` | Riuscito |
| `:app:testDebugUnitTest` | Riuscito: 1 test, 0 errori/fallimenti, 0 saltati |
| `:app:lintDebug` | Riuscito: 0 errori, 16 avvisi; due controlli Lifecycle non caricati |
| `:app:assembleDebugAndroidTest` | Riuscito |
| Grafo dipendenze runtime debug, offline | Risolto correttamente |
| `:app:assembleRelease --offline` | Riuscito; R8 e ottimizzazione risorse verificati, APK non firmato |
| `connectedDebugAndroidTest` con `--no-configuration-cache` | Riuscito: `BUILD SUCCESSFUL`, comunicato dal proprietario dopo la disattivazione temporanea della scansione HTTPS di Avast |
| Tentativi iniziali tramite ADB, con gli APK compilati dal Wrapper (storico) | Non superati: primo tentativo `failed to attach`; secondo `Process crashed`, con ANR di avvio nei log Android; precedenti al test Gradle finale riuscito |
| Avvio diretto di `MainActivity` tramite ADB (storico) | Primo tentativo in timeout; secondo `Status: ok`, avvio a freddo in circa 3,6 secondi; verifica manuale successiva riportata sotto |
| Metadati APK tramite `aapt2 dump badging` | Package/versione e compile/target SDK coerenti; min SDK debug 24; nessun permesso Internet o posizione negli APK |

Nella baseline, i test di esempio verificavano solo un'addizione e il package dell'app: non costituivano copertura dei requisiti funzionali. Lint segnalava dipendenze dichiarate datate, una label ridondante e sette colori inutilizzati del template, rimossi in fase 1. L'avviso `ObsoleteLintCustomCheck` esclude `UnsafeLifecycleWhenUsage` e `RepeatOnLifecycleWrongUsage` dall'analisi: il successo di lint non implica che questi controlli siano stati eseguiti. La mancata rimozione dei simboli di `libandroidx.graphics.path.so` è un avviso di packaging, non un errore di compilazione.

### Verifica manuale di chiusura

Il proprietario ha verificato manualmente il corretto avvio dell'applicazione sull'emulatore tramite Android Studio. La prova riguarda l'avvio del template esistente; le funzionalità applicative saranno verificate nelle rispettive fasi. Questa prova manuale è distinta dal test strumentale automatico ed è stata comunicata dal proprietario, non eseguita dall'agente in questo aggiornamento.

### Ambiente, emulatore e limitazioni

La shell iniziale non trovava Java; impostare `JAVA_HOME` come sopra risolve l'avvio del Wrapper. La sandbox dell'agente negava inoltre la scrittura del lock in `%USERPROFILE%\.gradle`: i controlli Gradle/ADB sono stati eseguiti con accesso all'ambiente locale, senza modificare permessi o impostazioni globali.

SDK Platform 37, Build Tools 36.0.0, ADB 37.0.3 ed emulatore 37.3.10.0 sono presenti. I Command-line Tools/`sdkmanager` non risultano installati nell'SDK ispezionato; l'SDK può essere gestito da Android Studio. Nessun dispositivo fisico era collegato. L'AVD esistente `Medium_Phone_API_37.0` usa Android 17/API 37, x86_64, immagine Google Play; WHPX risulta installato e utilizzabile. Il primo avvio è rimasto `offline` durante l'osservazione; il secondo, con rendering software e Vulkan disattivato, ha completato il boot e risposto ad ADB. Non è stata modificata la configurazione persistente dell'AVD.

Il blocco iniziale del task Gradle era ambientale: la scansione HTTPS di Avast Antivirus presentava un certificato non accettato dalla JVM utilizzata da Gradle. Il download di `com.android.tools.utp:gradle-work-action:32.5.3`, inizialmente assente in cache, falliva con `PKIX path building failed`. Il messaggio sulla serializzazione della configuration cache derivava da questa risoluzione fallita e non dimostrava da solo un'incompatibilità della cache. Un tentativo locale con l'archivio certificati Windows aveva inoltre restituito `problem accessing trust store` ed era stato abbandonato.

Il proprietario ha identificato la causa e, disabilitando temporaneamente la scansione HTTPS di Avast, ha eseguito dalla radice del progetto:

```powershell
.\gradlew.bat --no-configuration-cache connectedDebugAndroidTest
```

Esito comunicato: **`BUILD SUCCESSFUL`**. L'intervento su Avast è rimasto locale e temporaneo; `--no-configuration-cache` è un'opzione della singola esecuzione. Non sono state introdotte modifiche SSL/TLS, certificati o truststore nel repository, né modifiche persistenti alla configurazione Gradle. La validazione HTTPS della JVM non è stata disabilitata. Non è stato necessario modificare codice o dipendenze dell'app per il test finale riuscito.

È stato tentato anche il test tramite ADB, senza il runner Gradle UTP, usando esclusivamente gli APK già compilati dal Wrapper. Comandi eseguiti (adattare il percorso dell'SDK):

```powershell
$taskAdb = 'C:\Users\utente\AppData\Local\Android\Sdk\platform-tools\adb.exe'
& $taskAdb -s emulator-5554 install -r -t app/build/outputs/apk/debug/app-debug.apk
& $taskAdb -s emulator-5554 install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
& $taskAdb -s emulator-5554 shell am instrument -w it.dos.doubtini.test/androidx.test.runner.AndroidJUnitRunner
& $taskAdb -s emulator-5554 shell am start -W -n it.dos.doubtini/.MainActivity
& $taskAdb -s emulator-5554 shell am force-stop it.dos.doubtini
& $taskAdb -s emulator-5554 shell am instrument -w -e class it.dos.doubtini.ExampleInstrumentedTest it.dos.doubtini.test/androidx.test.runner.AndroidJUnitRunner
& $taskAdb -s emulator-5554 shell am start -W -n it.dos.doubtini/.MainActivity
```

Nei tentativi iniziali tramite ADB entrambe le installazioni erano riuscite, ma la strumentazione non aveva completato il test. Il secondo tentativo era terminato dopo un ANR (`failed to complete startup`) e la chiusura del processo da parte di Android; anche il primo avvio normale aveva generato un timeout/ANR di input. Questi esiti sono conservati come storico dell'ispezione iniziale; la causa degli ANR non era stata isolata e non viene attribuita automaticamente ad Avast. Per la chiusura della fase 0 valgono il successivo test Gradle riuscito e la verifica manuale di avvio comunicati dal proprietario.

Restano fuori dalle verifiche della baseline le prove su dispositivo fisico e API 24 e il collaudo delle funzionalità ancora da implementare. La verifica manuale di chiusura sull'emulatore è limitata al corretto avvio dell'app.

## Sicurezza del repository pubblico

Verificati visibilità pubblica tramite il connettore GitHub, stato Git inizialmente pulito su `main`, 49 file tracciati, unico commit raggiungibile (`83aa7c8`), diff e integrità degli oggetti Git. La scansione euristica di tutti i testi nella cronologia locale raggiungibile non ha rilevato chiavi private, token noti, credenziali assegnate o coordinate personali; non risultano file di dati personali, backup o chiavi di firma tracciati. Non erano disponibili scanner dedicati come Gitleaks/TruffleHog: non è una garanzia assoluta di assenza di segreti né un controllo di eventuali allegati remoti.

Il `.gitignore` esistente copre IDE, `local.properties`, cache/build, APK/AAB, chiavi di firma, credenziali, database e cartelle di export/foto/backup. In fase 0 sono state aggiunte esclusioni per `.kotlin/` e i file journal/WAL/SHM mancanti di SQLite. Verificato con `git check-ignore` che queste esclusioni funzionino e che percorsi di schemi Room JSON e fixture sintetiche JSON rimangano includibili; eventuali fixture database future richiederanno eccezioni mirate e verifica del contenuto. I file già tracciati restano da controllare indipendentemente dal `.gitignore`.

Il checksum del JAR Wrapper tracciato corrisponde al Wrapper ufficiale di Gradle 9.0/9.1, che avvia correttamente la distribuzione 9.6.0 configurata. Non coincide con il JAR della 9.6, ma è riconosciuto nella [lista ufficiale dei checksum](https://gradle.org/release-checksums/); non è stato rigenerato. La SHA-256 configurata per lo ZIP 9.6.0 coincide con quella ufficiale.

Le uniche immagini tracciate sono le icone launcher del template: nessuna fotografia personale e nessun chunk EXIF/XMP nelle dieci WebP. Non sono stati aggiunti asset di terzi, licenze, configurazioni di firma, commit, push o release. La licenza del progetto resta da definire; questa verifica non costituisce un audit completo delle licenze di tutte le dipendenze né della loro sicurezza.

## Incongruenze rilevate

- L'incongruenza grafica rilevata in fase 0 (viola, colori dinamici e saluto inglese) è risolta dalla fase 1: palette Wine & Gold esplicita, risorse italiane e navigazione applicativa.
- L'incongruenza sul backup automatico del template è risolta prima della persistenza di fase 2: `allowBackup=false`, esclusioni legacy e cloud/device-transfer separate. Il backup manuale resta alla fase 6.
- Corretto il commento di `backup_rules.xml`: le regole legacy servono fino ad Android 11, mentre da Android 12 si usano le data extraction rules.
- Il logo definitivo manca, come già previsto da `BRAND.md`; l'icona Android provvisoria non impedisce di iniziare la shell UI.
- I riferimenti al progetto «non ancora ispezionato» nel registro decisionale descrivono la redazione iniziale dei documenti; gli esiti aggiornati della fase 0 sono riportati qui. Nessuna decisione approvata è stata modificata.

## Passaggio dalla baseline alla fase 1

La fase 0 è completata con i risultati storici sopra. Il proprietario ha successivamente autorizzato la sola fase 1, implementata il 2026-12-07. Il tema, la navigazione e i test di esempio del template sono stati sostituiti dall'incremento descritto sotto.

Il backup automatico è stato allineato in fase 2. Firma di distribuzione, logo finale e licenza restano decisioni/lavori separati. La successiva istruzione del proprietario del 2026-12-08 autorizza la fase 2 e commit/push delle fasi completate dopo verifica.

## Fase 1 – Interfaccia e navigazione

Requisiti interessati: UX-001/002/006, stato di primo avvio UX-003, struttura iniziale di UX-007/009/011/013/014, BRAND-001/003 e parte tema di FUN-022.

- Material 3 con palette Wine & Gold nei due temi, colori dinamici disattivati e selezione del tema automatico/chiaro/scuro nelle Impostazioni.
- Barra inferiore con quattro sezioni, indicatore di selezione e azione «Nuova esperienza» in ciascuna; Impostazioni accessibili separatamente dalla Home.
- Sei schermate, stati vuoti distinti, spiegazione iniziale e collegamenti da Home a Bevande/Locali. Nuova esperienza segnala l'indisponibilità della registrazione e torna alla sezione d'origine. Nessun comando di salvataggio simulato.
- Cronologia coerente, nessuna duplicazione alla riselezione di un tab, conservazione di navigazione e tema durante ricreazione. La scelta del tema non è ancora una preferenza persistente: DataStore resta alla fase 6.
- Testi italiani localizzabili; tema nativo di avvio chiaro/scuro coerente con il sistema; barre di sistema aggiornate anche con il tema manuale. Testo scorrevole e larghezza limitata su schermi ampi.

File principali: `MainActivity.kt`, `ui/DoubtiniApp.kt`, `ui/navigation/Destination.kt`, `ui/components/ScreenContent.kt`, i package delle sei schermate, `ui/theme/`, risorse `values/`, `values-night/` e sette icone UI vettoriali. Catalogo e modulo Gradle aggiungono Navigation Compose e la risorsa versione generata. Test di esempio sostituiti con `PaletteTest`, `ThemeModeTest`, `NavigationTest` e `ThemeTest`. Documenti aggiornati: README, ROADMAP, TECHNICAL, UI-UX, BRAND e DECISIONS.

Nessun dato dimostrativo permanente, fotografia o nuovo logo; icone launcher esistenti invariate. Nessun modello persistente, Room, repository dati, geolocalizzazione, permesso sensibile, gestione esperienze o backup.

### Verifiche automatiche della fase 1

Verifiche eseguite dall'agente tramite il Wrapper, sul codice finale:

| Verifica | Esito effettivo |
|---|---|
| `:app:tasks --all --offline` | Riuscito; task di build, test e lint confermati |
| `:app:assembleDebug` | Riuscito |
| `:app:testDebugUnitTest` | Riuscito: 4 test, 0 fallimenti/errori/saltati |
| `:app:lintDebug`, finale offline | Riuscito: 0 errori, 6 avvisi |
| `:app:assembleDebugAndroidTest` | Riuscito |
| `:app:connectedDebugAndroidTest`, finale offline | `BUILD SUCCESSFUL`: 10 test, 0 fallimenti/errori/saltati sull'AVD API 37 / Android 17 |
| Manifest risultante e risorse launcher | Nessun permesso Internet, posizione o foto; nessuna modifica alle risorse dell'icona Android |
| `git diff --check` | Riuscito |

Comandi finali effettivamente eseguiti dalla radice (dopo il download iniziale delle dipendenze):

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest --continue --console=plain
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' :app:connectedDebugAndroidTest --console=plain
```

Il primo comando finale ha completato la build in 53 secondi; il connected finale in 1 minuto e 24 secondi. Nessun test disabilitato o saltato. I test unitari verificano selezione automatica/forzata, esadecimali approvati e contrasto almeno 4,5:1 nelle coppie di testo utilizzate. I test Compose verificano quattro stati vuoti, accesso/ritorno da Nuova esperienza con tre modalità di ritorno per ciascuna sezione, Impostazioni separate, selezione tema, ricreazione, riselezione tab, collegamenti Home, risposta al tema di sistema e Impostazioni su 320 × 480 dp con font al 200%.

Gli avvisi lint finali riguardano dipendenze esistenti, la label Activity ridondante e `ObsoleteLintCustomCheck`; i due controlli Lifecycle già segnalati in fase 0 restano esclusi dall'analisi. La variante online aveva riportato sette avvisi, anche per versioni più recenti disponibili: l'esito finale offline non è una verifica delle ultime release. Nessun aggiornamento generale della toolchain è stato effettuato.

### Ispezione visiva e limiti della fase 1

Aggiornamento del proprietario del 2026-12-08: installazione e avvio della fase 1 riusciti su emulatore e dispositivo fisico Samsung Galaxy A54. Da questa data il Galaxy A54 è il riferimento principale per le verifiche manuali. Questa conferma riguarda installazione/avvio, non tutte le funzionalità future. Il commit di fase 1 `a75efba28d4a5d9adb8ba3b04d8f45b236771cff` risulta già su main remoto, verificato con `git ls-remote`; Git inizialmente pulito e nessun commit duplicato necessario.

L'agente ha avviato l'APK debug sull'emulatore e ispezionato screenshot locali della Home chiara, delle Impostazioni e della Home scure, verificando testi, palette, selezione e barre di sistema. Questa ispezione tramite ADB è distinta dai test automatici e non è una prova manuale effettuata dal proprietario. Screenshot e report sono rimasti negli output locali ignorati da Git.

Durante le verifiche dell'agente della fase 1 non sono state eseguite prove su dispositivo fisico, API 24 o con TalkBack reale; la successiva conferma di avvio su Galaxy A54 è attribuita al proprietario sopra. La verifica al 200% è automatica sulla schermata Impostazioni, non un collaudo visivo completo di tutte le schermate a ogni dimensione. Build release non rieseguita nella fase 1. La persistenza delle preferenze tra sessioni resta alla fase 6. Il primo incarico si era concluso senza commit, push o lavoro della fase 2.

### Ambiente di verifica della fase 1

Il primo download di Navigation Compose è stato bloccato dall'errore HTTPS `PKIX path building failed` già osservato nella fase 0. Il JBR installato non espone `Windows-ROOT`; è stata usata per la sola esecuzione Gradle una copia dei certificati Java con la CA antivirus già attendibile per Windows. Copia e certificato esportato sono stati creati solo in `app/build/phase1-trust/`, verificato come ignorato da Git, e rimossi a fine verifica. Nessuna modifica al JDK, all'archivio certificati di Windows, ai file SSL/Gradle del progetto o alla validazione HTTPS. I successivi controlli offline usano gli artefatti scaricati in cache.

Un primo tentativo connected non ha avviato i test: timeout ADB nella lettura delle proprietà del dispositivo, `Unknown API Level` e nessun dispositivo compatibile per il runner. Un'esecuzione successiva di build/unit test/lint/compilazione test ha completato i task ma è terminata con timeout nella scrittura del report della configuration cache. Questi tentativi non sono conteggiati come verifiche superate.

Con l'emulatore nuovamente responsivo, i dieci test UI sono inizialmente falliti prima delle asserzioni: la vecchia Espresso 3.5.1 usava `InputManager.getInstance` tramite riflessione, assente su API 37. Le sole dipendenze di test sono state aggiornate a Espresso 3.7.0 e AndroidX JUnit 1.3.0; la [release ufficiale](https://developer.android.com/jetpack/androidx/releases/test#espresso-3.7.0) documenta espressamente la sostituzione di questa chiamata. Il min SDK richiesto dai test è 21, compatibile con il min 24 dell'app.

Per ridurre la pressione sulle risorse locali sono stati fermati i daemon di build della sessione rimasti inattivi e riavviato l'AVD esistente senza finestra/snapshot, con rendering software, Vulkan disattivato e due core, solo tramite opzioni di avvio. Sono stati richiesti 1536 MB, ma il log dell'emulatore documenta l'aumento automatico a 4096 MB per questa immagine: la riduzione effettiva di RAM dell'AVD non è stata ottenuta. Le verifiche successive usano due worker Gradle, JVM di build da 1 GB, compilatore Kotlin nel processo e configuration cache disattivata per la singola esecuzione. Nessuna impostazione persistente dell'AVD o del progetto è stata cambiata.

Un'esecuzione intermedia con le nuove dipendenze di test ha prodotto cinque successi e cinque fallimenti: il FAB esteso non esponeva l'etichetta nell'albero accessibile e un dialogo ANR della System UI dell'emulatore sottraeva il focus all'app. Aggiunta al FAB la descrizione italiana «Nuova esperienza», verificata dai test; i ritorni Espresso attendono l'idle Compose senza pause temporizzate. Il dialogo di sistema è stato chiuso e la UI verificata prima del nuovo tentativo. Nessuna asserzione è stata eliminata o disabilitata.

## Fase 2 – Persistenza locale

Implementazione del 2026-12-08, richiesta dal proprietario per preparare una Alpha utilizzabile. Requisiti: FUN-005/006/011/013 e integrità del modello DATABASE; fondazioni dati per FUN-016/017, senza relativa UI. Nessun lavoro delle fasi successive.

- Database SQLite privato `doubtini.db`, Room versione schema 1; modelli di dominio Product/Venue/Experience, entity interne, quattro DAO e `RoomDiaryRepository` dietro il contratto `DiaryRepository`.
- UUID canonici locali, timestamp epoch ms, categorie approvate, locale null reale, prezzi in centesimi interi e nove voti a mezze stelle. Validazione dei nomi, attributi per categoria, coordinate finite/complete, ID, voto, prezzo e ordine creazione/modifica.
- Relazioni FK, indici semplici e composto, inserimenti ABORT; transazioni per prodotto/locale nuovi ed esperienza, rollback senza anagrafiche parziali, nessuna sostituzione di esperienze preesistenti.
- Media non arrotondata, ultima esperienza e relativo voto/data, conteggi, gruppi prodotto-locale e senza locale con Flow. I locali hanno conteggio esperienze e prodotti distinti, ultima esperienza/voto, senza media globale del locale.
- Cancellazione del locale con cascade delle sole esperienze collegate; tutti i prodotti e gli altri contesti sono conservati. Protezione dalla cancellazione prodotto anche quando inutilizzato e da REPLACE/alterazione delle identità.
- Backup automatico Android disabilitato con manifest e regole legacy/cloud/device-transfer esplicite prima della persistenza. Nessuna esportazione, fotografia, acquisizione posizione o dato dimostrativo permanente.

L'Application espone il repository lazy; la UI della fase 1 resta invariata e non apre il database al solo avvio. La registrazione tramite interfaccia e lo storage foto restano alla fase 3. I campi foto sono riservati: ora il repository accetta solo null e rifiuta una cancellazione locale se rileva riferimenti foto inattesi.

Dipendenze introdotte: Room runtime/compiler 2.8.5, plugin KSP 2.3.15 e dichiarazione diretta di coroutine Android 1.9.0, già presente nel grafo della UI. Nessun aggiornamento dello stack preesistente, plugin Room Gradle, framework DI, libreria di rete o artefatto di test aggiuntivo. Min SDK Room 23 compatibile con il min 24 dell'app; build effettive confermano l'integrazione con Gradle/AGP/Kotlin esistenti.

File interessati: `DoubtiniApplication.kt`, `domain/`, `data/local/`, `data/repository/`, snapshot `app/schemas/it.dos.doubtini.data.local.DoubtiniDatabase/1.json`, manifest e due regole backup; catalogo versioni e build Gradle; `DataValidationTest`, `PersistenceTest`, `RelationshipsTest`, `StatisticsTest`, `BackupPrivacyTest`. Aggiornati README, ROADMAP, DATABASE, TECHNICAL e DECISIONS. Nessuna modifica estetica o alle risorse launcher.

### Integrità e conservazione delle Alpha

Lo snapshot Room contiene solo struttura, non record. I trigger supplementari sono versionati nel sorgente, installati all'apertura e testati; non sono serializzati nel JSON Room. La configurazione Android del pool SQLite abilita le FK anche sulle connessioni di lettura WAL, oltre al PRAGMA del writer generato da Room. Schema, validazione, aggregazioni e scelte autonome sono descritti in DATABASE.md e DECISIONS.md.

Non è stata introdotta alcuna migrazione da una versione precedente, perché prima non esisteva un DB applicativo. Nessun fallback distruttivo: una versione sconosciuta viene rifiutata conservando i record; ogni evoluzione futura deve aggiungere e testare il percorso di migrazione appropriato. La riapertura di un file con dati e l'apertura dello snapshot 1 sono verificate separatamente.

Application ID `it.dos.doubtini`, versione 1.0/codice 1 e firma debug locale conservati; `apksigner` conferma che il certificato dell'APK precedente e quello della fase 2 coincidono. Non è stato confrontato il certificato installato sul Galaxy A54, non collegato. Conservare la chiave debug fuori dal repository e aggiornare le Alpha senza disinstallare/cancellare dati. Il backup manuale non esiste ancora: la perdita del dispositivo o dei dati locali non è recuperabile dall'app.

### Verifiche della fase 2

Verifiche eseguite dall'agente sul codice finale. I test usano esclusivamente fixture sintetiche e file `phase2-test-<UUID>.db` separati dal DB applicativo, rimossi a fine test. La suite contiene 15 test unitari nuovi più i quattro del tema e 24 test strumentali nuovi più i dieci della UI della fase 1.

| Verifica | Esito effettivo |
|---|---|
| `:app:tasks --all` | Riuscito; task KSP, build e test disponibili |
| `:app:assembleDebug` | Riuscito |
| `:app:assembleRelease` | Riuscito, R8 incluso; APK non firmato/non pubblicato |
| `:app:testDebugUnitTest` | Riuscito: 19 test, 0 fallimenti/errori/saltati |
| `:app:lintDebug`, offline | Riuscito: 0 errori, 6 avvisi già presenti |
| `:app:assembleDebugAndroidTest` | Riuscito |
| `:app:connectedDebugAndroidTest`, finale offline | `BUILD SUCCESSFUL`: 34 test, 0 fallimenti/errori/saltati, AVD API 37 / Android 17 |
| Regressione fase 1 | Tutti i 10 test NavigationTest/ThemeTest passati nella suite finale |
| Dipendenze runtime e buildEnvironment | Risolte offline; Room 2.8.5 e coroutine Android 1.9.0 nel runtime |
| APK debug con aapt2/apksigner | ID e versione invariati, stessa firma della baseline locale |
| Igiene Git | Diff controllato, nessun file riservato/binary personale o segreto noto rilevato nei candidati; schema includibile e output esclusi |

Build finale combinata in 2 minuti e 22 secondi; connected finale in 1 minuto e 13 secondi. Nessun test disabilitato. I test verificano persistenza dopo riapertura, snapshot/schema versione 1, rifiuto di versione sconosciuta senza perdita dei record, FK/indici, inserimenti invalidi, immutabilità/duplicati, rollback, cascade, gruppi null, parità temporali, medie/conteggi/ultime valutazioni, invalidazione Flow, backup impacchettato e UI preesistente.

Restano i sei avvisi lint della baseline (dipendenze dichiarate datate, label ridondante, `ObsoleteLintCustomCheck`): i due controlli Lifecycle indicati nella fase 0 non sono eseguiti. La configurazione `assets.srcDir` ha segnalato una deprecazione nella prima configurazione Gradle; gli avvisi Java 25 di protobuf/apksigner e il packaging dei simboli nativi non hanno impedito build/test. Non sono state introdotte modifiche TLS o impostazioni globali; i download iniziali sono riusciti con HTTPS verificato.

Comandi usati dalla radice con JDK 25; download iniziale online e verifiche successive offline:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:assembleRelease --continue --console=plain
$env:ANDROID_SERIAL = 'emulator-5554'
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' :app:connectedDebugAndroidTest --console=plain
```

Il connected è destinato soltanto all'emulatore: il runner può disinstallare l'app. Non usarlo sul Galaxy A54 con dati da conservare. Sul telefono si faranno verifiche manuali e aggiornamenti sostitutivi compatibili; nessuna installazione o disinstallazione sul telefono è stata eseguita dall'agente in questa fase.

Esito intermedio conservato: prima suite connected con 28 successi e 6 fallimenti. Un lettore del JSON di test presumeva la presenza di `indices` anche per tabelle senza indici; corretto per il formato esportato effettivo. Il PRAGMA letto da una connessione WAL mostrava FK disattivate pur con i vincoli già applicati alle scritture; aggiunta configurazione esplicita del pool e mantenuta l'asserzione. Quattro test UI non ricevevano focus a causa del dialogo ANR della System UI dell'emulatore, osservato con dumpsys/gerarchia UI e chiuso prima del nuovo tentativo. Nessun test o controllo è stato disabilitato.

### Limiti e preparazione alla fase 3

Il Galaxy A54 resta il dispositivo principale per prove manuali, ma non era collegato durante questa verifica; non sono state eseguite prove della fase 2 sul telefono, su API 24, con TalkBack reale o di trasferimento OEM Samsung. Non è stata simulata una futura migrazione inesistente né una reinstallazione di Alpha con dati reali. Lo schema iniziale, il rifiuto delle versioni non gestite e la firma locale sono verificati con dati sintetici e APK locali.

La fase 3 dovrà collegare ViewModel/UI al repository, aggiungere registrazione/modifica delle singole esperienze e gestione privata delle foto, preservando la base dati. Non è stata avviata. Nessun APK, log, database, certificato, chiave o screenshot è destinato al repository pubblico; solo sorgenti, schema strutturale e documentazione.

## Fase 3 – Esperienze e fotografie private

Incremento del 2026-12-08 limitato a FUN-001/006/007/010/011/012/013/014/020 e UX-012/013. Verificato all'inizio che main fosse pulito e coincidente con origin/main al commit di fase 2 `0f38d9493445b72cdcb4848505e122ed563e5e7f`. Nessuna implementazione della fase 4.

- Modulo unico per prodotto nuovo/esistente, autocompletamento parziale case-insensitive su nome/produttore, creazione esplicita e categoria obbligatoria solo per nuove bevande. Dati identificativi specifici per categoria facoltativi ed espandibili; nessuna ricompilazione per un prodotto esistente.
- Voto obbligatorio 1–5 con mezzi punti, inizialmente assente; locale nuovo tramite solo nome, esistente o assente; data/ora precompilate e modificabili, prezzo esatto in centesimi e note facoltativi. Validazione, progressi ed errori italiani; gate contro invii ripetuti e UUID stabili anche al recupero della bozza.
- Dettaglio esperienza con modifica di dati/associazioni e cancellazione confermata. Transazioni ABORT, controllo della versione attesa, nessuna alterazione delle altre esperienze o cancellazione di anagrafiche. Aggregazioni osservabili aggiornate nei contesti corretti.
- Una foto da Photo Picker/Fotocamera con anteprima, sostituzione e rimozione. Copia privata persistente indipendente dall'originale, otto orientamenti EXIF normalizzati, metadati personali non copiati, JPEG 92 e lato massimo 3200 px. Staging prima del commit, vecchia foto conservata fino al successo, raccolta idempotente degli orfani e segnalazione della pulizia pendente. Nessuna cancellazione degli originali.
- Lista minima del Diario per aprire i record; Home/Bevande/Locali mostrano stati coerenti e rimando al Diario quando contengono dati. Nessuna ricerca/filtro/raggruppamento mensile o gestione cataloghi della fase 4.

Nuove dipendenze: ExifInterface 1.4.2 e dichiarazioni esplicite Lifecycle ViewModel Compose, Runtime Compose e ViewModel SavedState 2.9.4. Nessuna libreria di rete, DI o caricamento immagini aggiuntiva. File interessati: `ui/experience/`, `ui/diary/`, shell e stati principali, `domain/`, DAO/repository, `data/storage/PrivatePhotoStorage.kt`, Application, FileProvider/manifest, risorse, Gradle/catalogo e test. Aggiornati README, ROADMAP, TECHNICAL, DATABASE, UI-UX e DECISIONS.

### Conservazione e decisioni tecniche

Application ID `it.dos.doubtini`, nome `doubtini.db`, schema Room 1/snapshot/trigger, versione app e firma debug locale conservati; nessuna migrazione necessaria o distruttiva. Confrontato con apksigner il certificato debug con l'APK baseline locale precedente: coincidente. Nessuna chiave privata esposta, copiata o pubblicata. Backup automatico e trasferimento Android restano disabilitati. Icona Android provvisoria invariata.

SavedStateHandle conserva campi e ID della compilazione per ricreazione/ripristino Android; non è una funzione di bozze permanenti dopo arresto forzato. Il protocollo file/DB non è atomicamente unico: copia finale sincronizzata prima del riferimento Room, transazione, poi pulizia soltanto dei file non referenziati. Fallimenti dopo commit sono manutenzione pendente, non salvataggi da ripetere. Le bozze abbandonate senza lease si raccolgono dopo sette giorni, per proteggere il recupero; errori di scarto possono lasciarle private fino a tale manutenzione. Dettagli e limiti di importazione in TECHNICAL.md, scelte I3 in DECISIONS.md.

### Verifiche automatiche della fase 3

Fixture esclusivamente sintetiche, database di test separati e immagini generate a runtime (quadranti, trasparenza, EXIF sintetici); nessuna foto o DB di test aggiunti al repository. Le prove UI di primo avvio richiedono un'installazione di test vuota. Eseguire il connected **solo sull'emulatore**: il runner può riutilizzare dati all'installazione e disinstalla l'app alla fine. Non usarlo sul Galaxy A54 con dati da preservare.

| Verifica | Esito effettivo |
|---|---|
| `:app:assembleDebug` e `:app:assembleRelease` | Riusciti, R8 incluso; release non firmata e non pubblicata |
| `:app:testDebugUnitTest` | Riuscito: 29 test, nessun fallimento/errore/saltato |
| `:app:assembleDebugAndroidTest` | Riuscito |
| `:app:lintDebug` | Riuscito: zero errori, otto avvisi |
| `:app:connectedDebugAndroidTest`, finale offline | `BUILD SUCCESSFUL`: 66 test, zero fallimenti/errori/saltati, AVD API 37 / Android 17 |
| Test mirati ExperienceFlowTest + PhotoPrivacyTest | Riusciti: 8 test senza fallimenti/saltati dopo correzione del messaggio sovrapposto a Salva |
| Firma debug e schema | Certificato pubblico coincidente con la baseline locale; schema/snapshot 1 invariati |
| Regressioni fasi 1–2 | Tutti i test precedenti inclusi e superati nella suite finale |

Copertura aggiunta: registrazioni nuove/esistenti e locali nuovi/esistenti/assenti, nove voti e campi obbligatori, prezzi/attributi e autocompletamento, edit/delete con altre esperienze intatte, conflitti, medie/ultimi voti/conteggi, rollback, duplicati e recupero di inserimento già commesso. Foto: orientamento, metadati rimossi, ridimensionamento/trasparenza, sorgente preservata, riapertura, sostituzione/rimozione/delete/cascade, riferimenti condivisi, orfani/bozze, input corrotto/grande, errore I/O prima della scrittura e pulizia fallita dopo commit. Stato e UI: annullamenti camera/galleria, recupero da SavedStateHandle e ricreazione Activity, conferme e selettori con ActivityResultRegistry controllato; privacy di permessi, FileProvider e backup; regressioni precedenti incluse.

Lint conserva i sei avvisi della baseline e aggiunge due suggerimenti `UseKtx` sulle API Bitmap, lasciate esplicite. I due controlli custom Lifecycle segnalati come incompatibili non sono stati eseguiti. Restano gli avvisi di Java 25/protobuf e packaging dei simboli nativi; nessuna modifica TLS o globale. Parametri e comandi di verifica corrispondono a quelli riproducibili della fase 2, con seriale `emulator-5554` e task release/debug/unit/lint/compilazione test seguiti dal connected completo; download iniziale Exif/Lifecycle riuscito con HTTPS verificato, esecuzioni successive offline.

Esiti intermedi conservati: prima suite, 58 test raccolti e cinque fallimenti (inizializzazione di una classe JUnit con metodo non void, fixture SQL con colonne invertite e tre prove UI interferite dall'ANR di System UI osservato e chiuso). Corrette le fixture e ripetuti tutti i controlli; poi isolati tre timeout dei flussi UI: il messaggio di successo precedente copriva Salva durante una modifica/inserimento immediato. Corretto il comportamento, senza attese arbitrarie o rimozione delle asserzioni: gli otto test mirati successivi sono riusciti. Dopo la prova manuale, una suite da 65 test aveva soltanto due fallimenti degli stati vuoti perché l'installazione conteneva ancora l'esperienza sintetica manuale; ripetuta sull'installazione di test vuota, tutti i 65 riusciti. Aggiunta poi la prova UI di modifica data/ora: i tentativi iniziali cercavano il numero del giorno/ContentDescription anziché il testo semantico della data completa di Material; corretto il selettore dopo ispezione dell'albero. Suite finale da **66 test tutti superati**, lint finale riuscito, comando concluso in 2 minuti e 12 secondi. Nessun test disabilitato o saltato.

Ultima esecuzione completa, successiva alle build debug/release e ai 29 test unitari riusciti:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:ANDROID_SERIAL = 'emulator-5554'
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' :app:lintDebug :app:connectedDebugAndroidTest --continue --console=plain
```

Controllati diff e indice Git: solo sorgenti, risorse testuali, test sintetici e documentazione; nessun database, foto, APK, chiave o configurazione locale nei candidati. Scansione euristica senza indicatori di segreti noti; output e immagini diagnostiche esclusi dal `.gitignore`. Nessun nuovo asset o licenza del progetto. Questo controllo non è un audit assoluto dei segreti né delle licenze transitive.

### Prove manuali e limiti della fase 3

Prova eseguita dall'agente sull'AVD API 37 tramite ADB, distinta dai test automatici: creazione di bevanda Vino e voto 4,5 senza locale, Photo Picker Android reale con etichetta generata sinteticamente, anteprima leggibile, apertura/annullamento della fotocamera mantenendo la foto precedente, acquisizione/conferma della scena virtuale dell'emulatore, salvataggio e dettaglio. Terminato e riavviato il processo con `am force-stop` / `am start`: Home, Diario e dettaglio hanno ricaricato dati e fotografia privata. Eseguite installazioni sostitutive `adb install -r`; la prova non equivale a un upgrade da dati reali di fase 2. Immagini diagnostiche e fixture locali restano escluse da Git.

Il **Galaxy A54 non era collegato**: nessuna prova manuale della fase 3 su dispositivo fisico, fotocamera/galleria Samsung, aggiornamento della sua installazione, leggibilità di vere etichette o condizioni di memoria/storage reali. Non eseguiti API 24/fallback del selettore su vecchi Android, TalkBack reale, power-loss del filesystem o una futura migrazione di schema inesistente. Le scelte di compressione restano da verificare sul telefono principale. Non è stato misurato l'obiettivo indicativo di 20 secondi.

Alla chiusura della fase 3, la fase 4 non era avviata; è stata poi autorizzata con l'incarico del 2026-12-09 descritto sotto. Backup manuale e recupero dopo disinstallazione/cancellazione dati non sono disponibili: aggiornare il telefono senza disinstallare, mantenendo la chiave debug locale.

### Collaudo fisico della fase 3 comunicato dal proprietario – 2026-12-09

Il proprietario conferma installazione e collaudo riusciti sul **Samsung Galaxy A54**: nuovo prodotto e locale, valutazione con mezze stelle, foto da fotocamera, riutilizzo di prodotto/locale esistenti, esperienza senza locale, foto dalla galleria, persistenza di dati/fotografie dopo chiusura e riapertura, modifica della valutazione ed eliminazione di una singola esperienza. Queste prove manuali sono state eseguite dal proprietario, non dall'agente, e sono distinte dai test automatici e dalle prove sull'emulatore del 2026-12-08. Nessuna foto, database o informazione personale del collaudo è stata acquisita o pubblicata. La conferma non riguarda API 24, TalkBack, power-loss, misura dei tempi o verifica sistematica della leggibilità di vere etichette.

## Fase 4 – Consultazione e confronto

Incremento del 2026-12-09 limitato a FUN-002/003/004/016/017/021 e UX-004/007–012. Verificato all'inizio main pulito e coincidente con origin/main al commit di fase 3 `0104efcd83b24aec62c144ca8625e27c076bc2be`. Nessuna implementazione della fase 5.

- Bevande: catalogo reale, ricerca nome/produttore, categoria e ordinamenti nome/media/conteggio. Media, ultimo voto per data di consumo e numero di esperienze distinti; prodotti inutilizzati conservati senza voto fittizio. Dettaglio identificativo, statistiche globali, confronto per locale e gruppo «Senza locale», storico completo o vincolato al contesto, nuova esperienza precompilata e sola rinomina.
- Locali: ricerca per nome, conteggio esperienze e bevande distinte; dettaglio con ultimo consumo, prodotti ordinati per media nel locale, statistiche e storico contestuali. Rinomina e registrazione precompilata. Eliminazione confermata con numero delle esperienze coinvolte, cascade delle sole esperienze collegate e pulizia delle copie fotografiche inutilizzate; prodotti e altri contesti conservati. Nessuna media globale del locale.
- Diario: consumi decrescenti e mesi in italiano, ricerca su bevanda/produttore/locale/note, categoria, locale specifico/tutti/senza locale, periodo e intervallo di voto con mezzi punti. Filtri combinati, intervalli invertiti segnalati, anteprime private e riuso del dettaglio/modifica/eliminazione della fase 3.
- Home: ricerca generale con risultati Bevande/Locali distinti e cinque consumi recenti; nuova esperienza sempre raggiungibile. Stati di caricamento, errore con nuovo tentativo, vuoto e nessun risultato. Nomi e aggregazioni si aggiornano dopo scritture; un dettaglio cancellato dalla cascade smette di mostrare i dati rimossi.

**Nessuna nuova dipendenza.** File interessati: DAO/proiezioni SQL e repository, `domain/BrowseRules.kt` e snapshot, `ui/browse/`, quattro sezioni e navigazione, aggiornamento dei nomi nel modulo/dettaglio esperienza, anteprime ridotte in `PrivatePhotoStorage`, risorse italiane/vettori di categoria e test. Documenti aggiornati: README, ROADMAP, TECHNICAL, DATABASE, UI-UX e DECISIONS. Icona launcher, palette e temi conservati.

### Integrità e scelte della fase 4

Application ID `it.dos.doubtini`, database `doubtini.db`, schema/snapshot/trigger 1, versione app e configurazione debug invariati; nessuna migrazione o fallback distruttivo. Backup automatico/trasferimento sempre disabilitati. Nessun dato dimostrativo permanente, account, rete, analytics o acquisizione posizione.

Un unico catalogo transazionale osservabile legge anagrafiche, esperienze e proiezioni aggregate con sei query a numero fisso. Formule SQL condivise con le query singole precedenti, nessuna aggregazione duplicata nella UI e nessun Flow per ogni scheda. Filtri/ordinamenti fuori dal thread principale; media visualizzata con un decimale ma confronto sulla media reale. Parità risolte per nome/UUID, ultime esperienze per consumo/creazione/UUID. I prodotti senza esperienze rimangono nel catalogo con conteggio zero e voti null.

Rinomina limitata a nome/timestamp, ID e altri attributi preservati, controllo della versione attesa. Cancellazione locale in transazione con versione e conteggio confermati: un cambiamento richiede una nuova conferma. La pulizia foto riusa il protocollo di fase 3; un errore successivo al commit è segnalato come pulizia pendente, senza invitare a ripetere una cancellazione già riuscita. Anteprime entro 320 px con cache LRU di 8 MiB più immagini ancora visibili, decodifica I/O e stato foto illeggibile.

Ricerca parziale letterale case-insensitive; nessuna ricerca fuzzy. Periodo a giorni locali inclusivi, con Calendar per giorni di 23/25 ore e conversione dal DatePicker UTC. Lo storico mantiene il proprio vincolo prodotto/locale/null anche reimpostando i filtri. Filtri conservati nella sessione/ViewModel durante cambio tab e ricreazione, non dopo morte del processo. Nessuna nuova preferenza permanente o DataStore anticipato. Scelte reversibili I4 in DECISIONS.md.

### Verifiche della fase 4

Verifiche automatiche finali sull'AVD Medium_Phone_API_37.0 / Android 17, con database separati e sole fixture sintetiche. Immagini generate a runtime, nessun asset fotografico permanente. I 66 test strumentali precedenti sono inclusi nelle regressioni; aggiunti 19 test strumentali (7 catalogo/persistenza, 9 UI, 2 stato esperienza, 1 foto) e 11 unitari per ricerca/filtri/ordinamenti.

| Verifica | Esito effettivo |
|---|---|
| `:app:assembleDebug` | Riuscito |
| `:app:assembleRelease` | Riuscito, R8 incluso; APK non firmato/non pubblicato |
| `:app:testDebugUnitTest` | 40 test, zero fallimenti/errori/saltati |
| `:app:assembleDebugAndroidTest` | Riuscito |
| `:app:connectedDebugAndroidTest`, suite finale | 85 test, zero fallimenti/errori/saltati; `BUILD SUCCESSFUL` |
| `:app:lintDebug` | Zero errori, otto avvisi preesistenti |
| APK debug con aapt2/apksigner | ID/versione invariati, certificato coincidente con la baseline locale |
| Schema, manifest, firma e backup | Nessuna modifica ai relativi file; regressioni di persistenza/privacy superate |
| Ispezione visiva dell'agente | Sette schermate sintetiche acquisite dai test: bevanda, contesti, locale/prodotti, Diario e ricerca generale |

Copertura specifica: equivalenza aggregazioni bulk/singole e gruppo null, anagrafiche vuote/omonime, invalidazioni a conteggi invariati, modifica di un consumo vecchio senza spostare l'ultimo voto, rinomina con ID/attributi/coordinate sintetiche preservati, nomi aggiornati in modulo/dettaglio, versione obsoleta e conteggio di conferma cambiato, cascade e altri contesti intatti. Pulizia foto riuscita e fallita con ripresa; anteprima ridotta. Ricerca e filtri in AND, voti a mezzi punti, date inclusive/cambi d'ora, ordine stabile e gruppi mensili, scope storico, precompilazione, validazione rinomina e conferma/annullamento cancellazione. Errore di catalogo simulato con ritorno e nuovo tentativo; dettaglio svuotato dopo cascade. Regressioni di navigazione/temi, inserimento/edit/delete, foto/annullamenti, persistenza e protezioni incluse.

Comando finale, concluso in 3 minuti e 6 secondi (build già eseguite e valide riutilizzate quando aggiornate):

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:ANDROID_SERIAL = 'emulator-5554'
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' '-Pksp.incremental=false' :app:assembleDebug :app:assembleRelease :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.phase4Capture=true' --continue --console=plain
```

`phase4Capture` è facoltativo e acquisisce solo le fixture isolate di CatalogFlowTest per review locale; file diagnostici sotto `app/build/`, esclusi da Git. Il connected resta riservato all'emulatore: il runner può disinstallare l'app. Nessuna installazione, disinstallazione o lettura dei dati del Galaxy effettuata dall'agente. L'ispezione di screenshot di test non equivale a una prova manuale fisica.

Esiti intermedi: prima suite completa da 82 test con tre fallimenti UI. Corretti messaggio di esito che poteva coprire una scheda, errore rinomina duplicato tra dialogo e contenuto e selettore del test foto che cercava nell'albero semantico unito anziché nel figlio immagine. Successivi 16 test mirati superati. Una build successiva ha incontrato una cache KSP incrementale incoerente (`Number of loaded files in snapshots differs`): ripetuta con `-Pksp.incremental=false` soltanto nella riga di comando, senza modifiche globali o Gradle. Corretto inoltre il tipo dell'iniezione repository nel nuovo test di errore di lettura. La suite finale completa da 85 test è riuscita; nessuna asserzione rimossa o prova disabilitata.

Gli otto avvisi lint sono i sei della baseline più due `UseKtx` già presenti sulle Bitmap. I due controlli custom Lifecycle incompatibili rimangono non eseguiti; ciò limita la copertura lint. Nessuna modifica TLS o nuova dipendenza. Controllati diff/file candidati e pattern noti di segreti: soltanto sorgenti, XML e documentazione; nessun database, foto, APK, coordinata personale, chiave o configurazione locale. Il controllo euristico non è un audit assoluto dei segreti.

### Limiti e preparazione alla fase 5

Il Galaxy A54 resta il dispositivo principale per il collaudo manuale. **Nessuna prova fisica della fase 4 eseguita dall'agente**: il telefono non è collegato. Il collaudo comunicato dal proprietario riguarda la fase 3. Restano da verificare la consultazione con dati reali sul telefono, accessibilità TalkBack, API 24, archivi molto grandi e prestazioni misurate. Il catalogo è caricato in memoria per la Alpha personale; non sono stati introdotti paging o indici non necessari senza una misura che li giustifichi. Nessuna nuova migrazione di schema da provare.

Alla chiusura della fase 4, la fase 5 non era avviata; il nuovo incarico del 2026-12-09 autorizza ora esclusivamente il contesto geografico. Backup manuale ancora assente: aggiornare il Galaxy senza disinstallare o cancellare i dati, conservando la chiave debug locale fuori dal repository. Nessun APK, screenshot, database, foto o chiave destinati alla pubblicazione.

### Collaudo fisico della fase 4 comunicato dal proprietario – 2026-12-09

Il proprietario comunica il superamento di **tutti e nove i controlli manuali sul Samsung Galaxy A54**, relativi a conservazione di dati/fotografie, ricerca, consultazione, aggregazioni, registrazione precompilata, filtri, rinomina ed eliminazione dei locali. Verifiche eseguite dal proprietario, distinte dagli 85 test strumentali e dalle ispezioni sintetiche dell'agente. Nessun dato, coordinata o fotografia del collaudo è stato acquisito o pubblicato. La conferma riguarda la fase 4, non le future prove geografiche della fase 5.

## Fase 5 – Contesto geografico in primo piano

Incremento del 2026-12-09 limitato a FUN-008/009, interruttore di FUN-022 e UX-003/005/009. Main inizialmente pulito e coincidente con origin/main al commit di fase 4 `571b9af84f231a4d28c860b84e6e7a2bcdbb59a9`. Nessun lavoro di fase 6 o restyling generale.

- Acquisizione singola da provider di posizione Android disponibili, cancellabile quando l'app lascia il primo piano; attivazione automatica solo all'ingresso/ritorno visibile con riconoscimento abilitato e permesso preciso già concesso. Nessuna richiesta automatica dei permessi, nessun servizio di localizzazione, geofence, listener permanente o cronologia degli spostamenti.
- Nuovo locale con sola denominazione oppure posizione facoltativa acquisita su richiesta, rimuovibile prima del salvataggio. Coordinate WGS84 già previste nello schema, stessa transazione dell'esperienza. Il riuso/rinomina di un locale non ne modifica le coordinate.
- Matching Haversine locale: un candidato compatibile, più candidati con scelta manuale, nessun candidato, posizione approssimativa/imprecisa/obsoleta/indisponibile, permesso assente/negato e funzione disattivata sono stati distinti. Prossimità indicata senza affermare la presenza nel locale.
- Home con nome del locale, ultimo consumo completo di data/bevanda/voto/foto/nota e prodotti con media/ultimo voto/conteggio nel contesto corretto. Riutilizzate proiezioni SQL e componenti della fase 4, accesso al dettaglio e registrazione suggerita sempre modificabile/rimuovibile. Ricerca e consultazione manuali conservate; candidati evidenziati anche in Locali.
- Interruttore persistente in Impostazioni, default **spento**; disattivazione immediata e nessun nuovo rilevamento automatico. Salvataggio asincrono, errori visibili e riconoscimento sospeso senza reset dei dati. La sola acquisizione esplicita per un nuovo locale rimane facoltativamente disponibile anche con riconoscimento spento.

**Dipendenza introdotta:** DataStore Preferences 1.1.7 per una sola preferenza booleana privata. Posizione tramite LocationManagerCompat già disponibile, senza SDK Google/Places, libreria di rete o mappe. Nessun aggiornamento dello stack preesistente. Tema persistente, backup e ripristino rimangono alla fase 6.

File interessati: `domain/LocationRules.kt`, `data/location/`, `data/preferences/`, `ui/location/`, Application, navigazione/Home/Locali/Impostazioni, campi e stato salvabile del modulo, manifest, stringhe italiane, catalogo Gradle e test. Documenti aggiornati: README, ROADMAP, TECHNICAL, DATABASE, UI-UX, DECISIONS e checklist Galaxy. Palette, temi e icona launcher invariati.

### Soglie e conservazione dei dati

Parametri Alpha centralizzati in LocationPolicy: accuratezza massima 50 m, freschezza 120 s su orologio monotono, raccolta provider entro 10 s e limite complessivo 12 s. Candidato entro 40 m più accuratezza corrente (massimo 90 m per un fix utilizzabile). Posizione approssimativa o troppo imprecisa non può produrre un riconoscimento, anche se geograficamente vicina. Tutti i candidati compatibili sono mantenuti; nessuna selezione automatica del più vicino quando sono più di uno. Soglie iniziali da tarare sul Galaxy, senza trattarle come certezza di presenza.

Coordinate accettate nella bozza solo con scelta esplicita, poi salvate nella transazione di creazione del locale; nessuna posizione corrente salvata come storico. Il suggerimento geografico è applicato una sola volta all'apertura della nuova esperienza: rilevamenti successivi non ne cambiano il locale. Fix e candidati vengono rimossi in background, a funzione spenta o quando scadono. La scadenza invalida senza avviare altre richieste. Se il salvataggio dell'interruttore fallisce, la sessione resta sospesa e l'errore è visibile; il valore su disco precedente può riapparire al prossimo avvio.

Application ID `it.dos.doubtini`, nome `doubtini.db`, schema/snapshot/trigger 1, versione e configurazione firma debug invariati. Nessuna migrazione o fallback distruttivo. Backup automatico/trasferimento Android sempre disabilitati, anche per la nuova preferenza; niente dati permanenti di esempio o coordinate nei log. Dettagli e fonti Android in TECHNICAL.md, scelte I5 in DECISIONS.md.

### Verifiche della fase 5

Verifiche finali automatiche sull'AVD Medium_Phone_API_37.0 / Android 17. **50 test unitari e 107 strumentali superati, zero fallimenti/errori/saltati**. I precedenti 85 test strumentali e 40 unitari sono inclusi; nuovi 10 unitari e 22 strumentali (10 stato/cancellazioni, 7 UI, 3 persistenza, 2 piattaforma/privacy). Database, coordinate e immagini esclusivamente sintetici e isolati; il provider Android di prova non usa GPS o coordinate reali.

| Verifica | Esito effettivo |
|---|---|
| `:app:assembleDebug` | Riuscito |
| `:app:assembleRelease` | Riuscito, R8 incluso; APK non firmato/non pubblicato |
| `:app:testDebugUnitTest` | 50 test, nessun fallimento/errore/saltato |
| `:app:assembleDebugAndroidTest` | Riuscito |
| `:app:connectedDebugAndroidTest`, suite finale | 107 test, nessun fallimento/errore/saltato; `BUILD SUCCESSFUL` |
| `:app:lintDebug` | Zero errori, 16 avvisi |
| Test mirati finali LocationPlatformTest | Due test superati, incluso adattatore Android con provider sintetico e annullamento |
| APK debug con aapt2/apksigner | Package/versione invariati, certificato coincidente con la baseline locale |
| Integrità | Nessuna modifica a schema, DAO/repository Room, trigger o regole backup; regressioni precedenti superate |
| Ispezione visiva dell'agente | Home contestuale e associazione coordinate, screenshot sintetici dei test; nessuna prova fisica |

Copertura specifica: distanze simmetriche, antimeridiano/poli/antipodi, coordinate finite e limiti WGS84, singolo candidato e locali adiacenti/omonimi distinti, raggio con accuratezza, fix null/invalidi/vecchi/futuri e timestamp mancante, posizione approssimativa, permesso assente/revocato e nessun candidato. Ingresso visibile senza richieste duplicate, cancellazione e callback tardivo, interruttore spento e mancato salvataggio, letture preferenze fallite senza reset. Scadenza anche di «nessun candidato» senza nuovi rilevamenti automatici. Persistenza del flag dopo ricreazione DataStore, coordinate dopo ricreazione della bozza/riapertura Room, cambi/rimozioni senza alterare coordinate esistenti. Home con medie/ultimo voto/conteggi del solo locale, foto/nota, dettaglio/precompilazione, cambio/rimozione e salvataggio manuale senza permessi. Lifecycle UI di stop/ritorno verificato con owner controllato. Manifest senza background/foreground-service-location/Internet; il solo servizio interno Room preesistente resta non esportato.

L'adattatore Android è provato con provider sintetici dedicati, grant dei soli permessi del pacchetto di test installato e app-op mock temporaneo sull'emulatore, ripristinato a fine test. La prova verifica un fix reale attraverso le API Android, provider disabilitato, restituzione del fix impreciso entro il limite di raccolta mentre un altro provider non risponde e cancellazione. Non dimostra comportamento GPS reale/Samsung né il fallback API 24; il test della piattaforma mock richiede API 29+, ed è stato effettivamente eseguito su API 37.

Comando finale, concluso in **6 minuti e 16 secondi**, dalla radice con JDK 25:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:ANDROID_SERIAL = 'emulator-5554'
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' '-Pksp.incremental=false' :app:assembleDebug :app:assembleRelease :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.phase5Capture=true' --continue --console=plain
```

`phase5Capture` è facoltativo: acquisisce solo Home/modulo delle fixture di LocationFlowTest in `/data/local/tmp/doubtini-phase5-*.png`. Copie di review e report sotto `app/build/`, esclusi da Git, non allegati pubblicamente. Gradle/ADB usati esclusivamente con seriale dell'emulatore per installazioni e test; nessun comando sul telefono principale.

Esiti intermedi conservati: prima compilazione corretta per l'overload CancellationSignal effettivamente disponibile nel Core dichiarato. Prima suite mirata: 18 test, 17 superati e un selettore semantico UI errato; mantenute le tre asserzioni statistiche e corretto il selettore dell'albero non unito. Prima suite completa: 106 test, 104 superati; due fallimenti delle fixture piattaforma (asserzione che escludeva anche il servizio Room preesistente e app-op mock non abilitato a livello UID). Corretto il test senza modificare servizi o permessi di produzione per aggirarlo, avviando la prova dell'adattatore in Activity visibile; i due test mirati successivi sono riusciti. Aggiunta poi la regressione di scadenza senza candidati: suite finale completa da 107 tutti superati, nessuna prova disabilitata o saltata.

Il primo lint/release offline non poteva risolvere `datastore-preferences-jvm:1.1.7`, necessario ai controlli lint ma non ancora in cache. Ripetuto online con HTTPS verificato, senza modifiche TLS/globali; verifica finale offline riuscita. L'emulatore al boot mostrava un ANR di System UI, osservato e chiuso prima dei test; non era un crash dell'app. Rimangono avvisi di Java 25/protobuf, Criteria deprecata nel solo test mock e packaging dei simboli nativi (ora anche `libdatastore_shared_counter.so`).

Lint finale: nove `GradleDependency`, due `NewerVersionAvailable`, una label Activity ridondante, un `ObsoleteLintCustomCheck` e tre `UseKtx` (due Bitmap preesistenti e suggerimento String.toUri nel nuovo collegamento alle impostazioni). Il numero include i confronti di versione disponibili dopo il download online; nessun aggiornamento generale effettuato per inseguirli. I due controlli custom Lifecycle incompatibili **non sono eseguiti**, come nelle fasi precedenti. Nessun errore lint, baseline o esclusione generale introdotta. L'annotazione MissingPermission dell'adattatore è limitata al punto protetto dai controlli runtime/revoca; non sostituisce la gestione dei permessi.

Diff e file candidati controllati: sorgenti/Gradle/XML/documentazione, nessun DB, foto, APK, chiave, coordinata personale o configurazione riservata; scansione euristica senza indicatori noti di segreti. Questo controllo non è un audit assoluto. Checklist fisica predisposta, non eseguita e non dichiarata superata.

### Limiti e collaudo sul campo

Il Galaxy A54 è collegato durante questa attività, ma **non viene usato dal runner** e la sua installazione/dati non sono modificati o letti. Il filtro del provider connected di AGP è stato verificato nel sorgente locale: `ANDROID_SERIAL=emulator-5554` limita i dispositivi selezionati; l'output dei test identifica soltanto l'AVD. Nessuna prova fisica della fase 5 da parte dell'agente. Le prove geografiche in interni e tra locali adiacenti restano da eseguire con la [checklist Galaxy](docs/PHASE5-GALAXY-CHECKLIST.md), senza pubblicare coordinate o immagini personali.

I locali già registrati **senza coordinate restano manuali**: aggiunta/correzione delle coordinate di un locale esistente è O-003, non introdotta silenziosamente in questa fase. Nessuna accuratezza originaria dei locali è memorizzata nel modello preesistente. Non verificati API 24 su dispositivo/emulatore dedicato, comportamento OEM Samsung/permessi reali sul campo, TalkBack, consumo energetico misurato e taratura delle soglie. Il provider di sistema può essere indisponibile offline/in interni; l'app conserva tutte le funzioni manuali e non richiede Internet.

La fase 6 **non è avviata**. Backup manuale e recupero dopo disinstallazione non sono ancora disponibili; aggiornare le Alpha senza cancellare dati e con la chiave debug locale già in uso. Nessun APK o allegato diagnostico destinato al repository.

### Collaudo fisico della fase 5 comunicato dal proprietario

Nel pacchetto grafico della fase 5.1 il proprietario comunica «checklist fatta» sul Samsung Galaxy A54. Si registra questa attestazione complessiva, senza attribuirla all'agente né dedurre misure, tarature o esiti individuali. Non sono stati acquisiti dati del telefono. Le soglie esistenti restano invariate; la conferma non riguarda il restyling successivo.

## Fase 5.1 – Midnight Amber / Speakeasy

Incarico limitato al restyling, partendo da main pulito e pubblicato `a665bdc6a5ed969e7ef67e2a7f3ea3b84ddb214c`. Letti integralmente AGENTS, README, docs e i tre documenti del pacchetto esterno; esaminati direttamente tutti i riferimenti, preview e vettori. Roadmap formalizzata prima dell'intervento. Midnight Amber sostituisce Wine & Gold conservandone lo storico in BRAND e DECISIONS.

- Palette scura approvata, traduzione chiara proposta e modalità automatica/forzate; ruoli Material 3, barre di sistema e logo seguono il tema effettivo dell'app. Il colore dinamico rimane disattivato.
- Playfair Display per titoli, Inter per interfaccia e cifre tabulari; font statici locali non modificati, copyright e licenze OFL incorporati. Nessuna nuova dipendenza Gradle o richiesta di rete a runtime. Provenienza e hash in ASSET-NOTICES.
- Design system Compose con raggi, spazi, ricerca, pulsanti da almeno 48 dp, chip con segno di selezione, sezioni e stelle frazionarie. Navigazione con icona/testo e sottolineatura della sezione attiva; Nuova esperienza in spazio misurato sopra i tab.
- Restyling Home generale/contestuale, Bevande, Locali, Diario, dettagli, modulo nuovo/modifica, Impostazioni e stati vuoti/errore/posizione. Campi e conferme invariati, locale sempre facoltativo, nove voti senza preselezione e una sola foto. Media, ultimo voto e conteggi distinti nei contesti corretti, anche Senza locale.
- Anteprima prodotto dall'ultima esperienza con foto, derivata dal catalogo in un passaggio fuori dal main thread, con cache privata precedente; icona di categoria in assenza/errore. Foto intera nei dettagli/modulo (Fit), anteprime di lista ritagliate (Crop). Nessuna immagine stock o dato dimostrativo permanente.
- Logo orizzontale/completo da tracciati forniti; icona con solo simbolo Midnight/Amber, adaptive/round/legacy/monochrome. Foreground leggermente ridotto rispetto all'SVG per mantenere anche lo stecchino entro il cerchio sicuro. Le vecchie bitmap Android sono rimosse; nessun mockup incorporato.

File principali: `ui/theme/`, `ui/components/`, schermate `ui/`, sola derivazione foto di presentazione in BrowseViewModel, vettori/font/licenze e test. Nessuna modifica a dominio, Room, DAO, repository dati, storage foto, schema/snapshot 1, nome `doubtini.db`, ID `it.dos.doubtini`, versione app, firma debug, regole backup, permessi, provider o soglie geografiche. Nessuna migrazione o fallback distruttivo. Nessuna funzione della fase 6.

### Verifiche della fase 5.1

Verifiche finali del 2026-12-09 su AVD Medium_Phone_API_37.0 / Android 17. **54 unitari e 113 strumentali superati, zero fallimenti/errori/saltati**; tutti i precedenti 50/107 inclusi. Aggiunti quattro unitari (contrasto esteso e stelle) e sei strumentali (due itinerari visivi, testo grande, icone/licenze, thumbnail dopo consumo senza foto e quattro stati vuoti in temi forzati). Fixture esclusivamente sintetiche, database isolati e immagini generate a runtime. Nessun test disabilitato o saltato.

| Verifica | Esito effettivo |
|---|---|
| `:app:assembleDebug` | Riuscito |
| `:app:assembleRelease` | Riuscito, R8 incluso; APK non firmato/non pubblicato |
| `:app:testDebugUnitTest` | 54 test, zero fallimenti/errori/saltati |
| `:app:assembleDebugAndroidTest` | Riuscito |
| `:app:connectedDebugAndroidTest`, suite finale | 113 test, zero fallimenti/errori/saltati; `BUILD SUCCESSFUL` |
| `:app:lintDebug` | Zero errori, 23 avvisi descritti sotto |
| Prove mirate precedenti | Otto test riusciti: ricreazione/ritorno, data/ora e sei prove di restyling |
| Contrasto automatico | Testo ≥ 4,5:1 nelle coppie usate e contorni dei controlli ≥ 3:1 nei due temi |
| APK debug con aapt2/apksigner | Package/versione invariati, certificato SHA-256 coincidente con baseline locale; font/licenze e icone legacy/adaptive/monochrome impacchettati |
| Ispezione dell'agente | Schermate sintetiche dei due temi, vuoti, dettagli/modulo, Home con/senza locale, posizione negata/ambigua, foto/mezze stelle e maschere icona a 24/48/108 px |

Comando finale effettivo, concluso in **7 minuti**, senza modifiche alla configurazione globale:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:ANDROID_SERIAL = 'emulator-5554'
.\gradlew.bat --offline --no-configuration-cache --no-daemon --max-workers=2 '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' '-Pkotlin.compiler.execution.strategy=in-process' '-Pksp.incremental=false' :app:assembleDebug :app:assembleRelease :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.phase51Capture=true' --continue --console=plain
```

`phase51Capture` è facoltativo e acquisisce solo le fixture isolate in `/data/local/tmp/doubtini-phase51-*.png`; copie e tavole diagnostiche sotto `app/build/`, ignorate da Git. Nessuna immagine di review destinata alla pubblicazione. Il runner resta limitato all'emulatore mediante ANDROID_SERIAL; nessun comando sul telefono.

Lint: i 16 avvisi precedenti (9 GradleDependency, 2 NewerVersionAvailable, 1 ObsoleteLintCustomCheck, 1 RedundantLabel, 3 UseKtx), più 4 VectorPath per il lettering originale di 5351 caratteri nei quattro loghi, 2 MonochromeLauncherIcon sui file v26 e 1 ModifierParameter sul default dimensionato dell'anteprima. Le icone monocromatiche sono effettivamente presenti nella variante v33 e verificate a runtime su API 37; mantenuta la separazione per versione senza soppressioni lint. Conservato il lettering vettoriale fornito senza semplificazioni visive; nessuna misura prestazionale su telefono. Il suggerimento ModifierParameter riguarda lo stile dell'API Compose, non un errore di layout rilevato. I due controlli custom Lifecycle incompatibili restano non eseguiti. Nessun aggiornamento dello stack, baseline o esclusione generale introdotta. Restano gli avvisi Java 25/protobuf e Criteria deprecata del test mock.

Diff e file candidati controllati: sorgenti, risorse di produzione, font ufficiali con licenze e documentazione; nessun DB, foto, APK, chiave, configurazione riservata o mockup. Scansione euristica senza indicatori noti di segreti; non è un audit assoluto. Identità tecnica di commit senza indirizzi personali; nessuna modifica alle impostazioni Git globali.

Esiti intermedi conservati: prima build debug/unitari/compilazione test riuscita. Prima suite mirata 14 prove con due fallimenti: stecchino fuori dal cerchio sicuro e IME ripristinata che intercettava Indietro; ridotto il simbolo e reso esplicito il controllo della tastiera. Prima suite completa 111 prove con due fallimenti, tutti gli altri riusciti: selettore del giorno «15» ambiguo con l'orario 15:xx nell'interfaccia sottostante, ed Espresso closeSoftKeyboard in gara con la connessione di input dopo ricreazione. Ora il test seleziona la data accessibile completa e attende l'inset IME nascosto tramite API Android prima di provare Indietro. Le asserzioni su giorno/ora, bozza conservata, conferma di scarto e ritorno non sono state rimosse o indebolite. Corretto inoltre un import dp omesso durante pulizia e l'esportazione opzionale della tavola icone diagnostica; nessuna modifica alla logica di dominio per aggirare i test.

### Ispezione e limiti

Ispezionate schermate native con sole fixture sintetiche: tutte le sezioni, Home con/senza contesto nei due temi, dettagli e confronto/null, nuovo/modifica, foto assente, filtri, Impostazioni e testo grande. Layout adattati ai contenuti reali; il marchio usa il vettore piatto fornito, senza l'effetto metallico dei mockup. Locali e Diario seguono il design system, come richiesto, senza mockup dedicati. Font Playfair statici dal repository ufficiale precedente ai variable font per uniformità con min API 24. Scelte e licenze in BRAND/ASSET-NOTICES.

Il Galaxy collegato è rimasto escluso da runner, installazioni e letture: **nessuna prova fisica 5.1 dell'agente**. Preparata [checklist visiva Galaxy](docs/PHASE51-GALAXY-CHECKLIST.md). Restano approvazione visiva della proposta chiara, verifica OEM Samsung/icone a tema e resa su foto personali, TalkBack reale e prove API 24. Il test di testo grande è automatico e non equivale a un collaudo completo di ogni schermata e dimensione. Non sono state misurate prestazioni, consumo energetico o tempi di registrazione. Screenshot/report rimangono in `app/build/` o temporanei dell'emulatore, esclusi da Git.

Fase 6 non avviata. Nessun APK pubblicato; backup manuale ancora assente. Gli aggiornamenti sul Galaxy dovranno preservare installazione/dati e firma debug locale.
