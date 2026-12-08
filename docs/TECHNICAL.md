# Doubtini – Architettura tecnica

Revisione 1.1 – 2026-12-04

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

## Localizzazione

Usare i servizi di posizione Android disponibili; scegliere l'implementazione dopo verifica del target e delle dipendenze. Non usare Google Maps/Places o geocoding remoto per identificare locali. Un provider di posizione del dispositivo non equivale a un catalogo di attività commerciali.

- Permesso di posizione solo in primo piano e solo quando utile. Gestire la scelta di posizione approssimativa, permesso negato/revocato e servizi disattivati.
- Con riconoscimento attivo, richiesta limitata nel tempo all'apertura/ritorno in primo piano; non raccogliere posizioni continue o in background. Annullare la richiesta quando l'app lascia il primo piano. Nessun permesso background, servizio di tracking o geofence.
- Durante creazione di un locale, acquisire la posizione corrente se autorizzata/disponibile; non bloccare il salvataggio del nome. Non registrare la posizione corrente come cronologia. Non aggiornare le coordinate già salvate solo perché si apre l'app.
- Confrontare coordinate WGS84 dei locali registrati mediante distanza geografica (es. Haversine). Tenere conto dell'accuratezza stimata della posizione e della sua freschezza. Scartare fix obsoleti o troppo imprecisi; evitare riconoscimento certo se vi sono più candidati.
- Se un candidato è plausibile, evidenziarlo come locale conosciuto nelle vicinanze; se ambiguo, mostrare candidati e consentire scelta; altrimenti ricerca manuale. Un suggerimento non sostituisce una selezione esplicita nella schermata esperienza.
- Soglie di distanza, timeout, accuratezza e freschezza da definire con test su dispositivo (DECISIONS.md). Non fissare una distanza arbitraria come requisito di prodotto. Parametri concentrati e testabili, non sparsi nel codice.

Il matching è locale e non richiede Internet; la disponibilità e precisione della posizione dipendono da dispositivo e ambiente. Non richiedere la posizione per accedere alle altre funzionalità.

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
