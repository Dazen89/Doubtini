# Doubtini – Roadmap di implementazione

Revisione 1.1 – 2026-12-04

**Fasi 0 e 1 completate.** La fase 0 è stata verificata il 2026-12-04 con le integrazioni comunicate dal proprietario; la fase 1 è stata implementata e verificata dall'agente il 2026-12-07 su richiesta esplicita. Inventario, comandi, esiti e limiti sono nel [README](../README.md). Le fasi 2–7 non sono state avviate. Ogni fase termina con verifiche, riepilogo e aggiornamento della documentazione; non avviare automaticamente la successiva se non richiesta.

| Fase | Obiettivo | Requisiti principali |
|---|---|---|
| 0 – Completata | Verifica progetto, Gradle, Git, SDK, baseline build | AGENTS, TECHNICAL |
| 1 – Completata | Struttura Compose, tema Wine & Gold, navigazione e stati iniziali | UX-001/002/006, BRAND |
| 2 | Room, modelli Product/Venue/Experience, DAO, repository, validazione e aggregazioni | FUN-005/006/011/013, DATABASE |
| 3 | Registrazione, autocompletamento, modifica esperienza e foto | FUN-001/007/010/012/014/020, UX-012/013 |
| 4 | Consultazione Bevande, Locali, Diario, ricerca e azioni di gestione | FUN-002/003/004/016/017/021, UX-004/007–012 |
| 5 | Localizzazione in primo piano, Home contestuale e interruttore | FUN-008/009/022, UX-003/005 |
| 6 | Backup, ripristino sostitutivo e impostazioni | FUN-018/019/022, UX-014 |
| 7 | Collaudo integrato, rifiniture e APK | Tutti |

## Criteri di completamento per fase

### 0 – Baseline (completata)

Verificare package, build scripts, versioni, stato Git, target/min SDK e configurazione emulator/dispositivo. Eseguire build/test disponibili e riportare comandi reali. Non sostituire il progetto generato. Aggiungere istruzioni riproducibili al README. Verificare la visibilità pubblica richiesta, il `.gitignore`, i file tracciati, la cronologia e l’assenza di segreti o dati personali prima del primo push pubblico; segnalare eventuali problemi e non pubblicare finché non risolti. La licenza rimane una decisione del proprietario. Non creare o modificare il repository remoto senza autorizzazione operativa.

Stato di chiusura: build debug e release, test unitario, lint e compilazione test Android riusciti; package/SDK, Git, visibilità pubblica e controlli locali di sicurezza verificati, con integrazioni mirate al `.gitignore`. Il proprietario ha identificato nella scansione HTTPS di Avast la causa del certificato non accettato dalla JVM Gradle e, disabilitandola temporaneamente, ha eseguito `.\gradlew.bat --no-configuration-cache connectedDebugAndroidTest` con esito `BUILD SUCCESSFUL`. Ha inoltre verificato manualmente il corretto avvio dell'app sull'emulatore tramite Android Studio. Questi ultimi due esiti sono comunicati dal proprietario e non rieseguiti dall'agente nell'aggiornamento documentale. I precedenti errori ADB/ANR restano nello storico del README. Nessuna modifica SSL nel repository, funzionalità applicativa o decisione approvata è stata introdotta. Lo stato sopra documenta la chiusura della fase 0; la successiva fase 1 è rendicontata nella sezione seguente.

### 1 – UI shell (completata)

Quattro destinazioni principali, impostazioni separata, nuova esperienza accessibile dalle quattro sezioni. Tema chiaro/scuro/sistema, palette approvata. Navigazione avanti/indietro coerente; gli stub non sono funzionalità finite. Icona provvisoria se manca quella finale.

Stato di chiusura (2026-12-07): shell Compose/Material 3 con Navigation Compose, Home/Bevande/Locali/Diario, Impostazioni dalla Home e Nuova esperienza dalle quattro sezioni; stati vuoti italiani senza dati dimostrativi permanenti. Palette Wine & Gold esplicita, tre temi e descrizione accessibile del pulsante principale. Icona Android esistente invariata. Nuova esperienza è solo una schermata iniziale che dichiara l'indisponibilità della registrazione.

Build debug e compilazione test Android riuscite; quattro test unitari e dieci test UI su API 37 superati senza saltati; lint finale offline con zero errori e sei avvisi; ispezione visiva di Home chiara/scura e Impostazioni scure eseguita dall'agente. Verificati ritorno alla sezione d'origine con barra superiore/Indietro/pulsante, selezioni ripetute, ricreazione, temi e Impostazioni compatte con font al 200%. Dopo incompatibilità effettiva con API 37, aggiornate soltanto le dipendenze di test a Espresso 3.7.0 e AndroidX JUnit 1.3.0. Incidenti ambientali, comandi ed esiti intermedi nel README.

Limiti: nessuna prova su dispositivo fisico, API 24 o TalkBack reale; preferenza tema salvabile nello stato UI, con persistenza DataStore rinviata alla fase 6. Nessun Room, dato personale, geolocalizzazione, fotografia, gestione esperienze o backup. La fase 2 resta non avviata e richiede una nuova istruzione del proprietario. Nessun commit o push.

### 2 – Persistenza

Tre entità con UUID e relazioni. Persistenza dopo riavvio; categorie e voto validati; locale facoltativo; aggregazioni testate per prodotto, coppia prodotto-locale e senza locale. Nessuna cancellazione prodotto ordinaria, cascade locale corretto. Nessuna perdita dati su migrazioni.

### 3 – Registrazione

Creare esperienza con prodotto nuovo/esistente e locale nuovo/esistente/assente. Riutilizzare anagrafiche con autocompletamento parziale case-insensitive. Data/ora modificabili, voto obbligatorio con mezze stelle, prezzo e note facoltativi. Una sola foto da camera/galleria, conservata dopo riavvio o cancellazione originale; annullamento selezione e sostituzione sicuri. Edit e delete esperienza rispettano lo storico e le altre anagrafiche.

### 4 – Consultazione

Ricerca e filtri reali, conteggi, media e ultimo voto corretti nei diversi contesti, accesso storico filtrato. Diario cronologico con raggruppamento mensile. Rinomina prodotto/locale senza modificare ID. Cancellazione locale previa conferma con conteggio e rimozione delle sole esperienze e copie foto collegate. Prodotti senza esperienze conservati e senza rating fittizio. Nessun merge o delete prodotto.

### 5 – Contesto geografico

Salvare coordinate facoltative dei locali, confrontare con posizione corrente solo in primo piano. Verificare casi: un candidato, più candidati, nessuno, permesso negato, posizione imprecisa/indisponibile, riconoscimento disabilitato. Home mostra ultimo consumo e riepilogo quando pertinente. Nessuna richiesta background, nessun catalogo esterno, selezione locale manuale sempre possibile. Provare locali ravvicinati e interni su dispositivo.

### 6 – Backup

Esportazione coerente con foto e anagrafiche anche vuote; import su installazione vuota e non vuota. Conferma sostituzione, nessuna fusione; file invalido o operazione fallita preserva dati precedenti. Test relazioni/UUID, file mancanti, versione incompatibile, path traversal, errori I/O e annullamento. Data ultimo export riuscito e gestione tema/riconoscimento persistenti.

### 7 – Accettazione v1.0

Test integrato offline: registrare vino a casa e più esperienze di un cocktail in due locali; ritrovare entrambe le consultazioni, verificare ultimo voto e media; cancellare una singola esperienza e poi un locale; esportare/ripristinare su altro ambiente preservando dati e foto. Verificare tutti gli stati vuoti/errore, permessi, configurazione dei temi, dimensioni testo, riavvio e rotazione secondo supporto. Testare su dispositivo fisico; produrre APK installabile con configurazione di firma appropriata alla distribuzione privata (non archiviare credenziali/keystore nel repo). Documentare installazione e limiti. Nessun requisito di pubblicazione Play Store nella v1.0.

## Backlog futuro (non implementare ora)

- Account personali e autenticazione.
- Backend centralizzato, migrazione dei dati locali verso account, sincronizzazione e backup automatici.
- Estensione a prodotti alimentari.
- Accorpamento delle anagrafiche e eventuale gestione avanzata dei duplicati.
- Eventuali ulteriori campi o modifiche delle anagrafiche in base all'uso reale.

Non sono richiesti suggerimenti predittivi o localizzazione in background; non inserirli automaticamente nel backlog operativo.
