# Doubtini – Roadmap di implementazione

Revisione 1.1 – 2026-12-04

**Fase 0 completata.** La verifica è stata eseguita sul repository il 2026-12-04 e integrata con il test strumentale Gradle riuscito e la verifica manuale di avvio comunicati dal proprietario; inventario, comandi, esiti e limiti sono nel [README](../README.md). Le fasi 1–7 non sono state avviate. Sequenza proposta per Codex, modificabile su richiesta. Ogni fase termina con verifiche, riepilogo e aggiornamento della documentazione; non avviare automaticamente la successiva se non richiesta.

| Fase | Obiettivo | Requisiti principali |
|---|---|---|
| 0 – Completata | Verifica progetto, Gradle, Git, SDK, baseline build | AGENTS, TECHNICAL |
| 1 | Struttura Compose, tema Wine & Gold, navigazione e stati iniziali | UX-001/002/006, BRAND |
| 2 | Room, modelli Product/Venue/Experience, DAO, repository, validazione e aggregazioni | FUN-005/006/011/013, DATABASE |
| 3 | Registrazione, autocompletamento, modifica esperienza e foto | FUN-001/007/010/012/014/020, UX-012/013 |
| 4 | Consultazione Bevande, Locali, Diario, ricerca e azioni di gestione | FUN-002/003/004/016/017/021, UX-004/007–012 |
| 5 | Localizzazione in primo piano, Home contestuale e interruttore | FUN-008/009/022, UX-003/005 |
| 6 | Backup, ripristino sostitutivo e impostazioni | FUN-018/019/022, UX-014 |
| 7 | Collaudo integrato, rifiniture e APK | Tutti |

## Criteri di completamento per fase

### 0 – Baseline (completata)

Verificare package, build scripts, versioni, stato Git, target/min SDK e configurazione emulator/dispositivo. Eseguire build/test disponibili e riportare comandi reali. Non sostituire il progetto generato. Aggiungere istruzioni riproducibili al README. Verificare la visibilità pubblica richiesta, il `.gitignore`, i file tracciati, la cronologia e l’assenza di segreti o dati personali prima del primo push pubblico; segnalare eventuali problemi e non pubblicare finché non risolti. La licenza rimane una decisione del proprietario. Non creare o modificare il repository remoto senza autorizzazione operativa.

Stato di chiusura: build debug e release, test unitario, lint e compilazione test Android riusciti; package/SDK, Git, visibilità pubblica e controlli locali di sicurezza verificati, con integrazioni mirate al `.gitignore`. Il proprietario ha identificato nella scansione HTTPS di Avast la causa del certificato non accettato dalla JVM Gradle e, disabilitandola temporaneamente, ha eseguito `.\gradlew.bat --no-configuration-cache connectedDebugAndroidTest` con esito `BUILD SUCCESSFUL`. Ha inoltre verificato manualmente il corretto avvio dell'app sull'emulatore tramite Android Studio. Questi ultimi due esiti sono comunicati dal proprietario e non rieseguiti dall'agente nell'aggiornamento documentale. I precedenti errori ADB/ANR restano nello storico del README. Nessuna modifica SSL nel repository, funzionalità applicativa o decisione approvata è stata introdotta. Il progetto è pronto per la fase 1, che resta non avviata fino a nuova istruzione del proprietario.

### 1 – UI shell

Quattro destinazioni principali, impostazioni separata, nuova esperienza accessibile dalle quattro sezioni. Tema chiaro/scuro/sistema, palette approvata. Navigazione avanti/indietro coerente; gli stub non sono funzionalità finite. Icona provvisoria se manca quella finale.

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
