# Doubtini – Architettura tecnica

Revisione 1.2 – 2026-12-09 (fase 5.1)

## Repository pubblico e igiene Git

Il repository GitHub deve essere pubblico. La verifica della fase 0 del 2026-12-04 ne ha confermato la visibilità pubblica; inventario tecnico, comandi riproducibili, risultati e limiti sono nel [README](../README.md). Il `.gitignore` esclude `local.properties`, cache e output di build, configurazioni locali contenenti segreti, keystore (`*.jks`, `*.keystore`), file di credenziali di firma e backup personali (`*.doubtini`). Escludere database, foto e altri dati personali dai percorsi di lavoro o di esportazione effettivi. Conservare invece Gradle Wrapper, sorgenti, risorse autorizzate, schemi Room e fixture sintetiche necessari a build e test. Non aggiungere pattern generici che nascondano risorse legittime.

Prima della pubblicazione, verificare file tracciati e cronologia Git, non solo il `.gitignore`; controllare anche log e screenshot. Non includere credenziali nei file di build: eventuali configurazioni future di firma devono usare file locali esclusi o segreti CI, senza compromettere la build debug. Non caricare backup o dati reali nelle issue, nelle PR, negli artefatti CI o nelle release. Verificare i diritti su immagini, font, icone e dipendenze; nessuna licenza del progetto è ancora approvata. Se emergono dati sensibili o segreti, interrompere la pubblicazione e concordare la bonifica; ruotare/revocare i segreti eventualmente esposti.

## Stack di riferimento

| Componente | Scelta |
|---|---|
| Piattaforma / package | Android nativo / `it.dos.doubtini` |
| Linguaggio | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigazione | Navigation Compose |
| Persistenza | SQLite tramite Room |
| Preferenze | DataStore |
| Architettura | MVVM + Repository |
| Backup | JSON + ZIP, estensione `.doubtini` |
| Ambiente | Android Studio, Git/GitHub |

Non fissare versioni SDK, AGP, Kotlin, Gradle o librerie senza ispezionare il progetto inizializzato. Mantenere configurazione compatibile e documentare requisiti di build effettivi. Nessun servizio a pagamento richiesto per il perimetro iniziale. Non creare un backend o una rete di sincronizzazione.

## Organizzazione del codice

Struttura indicativa, adattabile al progetto reale; un modulo applicativo è sufficiente inizialmente.

```text
app/src/main/java/it/dos/doubtini/
  data/
    local/          # Room database, entity, DAO, migration
    repository/     # implementazioni repository
    storage/        # copie private delle foto
    backup/         # serializzazione, validazione, ripristino
    preferences/    # DataStore
    location/       # accesso alla posizione, matching locale
  domain/           # modelli, contratti repository e logica condivisa
  ui/
    navigation/
    theme/
    components/
    home/
    products/
    venues/
    diary/
    experience/
    settings/
```

Compose -> ViewModel -> Repository -> sorgenti locali. Stato UI osservabile (StateFlow o equivalente), raccolta consapevole del lifecycle. Coroutine per I/O, operazioni Room asincrone e transazioni per scritture correlate. Non introdurre livelli/use case che non hanno una responsabilità concreta. Iniezione delle dipendenze semplice e testabile; non imporre framework DI senza motivo.

### Struttura UI della fase 1 (2026-12-07)

La shell usa Navigation Compose 2.9.8, aggiunta nel catalogo versioni senza aggiornare AGP, Kotlin, SDK o Compose BOM. La linea 2.9 richiede Kotlin almeno 2.0 ed è compatibile con il compilatore 2.2.10 esistente; la 2.9.8 include correzioni per il back predittivo ([note AndroidX](https://developer.android.com/jetpack/androidx/releases/navigation#2.9.8)). La compatibilità effettiva va verificata con le build indicate nel README.

I test UI su API 37 hanno rilevato un'incompatibilità della vecchia Espresso 3.5.1 del template: `NoSuchMethodException: InputManager.getInstance`, prima delle asserzioni. Aggiornate esclusivamente le dipendenze di test a Espresso 3.7.0 e AndroidX JUnit 1.3.0; la [release ufficiale di Espresso](https://developer.android.com/jetpack/androidx/releases/test#espresso-3.7.0) sostituisce proprio la chiamata riflessiva e richiede min SDK 21, inferiore al min 24 dell'app. Nessuna modifica alle versioni delle librerie applicative esistenti.

`MainActivity` ospita `DoubtiniApp`; `ui/navigation/Destination.kt` definisce le quattro sezioni e le due destinazioni separate. La barra inferiore appare solo nelle sezioni principali. Selezione singola, salvataggio/ripristino dello stato dei tab e ritorno alla Home evitano di accumulare le selezioni nella cronologia. Impostazioni si apre dalla Home; Nuova esperienza si apre sopra la sezione corrente e Indietro la ripristina. I contenuti hanno scorrimento verticale, spazio per il pulsante principale e larghezza massima di 640 dp.

Le schermate iniziali sono prive di dati e di I/O; non richiedono ancora ViewModel, repository o sorgenti locali. Lo stato osservabile Compose del tema è conservato con `rememberSaveable`: mantiene selezione durante navigazione e ricreazione dell'Activity, senza promessa di persistenza dopo una nuova sessione. Automatico è il valore iniziale e segue la configurazione di sistema anche mentre l'app è aperta. DataStore e persistenza delle preferenze restano alla fase 6. Nessun campo esperienza viene acquisito o salvato.

I colori Material 3 sono espliciti in entrambi i temi e non usano colori dinamici; le barre di sistema seguono il tema selezionato. Testi italiani in `strings.xml`, versione visualizzata da una risorsa generata dal `versionName` Gradle, icone di navigazione vettoriali disegnate nel progetto. Le risorse launcher Android restano quelle esistenti. I test di esempio sono sostituiti da test mirati a temi, contrasto, navigazione, ricreazione e testo ingrandito. Esiti effettivi e limiti nel README.

## Persistenza locale della fase 2 (2026-12-08)

Room runtime/compiler 2.8.5 e KSP 2.3.15, con coroutine Android 1.9.0 dichiarate direttamente perché usate dal livello dati. Room 2.8 richiede min SDK 23 e Kotlin almeno 2.0, compatibili con min 24 e Kotlin/Compose compiler 2.2.10 del progetto ([note Room](https://developer.android.com/jetpack/androidx/releases/room), [release KSP](https://github.com/google/ksp/releases)). Nessun plugin Room Gradle aggiuntivo: il compilatore esporta lo schema con `room.schemaLocation`; lo stesso snapshot è incluso solo negli asset dei test Android. Compatibilità effettiva confermata dalle build debug/release con la toolchain esistente.

`DoubtiniApplication` espone un solo `DiaryRepository` inizializzato in modo lazy. L'implementazione `RoomDiaryRepository` usa quattro DAO (prodotti, locali, esperienze e statistiche) e la singola istanza DB; nessuna schermata accede a Room e nessun dato è precaricato. Le operazioni Room sono suspend/Flow e le scritture correlate usano `withTransaction`. La shell UI resta quella della fase 1; ViewModel e registrazione via interfaccia saranno collegati nella fase 3. La costruzione lazy non apre un database al solo avvio della shell.

Il database ha nome stabile `doubtini.db` e versione 1; schema esportato e trigger supplementari sono descritti in DATABASE.md. Non sono presenti `allowMainThreadQueries`, fallback distruttivi, cancellazione/ripristino automatico del file, seed o client remoti. In caso di versione non gestita si conserva il file e si richiede una migrazione esplicita.

## Backup Android e aggiornamenti Alpha

Prima di usare il repository persistente sono stati impostati `allowBackup=false` e divieti espliciti in entrambi i formati di regole: legacy per API 24–30 e cloud/device-transfer separati per API 31+. Tutti i domini di storage standard e device-protected sono esclusi. La sola flag non è sufficiente su ogni produttore per il trasferimento fra dispositivi ([documentazione Android](https://developer.android.com/identity/data/autobackup)); i test leggono flag e XML effettivamente impacchettati. Questo non implementa esportazione o ripristino manuale, che restano alla fase 6.

Application ID `it.dos.doubtini`, versione 1.0/codice 1 e configurazione debug restano invariati. Confrontato con `apksigner` il certificato pubblico dell'APK locale precedente con quello della fase 2: coincidente. Nessuna chiave generata, copiata nel repository o cambiata per questa fase. La chiave debug locale deve essere conservata fuori da Git per continuare gli aggiornamenti; un altro ambiente può avere una chiave diversa. Non è stato confrontato il certificato dell'installazione sul Galaxy A54, che non era collegato.

Aggiornare le Alpha con installazione sostitutiva compatibile (es. `adb install -r`), preservando ID, chiave e nome DB; non disinstallare né cancellare dati per risolvere un problema di migrazione. Future modifiche di schema richiederanno incremento versione, migrazione esplicita e test dei dati esistenti prima della pubblicazione. Backup automatici disabilitati e backup manuale non ancora implementato significano che disinstallazione, cancellazione dati o perdita del dispositivo non sono recuperabili tramite l'app.

Il Samsung Galaxy A54 è il riferimento principale per le prove manuali, come richiesto dal proprietario. I test strumentali con fixture devono restare sull'emulatore: il runner connected Gradle può rimuovere l'app e i suoi dati. Non eseguire questo flusso sul telefono che contiene dati reali.

## Registrazione e fotografie della fase 3 – 2026-12-08

La UI usa ora `DiaryViewModel`, `ExperienceEditorViewModel` e `ExperienceDetailViewModel`, StateFlow e `collectAsStateWithLifecycle`; dipendenze esplicite Lifecycle Compose/runtime/saved-state 2.9.4, già allineate al runtime risolto. Nessun framework DI: la singola istanza applicativa del repository/storage viene passata alle factory dei ViewModel; i test usano istanze isolate. Le schermate non leggono Room né file direttamente. La manutenzione degli orfani apre il DB in I/O all'avvio, superando la sola inizializzazione lazy della fase 2; un errore/versione sconosciuta conserva il file e viene esposto come errore di caricamento recuperabile.

Il modulo unico mantiene UUID stabili e campi in `SavedStateHandle` (Bundle di primitivi, senza immagini/URI di galleria). Questo copre ricreazione e ripristino dello stato da Android, non promette il recupero di una bozza dopo arresto forzato o rimozione volontaria dell'attività. Voto iniziale assente; categoria richiesta soltanto per nuova bevanda; dati identificativi esistenti riutilizzati. Autocompletamento locale parziale case-insensitive su nome/produttore e nome locale, massimo otto candidati visibili con invito ad affinare. Creazione esplicita, senza deduplicazione automatica. Prezzo convertito con BigDecimal in centesimi Long: virgola o punto, al massimo due decimali, nessun raggruppamento. Data/ora mostrate nel fuso dispositivo, selezione data Material 3 convertita dal giorno UTC al calendario locale.

Un gate immediato e il pulsante disabilitato durante il salvataggio impediscono invii ripetuti; UUID del record e delle nuove anagrafiche restano stabili nei tentativi. Un inserimento già commesso viene riconosciuto al recupero della bozza. Gli aggiornamenti/cancellazioni confrontano la versione `updated_at` attesa; una modifica concorrente richiede di riaprire l'esperienza invece di sovrascriverla. `created_at` resta invariato; il nuovo `updated_at` cresce anche con orologio arretrato. Tutte le scritture correlate sono transazionali, senza REPLACE.

Foto: [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker) tramite `PickVisualMedia(ImageOnly)`, con fallback ACTION_OPEN_DOCUMENT del contratto AndroidX; nessun permesso generale media. [TakePicture](https://developer.android.com/reference/androidx/activity/result/contract/ActivityResultContracts.TakePicture) delega alla fotocamera e usa FileProvider non esportato, limitato a `cache/photo_capture/`, con grant temporaneo del solo URI di destinazione. Nessun permesso CAMERA richiesto; hardware facoltativo. Annullamenti lasciano foto e campi precedenti; file di cattura eliminato e grant revocato al risultato. Dopo ripristino di un risultato esterno mancante è disponibile «Annulla acquisizione» per sbloccare il modulo.

Unica nuova libreria di immagini: [ExifInterface 1.4.2](https://developer.android.com/jetpack/androidx/releases/exifinterface). `PrivatePhotoStorage` legge il contenuto esterno una volta, senza modificarlo o cancellarlo. Limiti iniziali reversibili: sorgente 32 MiB/120 milioni di pixel, decodifica campionata entro circa 12 milioni di pixel, tutte le otto trasformazioni EXIF, lato massimo salvato 3200 px e JPEG qualità 92; trasparenza su bianco, nessun ingrandimento. La ricodifica dei soli pixel non copia EXIF/GPS, data, fotocamera o miniature dell'originale. Le anteprime sono campionate entro 1280 px. La risoluzione privilegia le etichette; leggibilità su bottiglie reali e rapporto qualità/spazio vanno ancora verificati sul Galaxy A54.

File persistenti in `files/experience_photos/saved/`, bozze in `files/experience_photos/drafts/<owner UUID>/`; `photo_path` contiene soltanto un nome UUID minuscolo `.jpg`. Import, conversione, anteprima e pulizia avvengono in Dispatchers.IO. Protocollo: preparare una bozza, copiarla in un nuovo file finale privato con flush/sync e rename, commettere la transazione Room, poi rimuovere bozza e copie non referenziate. La vecchia foto non viene rimossa prima del commit. Mutex del repository coordina scritture e pulizia; il protocollo iniziato termina in NonCancellable anche se viene cancellata la coroutine UI. Non è una transazione unica filesystem/SQLite.

In caso di errore DB si rileggono i riferimenti prima della raccolta: se la lettura fallisce, si conserva il file. Se il commit riesce ma la pulizia fallisce, la UI comunica l'operazione completata e la pulizia da ritentare automaticamente, senza falso errore di salvataggio. La manutenzione dopo scrittura e all'avvio elimina solo file finali gestiti non referenziati e temporanei noti; rispetta anche riferimenti condivisi inattesi. Bozze esplicitamente scartate si puliscono subito; in caso di errore il processo corrente le ritenta alla manutenzione successiva. Dopo terminazione del processo, bozze/catture abbandonate e senza lease attiva si raccolgono dopo sette giorni, per proteggere il ripristino Android di una compilazione ancora valida. Nessuna cancellazione ricorsiva di percorsi esterni. Crash nel passaggio tra file e DB possono lasciare un orfano recuperabile, mai giustificare la cancellazione del database. Limiti e verifiche effettive nel README.

## Consultazione della fase 4 – 2026-12-09

Nessuna nuova dipendenza o modifica a SDK/toolchain, firma, application ID, nome DB, schema 1 o regole backup. `BrowseViewModel` sostituisce il ViewModel del Diario minimo e condivide uno stato di catalogo nell'Activity. Filtri e risultati derivati sono calcolati in Dispatchers.Default; input testuali aggiornati subito, calcoli superati scartati. `HistoryViewModel` applica ulteriori filtri entro uno scope di prodotto/locale immutabile, con «Senza locale» esplicito. Lo stato di consultazione è di sessione: mantenuto nei ViewModel durante tab/ricreazione, non promesso dopo morte del processo; nessun DataStore anticipato.

`DiaryRepository.observeCatalog()` osserva invalidazioni delle tre tabelle tramite una query leggera di conteggi, **senza distinctUntilChanged**: rinomina e modifica voto devono notificare anche se i conteggi sono uguali. Per ogni notifica legge prodotti, locali, esperienze e tre proiezioni aggregate in un'unica transazione Room. Sei letture a numero fisso, condivise dalle schermate, senza una query/Flow per ogni riga. `StatisticsSql` contiene formule comuni per query singole e bulk: non esiste una seconda implementazione di media/ultimo voto nell'interfaccia. Snapshot/trigger Room invariati. Test specifici verificano anche invalidazione con conteggi immutati e coerenza con le query precedenti.

Ricerca locale parziale case-insensitive, senza fuzzy matching o servizi esterni. Bevande: nome/produttore, categoria e ordinamento nome crescente, media reale decrescente o conteggio decrescente. Parità risolta con nome normalizzato e UUID; prodotti senza esperienze conservati, medie/voti assenti e dopo quelli valutati nell'ordine per media. Confronti per contesto ordinati per media non arrotondata, poi nome/ID; presentazione con un decimale. Locali senza voto globale. Home: ricerca con risultati separati per tipo e ultime cinque esperienze in ordine di consumo, nessuna previsione o rilevazione di posizione.

Diario/storici: ricerca su nome bevanda, produttore, nome locale e note personali; categoria, tutti i contesti/senza locale/UUID specifico, periodo e range voto inclusivo (mezzi punti). Tutti i filtri si combinano con AND. Inizio/fine periodo sono giorni locali inclusivi: inizio a mezzanotte, termine esclusivo all'inizio del giorno seguente calcolato con Calendar, non aggiungendo 24 ore; test dei giorni di 23/25 ore. Intervalli invertiti producono errore e nessun risultato, senza scambiare silenziosamente gli estremi. Raggruppamento mensile italiano e ordinamento consumo/creazione/UUID decrescenti, indipendente dalla modifica. La UI distingue archivio vuoto, contesto senza esperienze e ricerca senza risultati.

Rinomina: query limitate a `name`/`updated_at`, con UUID, creazione, dati identificativi e coordinate intatti. Nome non vuoto e timestamp crescente anche con orologio arretrato; confronto della versione attesa in transazione. Cancellazione locale da UI passa versione e numero mostrato nella conferma: se cambiati, richiede controllo e nuova conferma. Cascade e pulizia fotografica riutilizzano il protocollo di fase 3; `WriteOutcome` distingue commit riuscito con pulizia pendente. Nessuna API di cancellazione/accorpamento prodotto. Modulo e dettaglio esperienza osservano anche i nomi delle anagrafiche, evitando etichette obsolete dopo una rinomina.

Le anteprime dei record sono decodificate in I/O entro 320 px, con cache LRU di 8 MiB nel ViewModel condiviso (oltre alle immagini attualmente visualizzate). Nessuna nuova lettura della galleria o dell'originale: solo la copia privata gestita. File assenti/errori mostrano un'icona e messaggio accessibile, senza impedire l'apertura del record. Mancando la foto si usa l'icona di categoria; nuovi vettori funzionali disegnati nel progetto, icona launcher invariata. I messaggi di esito occupano spazio misurato sotto la barra superiore, così non coprono schede o azioni durante passaggi rapidi.

Per review locale, i test di catalogo possono ricevere `-Pandroid.testInstrumentationRunnerArguments.phase4Capture=true`: acquisiscono solo le proprie fixture sintetiche in `/data/local/tmp/doubtini-phase4-*.png` sull'emulatore. Gli output non entrano in Git e vanno rimossi dopo l'ispezione. Non usare il runner sul telefono principale. Risultati effettivi e limiti nel README.

## Localizzazione – requisiti di riferimento

Usare i servizi di posizione Android disponibili; scegliere l'implementazione dopo verifica del target e delle dipendenze. Non usare Google Maps/Places o geocoding remoto per identificare locali. Un provider di posizione del dispositivo non equivale a un catalogo di attività commerciali.

- Permesso di posizione solo in primo piano e solo quando utile. Gestire la scelta di posizione approssimativa, permesso negato/revocato e servizi disattivati.
- Con riconoscimento attivo, richiesta limitata nel tempo all'apertura/ritorno in primo piano; non raccogliere posizioni continue o in background. Annullare la richiesta quando l'app lascia il primo piano. Nessun permesso background, servizio di tracking o geofence.
- Durante creazione di un locale, acquisire la posizione corrente se autorizzata/disponibile; non bloccare il salvataggio del nome. Non registrare la posizione corrente come cronologia. Non aggiornare le coordinate già salvate solo perché si apre l'app.
- Confrontare coordinate WGS84 dei locali registrati mediante distanza geografica (es. Haversine). Tenere conto dell'accuratezza stimata della posizione e della sua freschezza. Scartare fix obsoleti o troppo imprecisi; evitare riconoscimento certo se vi sono più candidati.
- Se un candidato è plausibile, evidenziarlo come locale conosciuto nelle vicinanze; se ambiguo, mostrare candidati e consentire scelta; altrimenti ricerca manuale. Un suggerimento non sostituisce una selezione esplicita nella schermata esperienza.
- Soglie di distanza, timeout, accuratezza e freschezza da definire con test su dispositivo (DECISIONS.md). Non fissare una distanza arbitraria come requisito di prodotto. Parametri concentrati e testabili, non sparsi nel codice.

Il matching è locale e non richiede Internet; la disponibilità e precisione della posizione dipendono da dispositivo e ambiente. Non richiedere la posizione per accedere alle altre funzionalità.

### Implementazione della fase 5 – 2026-12-09

`AndroidLocationGateway` usa LocationManager del dispositivo e la variante compatibile di `LocationManagerCompat.getCurrentLocation` già disponibile in Core KTX. Nessun SDK Google Play Services, rete applicativa, geocoder, mappa o catalogo remoto. Una richiesta singola per provider disponibile (GPS/network), cancellabile con CancellationSignal; si accetta il primo fix utilizzabile, altrimenti il migliore disponibile entro il limite. Nessuna registrazione permanente di listener, servizio, geofence o permesso background. Il contratto AndroidX può usare internamente un listener sui vecchi Android, rimosso al risultato/annullamento ([API AndroidX](https://developer.android.com/reference/androidx/core/location/LocationManagerCompat)).

`BindForegroundLocation` segue ON_START/ON_STOP dell'Activity: una richiesta all'ingresso/ritorno visibile, solo con preferenza attiva e permesso preciso già concesso; annullamento e rimozione dei suggerimenti in ON_STOP o allo smontaggio della composizione. La ricreazione può avviare un nuovo ciclo visibile. Nessun polling o refresh su timer: alla scadenza si invalida il risultato senza acquisire un'altra posizione. «Aggiorna posizione» è un'azione esplicita. Generazione della richiesta e controllo del primo piano impediscono che un callback tardivo ripristini risultati annullati. Lettura delle anagrafiche dal catalogo condiviso, senza una query per candidato.

Permessi FINE e COARSE richiesti insieme tramite RequestMultiplePermissions **solo premendo un'azione spiegata** in Home/Impostazioni o nel nuovo locale. Mai dialoghi automatici all'apertura, dopo rifiuto o a ogni visita. La posizione approssimativa resta ammessa da Android ma non produce riconoscimenti né coordinate salvabili: UI esplicita e gestione manuale sempre disponibile; collegamento alle impostazioni Android per permessi revocati/bloccati o scelta della precisione. Revoca verificata prima e dopo l'acquisizione, SecurityException gestita senza dati nei log ([linee guida Android](https://developer.android.com/develop/sensors-and-location/location/permissions/runtime)).

`LocationPolicy` concentra parametri Alpha reversibili: raggio base 40 m, accuratezza orizzontale massima 50 m, età massima 120 s, raccolta dai provider entro 10 s e richiesta complessiva entro 12 s. Il margine permette di riportare un fix impreciso disponibile anziché perderlo per scadenze coincidenti. Distanza Haversine WGS84 con raggio terrestre medio 6.371.000 m; candidato se distanza ≤ 40 m + accuratezza del fix, quindi al massimo 90 m per un fix utilizzabile. Non è una prova di presenza. Ogni candidato compatibile resta distinto per UUID; con più candidati nessuna scelta automatica del più vicino. Età calcolata con elapsedRealtimeNanos, indipendente dall'orologio civile; fix futuri, invalidi, obsoleti o troppo imprecisi sono rifiutati. Coordinate prive di metadati di accuratezza nel modello Venue esistente: nessuna nuova precisione storica inventata. Queste soglie vanno tarate sul Galaxy e non costituiscono requisiti di prodotto immutabili.

Solo una posizione corrente volatile, mai cronologia o posizione in Room. «Associa posizione attuale» durante creazione esplicita del locale è un consenso facoltativo distinto dall'interruttore di riconoscimento automatico. Il fix deve essere utilizzabile al momento della scelta; le coordinate accettate entrano nella bozza salvabile Android e vengono scritte soltanto insieme al nuovo locale/esperienza in transazione. L'attesa non blocca il salvataggio senza coordinate. Rimozione, cambio locale e annullamento non modificano anagrafiche esistenti. Dopo aver accettato la posizione, la bozza la conserva come scelta dell'utente, anche se la compilazione dura più del limite di freschezza; non acquisisce altre posizioni. Nessuna azione di aggiunta/correzione coordinate a locali già esistenti (O-003), neppure se attualmente null.

Home riusa ExperienceCard, RatingSummary, cache foto e proiezioni SQL della fase 4: ultima esperienza per consumo, foto/nota e prodotti ordinati per media nel locale. Più candidati richiedono selezione manuale, senza persistere tale scelta tra visite. Locale suggerito controllato di nuovo per freschezza prima di aprire il modulo, applicato solo all'inizializzazione della nuova bozza e sempre cambiabile/rimuovibile; nessuna osservazione geografica riscrive il modulo aperto. I locali compatibili sono segnalati anche nell'elenco Locali, senza duplicare le anagrafiche. Ricerca e percorsi manuali restano indipendenti.

Nuova dipendenza limitata a **DataStore Preferences 1.1.7**, versione stabile compatibile con lo stack esistente e con correzioni delle regole R8 ([note ufficiali](https://developer.android.com/jetpack/androidx/releases/datastore#1.1.7)); nessun aggiornamento generale della toolchain. Singola istanza applicativa in `files/datastore/recognition.preferences_pb`, sola chiave booleana `geographic_recognition_enabled`, default false (abilitazione esplicita). Lettura/scrittura asincrone dietro RecognitionPreferences; nessuna persistenza anticipata di tema o altre opzioni di fase 6. Errori di lettura/scrittura sospendono il riconoscimento e sono visibili, senza cancellare o ricreare il file. Disattivazione immediata nella sessione anche se il salvataggio fallisce: il vecchio valore su disco può rimanere attivo per il prossimo avvio, perciò l'errore non viene dichiarato un salvataggio riuscito. Backup automatico resta disabilitato anche per questo file.

Test solo sintetici, con gateway/preferenze iniettati e provider Android di prova isolato; nessun test connected sul Galaxy. Comandi, risultati effettivi e limiti nel README; checklist fisica separata in [PHASE5-GALAXY-CHECKLIST.md](PHASE5-GALAXY-CHECKLIST.md).

## Fotografie

Utilizzare selettore foto di sistema (Photo Picker, con fallback compatibile se necessario) e acquisizione tramite fotocamera del dispositivo con URI di destinazione controllato (es. FileProvider). Evitare permessi generali su archivio/media e fotocamera quando non necessari al meccanismo adottato. Verificare comportamento per SDK supportati.

Copiare l'immagine in storage privato persistente, non cache; assegnare un nome univoco. Normalizzare orientamento, ridurre dimensione/qualità in modo da mantenere leggibili etichette e drink; parametri di compressione da verificare. Preferire rimozione metadati EXIF non necessari, inclusa posizione. Nessun upload. Non conservare l'URI esterno come unica fonte. Non cancellare l'originale.

Durante inserimento/modifica usare staging: annullamento o errore non devono perdere foto già salvate. Rendere persistente la nuova foto prima di riferirla dal DB; rimuovere la precedente dopo commit riuscito. In cancellazione di esperienza/locale raccogliere i riferimenti foto, eseguire la transazione DB, poi eliminare le copie non più referenziate. Gestire errori I/O e pulizia dei file orfani in modo idempotente, senza cancellare foto ancora in uso. Nessuna falsa promessa di atomicità tra filesystem e SQLite.

## Backup e ripristino

Formato di riferimento: archivio ZIP con estensione `.doubtini`, scelto dall'utente tramite Storage Access Framework (creazione documento e apertura documento). Esportazione manuale; non sovrascrivere un backup esistente senza conferma del selettore/utente.

```text
backup_doubtini_YYYY-MM-DD.doubtini
  manifest.json
  data.json
  photos/
    <identificativo-foto>.jpg
```

Contratto di riferimento da formalizzare prima dell'implementazione: manifest con identificatore formato Doubtini, versione formato (inizialmente 1), data di esportazione e versione schema/app utile alla compatibilità; data JSON con collezioni `products`, `venues`, `experiences` e tutti i rispettivi campi, con UUID e riferimenti foto relativi. Versionare il formato indipendentemente dallo schema Room. Non esportare il file SQLite in alternativa silenziosa al contratto JSON. Eventuali checksum, limiti dimensione e regole esatte di compatibilità sono scelte tecniche da documentare.

Esportare snapshot coerente di dati e foto, evitando modifiche concorrenti durante acquisizione. Segnalare successo soltanto a scrittura completata; aggiornare data ultimo backup solo in caso di successo. File non cifrato nella proposta iniziale: avvertire della presenza di dati personali e non inviare file a servizi esterni automaticamente.

Ripristino sostitutivo, non merge:

1. Leggere in area temporanea con limiti di dimensione/numero file; proteggere da ZIP path traversal, duplicati di entry e decompressione eccessiva. Non fidarsi dei nomi/path del contenuto importato.
2. Verificare manifest e compatibilità, JSON, UUID, campi, categorie, coordinate, voti, prezzi, relazioni, presenza e validità delle foto. Rifiutare riferimenti inconsistenti. Nessuna alterazione ai dati correnti in questa fase.
3. Mostrare riepilogo e conferma esplicita della sostituzione. Annullamento lascia tutto invariato.
4. Predisporre le nuove copie private con nomi non confliggenti e mantenere le vecchie fino al commit. Sostituire in transazione dati nell'ordine compatibile con le FK. In caso di errore prima del commit, mantenere vecchi dati/foto e pulire lo staging. Gestire interruzioni/crash e recupero; testare consistenza anche in caso di errore I/O.
5. Dopo successo rimuovere vecchie copie non referenziate e aggiornare UI/aggregazioni. Non cancellare originali esterni. Le preferenze di dispositivo non fanno parte del backup obbligatorio (scelta di consolidamento); i dati personali sì.

## Privacy e sicurezza

Nessun account, token, endpoint, analytics o tracking remoto richiesti. Conservare DB/foto in spazio privato. Verificare la configurazione di backup automatico Android e le regole data extraction: la strategia di riferimento è backup manuale, non affidare la conservazione a backup cloud impliciti. Non registrare nei log note, coordinate o path contenenti informazioni personali. Non richiedere permessi non pertinenti. Mostrare errori senza dati personali superflui.

## Estensioni future

UUID, timestamp, repository, versionamento Room/backup e separazione foto agevolano future API e migrazione verso account. Laravel/MariaDB/Sanctum/API REST HTTPS/storage remoto sono ipotesi, non vincoli né implementazione richiesta. In futuro occorrerà progettare autenticazione sicura, proprietà/accesso ai dati, conflitti, eliminazioni, sincronizzazione offline, migrazione e protezione foto. Non creare oggi strutture o dipendenze per queste funzionalità.

## Verifiche tecniche

Test unitari per aggregazioni, validazione, ricerca e matching posizione; test Room per relazioni/cascade/transazioni/migrazioni; test round-trip backup e import invalido; test UI per stati e navigazione, prove manuali su dispositivo per permessi, fotocamera/galleria, localizzazione reale e entrambi i temi. Non dichiarare effettuate verifiche non eseguite. Vedere ROADMAP.md.

### Chiusura della fase 0 e problema ambientale HTTPS

Fase 0 completata: il proprietario ha comunicato `BUILD SUCCESSFUL` per `.\gradlew.bat --no-configuration-cache connectedDebugAndroidTest` e il corretto avvio manuale dell'app sull'emulatore tramite Android Studio. La scansione HTTPS di Avast Antivirus presentava un certificato non accettato dalla JVM Gradle, bloccando inizialmente il download del runner UTP; la disattivazione temporanea di questa scansione ha consentito la verifica. L'intervento è rimasto locale: nessuna configurazione SSL/TLS, certificato o truststore è stato aggiunto o modificato nel repository, e la configuration cache non è stata disabilitata nei file del progetto. Dettagli, risultati iniziali e attribuzione delle verifiche sono nel [README](../README.md). La successiva fase 1 è descritta nella sezione dedicata sopra; verifiche aggiornate nel README.

## Fase 5.1 – Sistema visivo nativo

Nessuna nuova dipendenza Gradle o modifica a Room/schema 1, DAO, repository dati, storage foto, application ID, nome DB, firma, permessi o regole backup. `ui/theme/` definisce palette completa, tre temi, Shapes e Typography; `ui/components/DesignSystem.kt` centralizza pulsanti, ricerca, spazi, logo, stelle e sezioni. TTF statici locali e VectorDrawable: nessun rendering web, immagine del mockup o caricamento remoto. Provenienza/licenze/hash in ASSET-NOTICES.

BrowseViewModel ricava in un solo passaggio sul catalogo già ordinato, fuori dal main thread, una mappa prodotto → foto dell'ultima esperienza con foto. Nessuna query per riga né modifica delle aggregazioni: cache thumbnail LRU 8 MiB e I/O esistenti riusati. Se la copia non è leggibile si mostra l'icona con descrizione accessibile. La fotografia completa dell'esperienza continua a usare Fit; le anteprime delle liste usano Crop.

RatingStars disegna cinque tracciati e riempie la frazione del valore reale, comprese mezze stelle e medie frazionarie. Non arrotonda, calcola o modifica le aggregazioni; il valore numerico italiano resta accessibile e distinto fra media/ultimo voto/conteggio. Il selettore conserva i nove valori interi raddoppiati, senza valutazione iniziale. Nuova esperienza viene collocata nel bottomBar misurato sopra i quattro tab, senza FAB sovrapposto. Navigazione e stato non cambiano.

Icone: vettore legacy da API 24, adaptive da 26, monochrome da 33, simbolo nel cerchio sicuro centrale. Logo orizzontale/completo nei due temi; nessuna libreria SVG a runtime. Nessun cambiamento alle soglie di riconoscimento, al suo opt-in o alla persistenza del tema rinviata alla fase 6.
