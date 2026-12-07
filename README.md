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

**Fase 0 completata.** Ispezione eseguita il 2026-12-04 sulla baseline `83aa7c8`, integrata con l'esito positivo dei test strumentali Gradle e della verifica manuale di avvio comunicati dal proprietario. Il progetto contiene il template Android Studio con il saluto «Hello Android!», il tema predefinito e due test di esempio. Le funzionalità descritte nei documenti non sono ancora implementate. Le fasi 1–7 non sono state avviate.

Prima di intervenire, leggere `AGENTS.md` e tutta la documentazione collegata. Le osservazioni seguenti descrivono lo stato effettivo; non modificano le decisioni approvate.

## Struttura del progetto

Un solo modulo applicativo `:app`, configurazione Gradle Kotlin DSL e catalogo versioni in `gradle/libs.versions.toml`. Namespace, application ID e package dei sorgenti sono `it.dos.doubtini`; versione applicativa `1.0`, codice `1`.

- `app/src/main/`: manifest, `MainActivity`, tema Compose e risorse launcher del template.
- `app/src/test/`: un test JUnit locale sull'addizione.
- `app/src/androidTest/`: un test del package tramite `AndroidJUnitRunner`.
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
| Test dichiarati | JUnit 4.13.2, AndroidX JUnit 1.1.5, Espresso 3.5.1; test Compose governati dalla BOM |
| Resolver toolchain | Foojay convention plugin 1.0.0 |
| Android Studio rilevato | Build `AI-262.10968.63.2622.17032966` |

Le versioni effettive AndroidX differiscono da alcune dichiarazioni per la risoluzione delle dipendenze transitive. Non sono state aggiornate librerie o versioni Gradle/SDK durante la fase 0. La voce Kotlin 2.3.21 mostrata da `gradlew --version` appartiene a Gradle, non al compilatore dell'app.

La coppia AGP 9.5 / Gradle 9.6.0 e API 37 rispetta la [matrice Android ufficiale](https://developer.android.com/build/releases/agp-9-5-0-release-notes). Java 25 è eseguibile da Gradle 9.1 in poi secondo la [matrice Gradle](https://docs.gradle.org/current/userguide/compatibility.html). L'assenza del plugin `org.jetbrains.kotlin.android` è coerente con il [Kotlin integrato in AGP 9](https://developer.android.com/build/migrate-to-built-in-kotlin). La matrice generale di [Kotlin Gradle Plugin](https://kotlinlang.org/docs/gradle-configure-project.html) indica per 2.2.10 un intervallo di pieno supporto precedente a questa toolchain: la baseline va valutata anche tramite le build effettive, senza dedurne una compatibilità universale con futuri plugin.

## Compatibilità con l'architettura documentata

Kotlin, Compose e Material 3 sono già presenti; il modulo unico è compatibile con `TECHNICAL.md`. Navigation Compose, ViewModel con stato osservabile, repository, Room, DataStore e KSP non sono ancora configurati: sono lavoro delle fasi successive, non errori della baseline. La versione KSP andrà verificata quando sarà introdotto Room; non serve aggiungerla ora. Non sono presenti client remoti, account, sincronizzazione o servizi di posizione.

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

I test esistenti verificano solo un'addizione e il package dell'app: non costituiscono copertura dei requisiti funzionali ancora da implementare. Lint segnala dipendenze dichiarate datate, una label ridondante e sette colori inutilizzati del template. L'avviso `ObsoleteLintCustomCheck` esclude `UnsafeLifecycleWhenUsage` e `RepeatOnLifecycleWrongUsage` dall'analisi: il successo di lint non implica che questi controlli siano stati eseguiti. La mancata rimozione dei simboli di `libandroidx.graphics.path.so` è un avviso di packaging, non un errore di compilazione.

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

- Il tema del template usa colori viola e `dynamicColor = true`, diversamente da Wine & Gold e dalla palette identitaria di `BRAND.md`. Il testo «Hello Android!» è in inglese e nel codice. L'allineamento di tema, navigazione e testi appartiene alla fase 1, non eseguita.
- Il manifest ha `allowBackup="true"` e le regole backup/data extraction sono quelle del template, senza esclusioni effettive. Questo consente il backup automatico dei futuri dati dell'app secondo le [regole Android](https://developer.android.com/identity/data/autobackup), in contrasto con la strategia locale/manuale documentata. Va allineato prima di introdurre dati personali; non sono state cambiate regole di privacy nella fase 0.
- Il commento in `backup_rules.xml` afferma erroneamente che il file è ignorato prima di API 31: per questa app le regole legacy servono sui dispositivi fino ad Android 11, mentre da Android 12 si usano le data extraction rules. Nessun contenuto personale è attualmente gestito dall'app.
- Il logo definitivo manca, come già previsto da `BRAND.md`; l'icona Android provvisoria non impedisce di iniziare la shell UI.
- I riferimenti al progetto «non ancora ispezionato» nel registro decisionale descrivono la redazione iniziale dei documenti; gli esiti aggiornati della fase 0 sono riportati qui. Nessuna decisione approvata è stata modificata.

## Prontezza per la fase 1

**Fase 0 completata; il progetto è pronto per la fase 1.** Alle build, ai test locali e ai controlli iniziali si aggiungono il test strumentale Gradle con esito `BUILD SUCCESSFUL` e la verifica manuale di avvio sull'emulatore comunicati dal proprietario. Il problema HTTPS di Avast è documentato come incidente dell'ambiente di sviluppo risolto per la verifica, senza modifiche SSL nel repository. La fase 1 non è stata avviata e richiede una nuova istruzione del proprietario.

Le differenze grafiche del template saranno affrontate nella fase 1 solo quando richiesta; il backup automatico va allineato alla strategia documentata prima di introdurre dati personali. Firma di distribuzione, logo finale e licenza restano decisioni/lavori separati e non sono stati scelti in fase 0.
