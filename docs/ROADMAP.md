# Doubtini – Roadmap di implementazione

Revisione 1.2 – 2026-12-09 (fase 5.1)

**Fasi 0–5 e 5.1 implementate e verificate automaticamente.** Date, attribuzioni e limiti nel [README](../README.md). Per la fase 5 il proprietario comunica «checklist fatta» sul Galaxy A54, senza misure o risultati individuali aggiunti dall'agente. Midnight Amber/Speakeasy è la fase 5.1 autorizzata prima della fase 6; collaudo visivo sul Galaxy e approvazione della proposta chiara restano al proprietario, con checklist separata. Fasi 6–7 non avviate. Commit/push delle sole fasi completate e controllate autorizzati; non avviare automaticamente la successiva.

| Fase | Obiettivo | Requisiti principali |
|---|---|---|
| 0 – Completata | Verifica progetto, Gradle, Git, SDK, baseline build | AGENTS, TECHNICAL |
| 1 – Completata | Struttura Compose, tema Wine & Gold, navigazione e stati iniziali | UX-001/002/006, BRAND |
| 2 – Completata | Room, modelli Product/Venue/Experience, DAO, repository, validazione e aggregazioni | FUN-005/006/011/013, DATABASE |
| 3 – Completata | Registrazione, autocompletamento, modifica esperienza e foto | FUN-001/007/010/012/014/020, UX-012/013 |
| 4 – Completata | Consultazione Bevande, Locali, Diario, ricerca e azioni di gestione | FUN-002/003/004/016/017/021, UX-004/007–012 |
| 5 – Implementata e verificata automaticamente | Localizzazione in primo piano, Home contestuale e interruttore; checklist fisica predisposta | FUN-008/009/022, UX-003/005 |
| 5.1 – Implementata e verificata automaticamente | Identità Midnight Amber, restyling Compose Speakeasy e logo approvati | BRAND, UI-UX; collaudo visivo Galaxy e proposta chiara da confermare |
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

Alla chiusura dell'incarico iniziale non erano state eseguite prove dell'agente su dispositivo fisico, API 24 o TalkBack reale, né commit/push. Il proprietario ha successivamente confermato installazione/avvio della fase 1 su emulatore e Galaxy A54. Il commit `a75efba28d4a5d9adb8ba3b04d8f45b236771cff` è già pubblicato su main, verificato prima di iniziare la fase 2; nessun commit duplicato. Il tema resta nello stato salvabile UI, con DataStore rinviato alla fase 6.

### 2 – Persistenza (completata)

Tre entità con UUID e relazioni. Persistenza dopo riavvio; categorie e voto validati; locale facoltativo; aggregazioni testate per prodotto, coppia prodotto-locale e senza locale. Nessuna cancellazione prodotto ordinaria, cascade locale corretto. Nessuna perdita dati su migrazioni.

Stato di chiusura (2026-12-08): Room 2.8.5/KSP 2.3.15, dominio Product/Venue/Experience, DAO e repository osservabile. Schema 1 esportato senza record, nome privato stabile `doubtini.db`; UUID, timestamp, FK/indici, validazione e trigger supplementari, inserimenti ABORT e transazioni. Medie, ultime esperienze/voti e conteggi nei contesti approvati, incluso null; locali senza media globale. Cascade delle esperienze del locale, prodotti sempre conservati e protetti anche senza esperienze.

Backup automatico e trasferimento Android disattivati prima della persistenza; application ID e configurazione debug invariati, firma APK locale coincidente con la baseline. Nessun fallback distruttivo o migrazione da schemi precedenti inesistenti. Verificate riapertura del file con dati, snapshot 1 e rifiuto di una versione non supportata conservando i record; le future migrazioni reali dovranno avere test specifici.

Build debug/release, 19 test unitari, 34 test strumentali su API 37 (inclusi tutti i 10 della fase 1) riusciti senza saltati; lint zero errori e sei avvisi già presenti. Controllo diff/pubblicazione e dettagli riproducibili nel README. Incidenti della prima suite e relative correzioni documentati; nessuna asserzione rimossa.

Il Galaxy A54 non era collegato: non eseguite nuove prove della fase 2 sul telefono, API 24 o trasferimento Samsung. Alla chiusura della fase 2 la UI era ancora quella della fase 1; la successiva registrazione/fotografia è stata autorizzata esplicitamente ed è descritta sotto. Backup e geolocalizzazione operativi non sono stati anticipati.

### 3 – Registrazione (completata)

Creare esperienza con prodotto nuovo/esistente e locale nuovo/esistente/assente. Riutilizzare anagrafiche con autocompletamento parziale case-insensitive. Data/ora modificabili, voto obbligatorio con mezze stelle, prezzo e note facoltativi. Una sola foto da camera/galleria, conservata dopo riavvio o cancellazione originale; annullamento selezione e sostituzione sicuri. Edit e delete esperienza rispettano lo storico e le altre anagrafiche.

Stato di chiusura (2026-12-08), partendo da main pubblicato di fase 2 `0f38d94`: modulo effettivo con ViewModel/repository, selezione/creazione esplicita e autocompletamento, campi per categoria espandibili, voto senza preselezione, locale facoltativo, data/ora, prezzo e note. Dettaglio/edit/delete confermato e percorso minimo nel Diario autorizzato per provare il ciclo completo. Nessuna consultazione estesa della fase 4.

Foto singola tramite Photo Picker con fallback AndroidX e TakePicture/FileProvider ristretto, senza permessi generali; storage privato persistente, normalizzazione orientamento, ricodifica JPEG e rimozione dei metadati sorgente. Staging, protezione della vecchia copia fino al commit, errori/cancellazioni senza perdita dei dati salvati, pulizia dei riferimenti non più usati e recupero degli orfani. UUID stabili e gate contro invii ripetuti, confronto di versione per modifiche concorrenti. Schema/nome DB, firma debug locale e application ID invariati; nessuna migrazione distruttiva, backup automatico sempre disabilitato.

Build debug/release, 29 test unitari e **66 test strumentali finali su API 37 tutti riusciti**, nessun saltato; incluse regressioni precedenti. Lint zero errori e otto avvisi (sei preesistenti e due suggerimenti KTX Bitmap; due controlli custom Lifecycle non caricati). Test sintetici per transazioni/aggregazioni, edit/delete, foto/EXIF/orientamento/errori I/O/orfani, stato/duplicati/annullamenti, autocompletamento, data/ora e privacy. Esiti intermedi e comandi effettivi nel README.

Prova manuale dell'agente sull'emulatore: selettore foto reale con etichetta sintetica leggibile, annullamento camera conservando la foto precedente, acquisizione della scena virtuale, salvataggio e dettaglio, riavvio del processo con dati/foto nuovamente leggibili. Galaxy A54 non collegato: collaudo fisico Samsung e vere etichette da eseguire; non verificati API 24/fallback reale, TalkBack, power-loss e upgrade da dati reali. Questi limiti sono distinti dai test automatici riusciti. Nessuna foto/database/credenziale o APK pubblicati.

Alla chiusura della fase 3, la fase 4 non era avviata e richiedeva un nuovo incarico; è stata poi autorizzata il 2026-12-09 e descritta sotto.

Aggiornamento del proprietario comunicato il 2026-12-09: fase 3 installata e collaudata sul Galaxy A54. Superati registrazione di prodotto/locale nuovi ed esistenti, mezze stelle, esperienza senza locale, camera/galleria, persistenza di dati e foto alla riapertura, modifica voto e cancellazione singola. Verifiche manuali attribuite al proprietario; non ripetute dall'agente sul telefono. Il nuovo incarico autorizza ora esclusivamente la fase 4.

### 4 – Consultazione (completata)

Ricerca e filtri reali, conteggi, media e ultimo voto corretti nei diversi contesti, accesso storico filtrato. Diario cronologico con raggruppamento mensile. Rinomina prodotto/locale senza modificare ID. Cancellazione locale previa conferma con conteggio e rimozione delle sole esperienze e copie foto collegate. Prodotti senza esperienze conservati e senza rating fittizio. Nessun merge o delete prodotto.

Stato di chiusura (2026-12-09), partendo da main pubblicato di fase 3 `0104efc`: cataloghi Bevande/Locali, dettagli e confronto per locale/null, ricerca nome/produttore e ordinamenti nome/media/conteggio, statistiche globali/contestuali derivate con SQL condiviso. Diario mensile per data di consumo, ricerca e filtri combinati categoria/locale/null/periodo/voto, anteprime private, storico vincolato e riuso edit/delete. Home con ricerca generale distinta e cinque consumi recenti, registrazione precompilata dai dettagli. Rinomine limitate al nome; eliminazione locale con controllo di versione/conteggio confermati, cascade e pulizia foto sicura, prodotti sempre conservati.

Nessuna nuova dipendenza, migrazione o modifica a schema 1, ID app, nome DB, firma debug, backup disabilitato o icona launcher. Snapshot transazionale condiviso, filtri fuori dal thread principale e cache anteprime limitata; caricamenti/errori/vuoti distinti. Nomi e aggregazioni si aggiornano dopo scritture; errori di lettura consentono ritorno e nuovo tentativo.

Build debug/release, 40 test unitari e **85 test strumentali finali su API 37 tutti superati**, nessun errore/saltato; tutte le regressioni precedenti incluse. Lint zero errori e otto avvisi preesistenti, con due controlli custom Lifecycle non caricati. Certificato APK locale coincidente con la baseline; ispezionate sette schermate di test con soli dati sintetici. Incidenti intermedi, comandi effettivi, scelte I4 e controllo di pubblicazione nel README e nei documenti tecnici.

Nessuna prova fisica della fase 4: Galaxy A54 non collegato. Il collaudo fisico comunicato dal proprietario riguarda la fase 3. Non verificati API 24, TalkBack reale o prestazioni su grandi archivi; filtri di sessione non persistenti dopo morte del processo. Alpha pronta al collaudo della consultazione sul Galaxy. Fase 5 **non avviata**: nessuna acquisizione posizione o raccomandazione predittiva.

### 5 – Contesto geografico (implementato e verificato automaticamente)

L'incarico del 2026-12-09 conferma il collaudo fisico della fase 4 da parte del proprietario: tutti e nove i controlli su Galaxy A54 superati, per conservazione dati/foto, ricerca/consultazione/aggregazioni, precompilazione, filtri, rinomina ed eliminazione locali. Non sono prove fisiche dell'agente. Autorizzata ora esclusivamente la fase 5; nessuna fase 6 o revisione grafica generale.

Salvare coordinate facoltative dei locali, confrontare con posizione corrente solo in primo piano. Verificare casi: un candidato, più candidati, nessuno, permesso negato, posizione imprecisa/indisponibile, riconoscimento disabilitato. Home mostra ultimo consumo e riepilogo quando pertinente. Nessuna richiesta background, nessun catalogo esterno, selezione locale manuale sempre possibile. Provare locali ravvicinati e interni su dispositivo.

Stato del 2026-12-09, partendo da main pubblicato di fase 4 `571b9af`: richieste singole Android al solo ingresso/ritorno visibile con permessi già concessi, oppure su azione esplicita; annullamento in background e nessuna cronologia. Nuovo locale con coordinate facoltative, senza modificare anagrafiche esistenti. Matching Haversine con accuratezza/freschezza, casi distinti e scelta manuale in caso di più candidati. Home riusa ultima esperienza e aggregazioni di fase 4, foto/nota, dettaglio e registrazione suggerita cambiabile/rimuovibile; ricerca e manualità preservate. Interruttore persistente DataStore, default spento; permessi solo su azione contestuale, nessun prompt automatico dopo rifiuto.

Soglie iniziali centralizzate: 40 m più accuratezza corrente, accuratezza ≤ 50 m, età ≤ 120 s monotoni, raccolta provider 10 s e limite complessivo 12 s. Non sono certezza di presenza e restano da tarare sul Galaxy. Unica dipendenza diretta nuova DataStore Preferences 1.1.7; schema 1, ID app, DB, firma debug, backup disabilitato e identità visiva conservati. Nessun servizio remoto, geocoding o background tracking.

Build debug/release e lint riusciti; **50 unitari e 107 strumentali su API 37 superati**, nessun errore/fallimento/saltato, regressioni delle fasi precedenti incluse. Test dell'adattatore Android con provider sintetico dedicato, persistenza preferenza/coordinate, lifecycle, revoche/errori, scadenza, ambiguità, Home e conservazione dei dati. Lint zero errori e 16 avvisi, due controlli custom Lifecycle non caricati. Incidenti intermedi e comandi effettivi nel README.

Telefono collegato ma escluso esplicitamente dal runner: nessuna prova fisica della fase 5, installazione o lettura dei dati del Galaxy da parte dell'agente. Per richiesta del proprietario, predisposta [checklist per il successivo collaudo](PHASE5-GALAXY-CHECKLIST.md), soprattutto interni/locali vicini; risultati ancora da comunicare. Locali esistenti senza coordinate restano manuali (O-003); API 24, comportamento Samsung reale, TalkBack e consumo energetico non verificati. Fase 6 e restyling **non avviati**.

### 5.1 – Midnight Amber e restyling Speakeasy

Autorizzata dal proprietario dopo la fase 5 pubblicata (`a665bdc`). Il pacchetto esterno PROMPT-CODEX/DESIGN-BRIEF approva palette scura Midnight Amber, logo prima variante, Home B e board Bevande/dettaglio/registrazione. Wine & Gold resta nello storico, sostituita per l'identità corrente. Il proprietario comunica «checklist fatta» sul Galaxy A54 per la fase 5: attestazione complessiva, senza misure o risultati individuali aggiunti dall'agente. Soglie geografiche invariate.

Perimetro: design system nativo Compose/Material 3, tipografia locale redistribuibile, gerarchie, schede, pulsanti, navigazione, stelle comprese le mezze valutazioni, logo vettoriale e icone launcher adaptive/legacy/monochrome. Tutte le schermate, stati vuoti/errore/posizione e funzioni precedenti devono restare disponibili. Il tema chiaro è una proposta da implementare e verificare nel contrasto, con approvazione visiva ancora pendente. Nessuna modifica a persistenza, firma, ID app, backup, permessi, criteri geografici o funzionalità delle fasi successive.

Criteri: build debug/release, unitari, strumentali e lint; regressioni precedenti, contrasto di entrambi i temi, testo grande, foto assenti, stelle frazionarie e navigazione; ispezione sintetica di tutte le sezioni, dettagli/modulo/Impostazioni, Home generale e contestuale nei due temi, logo e maschere launcher. Font con licenze e provenienza incluse. Solo asset di produzione nel repository, nessun mockup/foto/database. Prove fisiche del restyling da attribuire separatamente; nessun intervento automatico sul Galaxy. Fase 6 non avviata.

Chiusura implementativa del 2026-12-09: design system nativo, Inter/Playfair statici OFL locali, tracciati logo e icone legacy/adaptive/monochrome, tutte le schermate e stati ridisegnati preservando funzioni, dati e privacy. Nessuna nuova dipendenza Gradle; schema, repository dati, storage, firma, ID e posizione invariati. Build debug/release, **54 unitari e 113 strumentali finali riusciti**, zero fallimenti/errori/saltati. Lint zero errori e 23 avvisi, inclusi tracciati logo complessi, varianti icona e suggerimento Modifier; dettagli ed esiti intermedi nel README. Contrasto, stelle, testo grande, selezione, navigazione, foto e regressioni verificate; schermate e maschere sintetiche ispezionate.

Il Galaxy non è stato usato dall'agente. [Checklist visiva 5.1](PHASE51-GALAXY-CHECKLIST.md) da eseguire dal proprietario, inclusa approvazione della proposta chiara. API 24, TalkBack reale e resa OEM non provati; nessun APK pubblicato e nessuna fase 6 avviata.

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
