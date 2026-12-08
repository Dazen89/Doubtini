# Doubtini

Assistente personale alla scelta di bevande, alimentato dalle proprie esperienze di consumo. Aiuta a ricordare cosa è piaciuto, cosa evitare e in quali locali una bevanda è stata apprezzata maggiormente.

- Nome provvisorio: Doubtini
- Package Android: `it.dos.doubtini`
- Piattaforma iniziale: Android nativo
- Perimetro: versione 1.0, utilizzo personale, dati locali, senza account o server
- Repository GitHub: [Dazen89/Doubtini](https://github.com/Dazen89/Doubtini), visibilità pubblica verificata il 2026-12-04
- Licenza del codice e degli asset: da definire dal proprietario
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

## Stato

**Fasi 0 e 1 completate; fase 1 verificata il 2026-12-07.** La shell Compose include Wine & Gold, temi chiaro/scuro/sistema, Home, Bevande, Locali e Diario, Impostazioni separate e accesso a Nuova esperienza dalle quattro sezioni. Le schermate mostrano stati iniziali privi di dati; Nuova esperienza è uno stub esplicito, senza registrazione o salvataggio. Build debug, quattro test unitari, dieci test UI e lint riusciti. Nessun database, foto, posizione o backup implementato. Le fasi 2–7 non sono state avviate. Gli esiti della fase 0 restano conservati sotto come storico.

Prima di intervenire, leggere `AGENTS.md` e tutta la documentazione collegata. Le osservazioni seguenti descrivono lo stato effettivo; non modificano le decisioni approvate.

## Struttura del progetto

Un solo modulo applicativo `:app`, configurazione Gradle Kotlin DSL e catalogo versioni in `gradle/libs.versions.toml`. Namespace, application ID e package dei sorgenti sono `it.dos.doubtini`; versione applicativa `1.0`, codice `1`.

- `app/src/main/`: manifest, `MainActivity`, shell in `ui/DoubtiniApp.kt`, navigazione, componenti, sei schermate e tema Compose; risorse launcher Android invariate.
- `app/src/test/`: quattro test JUnit su modalità tema, palette approvata e contrasto.
- `app/src/androidTest/`: dieci test Compose su navigazione, stato salvabile, temi, schermo compatto e testo ingrandito tramite `AndroidJUnitRunner`.
- `gradle/wrapper/`, `gradlew`, `gradlew.bat`: Wrapper tracciato nel repository.
- `docs/`: requisiti e architettura di riferimento; nessun database, repository o modello applicativo già implementato.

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
| Test dichiarati (fase 1) | JUnit 4.13.2, AndroidX JUnit 1.3.0, Espresso 3.7.0; test Compose governati dalla BOM |
| Resolver toolchain | Foojay convention plugin 1.0.0 |
| Android Studio rilevato | Build `AI-262.10968.63.2622.17032966` |

Le versioni effettive AndroidX differiscono da alcune dichiarazioni per la risoluzione delle dipendenze transitive. Non sono state aggiornate librerie o versioni Gradle/SDK durante la fase 0. La voce Kotlin 2.3.21 mostrata da `gradlew --version` appartiene a Gradle, non al compilatore dell'app.

La coppia AGP 9.5 / Gradle 9.6.0 e API 37 rispetta la [matrice Android ufficiale](https://developer.android.com/build/releases/agp-9-5-0-release-notes). Java 25 è eseguibile da Gradle 9.1 in poi secondo la [matrice Gradle](https://docs.gradle.org/current/userguide/compatibility.html). L'assenza del plugin `org.jetbrains.kotlin.android` è coerente con il [Kotlin integrato in AGP 9](https://developer.android.com/build/migrate-to-built-in-kotlin). La matrice generale di [Kotlin Gradle Plugin](https://kotlinlang.org/docs/gradle-configure-project.html) indica per 2.2.10 un intervallo di pieno supporto precedente a questa toolchain: la baseline va valutata anche tramite le build effettive, senza dedurne una compatibilità universale con futuri plugin.

## Compatibilità con l'architettura documentata

Kotlin, Compose e Material 3 erano già presenti; la fase 1 aggiunge Navigation Compose 2.9.8 nel modulo unico, mantenendo la toolchain e le librerie applicative esistenti. Solo le dipendenze di test AndroidX sono aggiornate per l'errore effettivo su API 37 descritto sotto. Lo stato UI del tema usa Compose `rememberSaveable`. ViewModel/repository saranno introdotti con le sorgenti e la logica effettive; Room, DataStore e KSP restano alle fasi successive. La versione KSP andrà verificata quando sarà introdotto Room. Non sono presenti client remoti, account, sincronizzazione o servizi di posizione.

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
- Il manifest ha `allowBackup="true"` e le regole backup/data extraction sono quelle del template, senza esclusioni effettive. Questo consente il backup automatico dei futuri dati dell'app secondo le [regole Android](https://developer.android.com/identity/data/autobackup), in contrasto con la strategia locale/manuale documentata. Va allineato prima di introdurre dati personali; non sono state cambiate regole di privacy nella fase 0.
- Il commento in `backup_rules.xml` afferma erroneamente che il file è ignorato prima di API 31: per questa app le regole legacy servono sui dispositivi fino ad Android 11, mentre da Android 12 si usano le data extraction rules. Nessun contenuto personale è attualmente gestito dall'app.
- Il logo definitivo manca, come già previsto da `BRAND.md`; l'icona Android provvisoria non impedisce di iniziare la shell UI.
- I riferimenti al progetto «non ancora ispezionato» nel registro decisionale descrivono la redazione iniziale dei documenti; gli esiti aggiornati della fase 0 sono riportati qui. Nessuna decisione approvata è stata modificata.

## Passaggio dalla baseline alla fase 1

La fase 0 è completata con i risultati storici sopra. Il proprietario ha successivamente autorizzato la sola fase 1, implementata il 2026-12-07. Il tema, la navigazione e i test di esempio del template sono stati sostituiti dall'incremento descritto sotto.

Il backup automatico del template va ancora allineato alla strategia documentata prima di introdurre dati personali. Firma di distribuzione, logo finale e licenza restano decisioni/lavori separati. Nessun commit, push o avvio della fase 2 autorizzato.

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

L'agente ha avviato l'APK debug sull'emulatore e ispezionato screenshot locali della Home chiara, delle Impostazioni e della Home scure, verificando testi, palette, selezione e barre di sistema. Questa ispezione tramite ADB è distinta dai test automatici e non è una prova manuale effettuata dal proprietario. Screenshot e report sono rimasti negli output locali ignorati da Git.

Non eseguite prove su dispositivo fisico, API 24 o con TalkBack reale; la verifica al 200% è automatica sulla schermata Impostazioni, non un collaudo visivo completo di tutte le schermate a ogni dimensione. Build release non rieseguita nella fase 1. La persistenza delle preferenze tra sessioni resta alla fase 6. Nessun commit, push o lavoro della fase 2.

### Ambiente di verifica della fase 1

Il primo download di Navigation Compose è stato bloccato dall'errore HTTPS `PKIX path building failed` già osservato nella fase 0. Il JBR installato non espone `Windows-ROOT`; è stata usata per la sola esecuzione Gradle una copia dei certificati Java con la CA antivirus già attendibile per Windows. Copia e certificato esportato sono stati creati solo in `app/build/phase1-trust/`, verificato come ignorato da Git, e rimossi a fine verifica. Nessuna modifica al JDK, all'archivio certificati di Windows, ai file SSL/Gradle del progetto o alla validazione HTTPS. I successivi controlli offline usano gli artefatti scaricati in cache.

Un primo tentativo connected non ha avviato i test: timeout ADB nella lettura delle proprietà del dispositivo, `Unknown API Level` e nessun dispositivo compatibile per il runner. Un'esecuzione successiva di build/unit test/lint/compilazione test ha completato i task ma è terminata con timeout nella scrittura del report della configuration cache. Questi tentativi non sono conteggiati come verifiche superate.

Con l'emulatore nuovamente responsivo, i dieci test UI sono inizialmente falliti prima delle asserzioni: la vecchia Espresso 3.5.1 usava `InputManager.getInstance` tramite riflessione, assente su API 37. Le sole dipendenze di test sono state aggiornate a Espresso 3.7.0 e AndroidX JUnit 1.3.0; la [release ufficiale](https://developer.android.com/jetpack/androidx/releases/test#espresso-3.7.0) documenta espressamente la sostituzione di questa chiamata. Il min SDK richiesto dai test è 21, compatibile con il min 24 dell'app.

Per ridurre la pressione sulle risorse locali sono stati fermati i daemon di build della sessione rimasti inattivi e riavviato l'AVD esistente senza finestra/snapshot, con rendering software, Vulkan disattivato e due core, solo tramite opzioni di avvio. Sono stati richiesti 1536 MB, ma il log dell'emulatore documenta l'aumento automatico a 4096 MB per questa immagine: la riduzione effettiva di RAM dell'AVD non è stata ottenuta. Le verifiche successive usano due worker Gradle, JVM di build da 1 GB, compilatore Kotlin nel processo e configuration cache disattivata per la singola esecuzione. Nessuna impostazione persistente dell'AVD o del progetto è stata cambiata.

Un'esecuzione intermedia con le nuove dipendenze di test ha prodotto cinque successi e cinque fallimenti: il FAB esteso non esponeva l'etichetta nell'albero accessibile e un dialogo ANR della System UI dell'emulatore sottraeva il focus all'app. Aggiunta al FAB la descrizione italiana «Nuova esperienza», verificata dai test; i ritorni Espresso attendono l'idle Compose senza pause temporizzate. Il dialogo di sistema è stato chiuso e la UI verificata prima del nuovo tentativo. Nessuna asserzione è stata eliminata o disabilitata.
