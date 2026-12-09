# Doubtini – Registro delle decisioni

Revisione 1.2 – 2026-12-09 (fase 5.1)

Registro consolidato dalla conversazione progettuale. Non attribuisce date individuali non verificate alle singole decisioni. Distinguere le approvazioni del proprietario, le scelte tecniche di riferimento e i dettagli aggiunti durante la redazione. Gli ultimi due gruppi non autorizzano modifiche del perimetro.

## Decisioni approvate

| ID | Decisione |
|---|---|
| D-001 | Assistente alla scelta; diario come fonte delle informazioni. |
| D-002 | Recupero e confronto delle esperienze; nessun suggerimento predittivo nella v1.0. |
| D-003 | Esperienze anche fuori da un locale, inclusa casa; locale facoltativo. |
| D-004 | Consultazione per locale e per bevanda entrambe centrali. |
| D-005 | Storico completo; evidenziare media e ultimo voto. |
| D-006 | Voto obbligatorio 1–5 con mezze stelle (minimo 1). |
| D-007 | Una sola foto per esperienza, facoltativa, da fotocamera o galleria. |
| D-008 | Coordinate dei locali e riconoscimento solo con app aperta; niente notifiche/background. |
| D-009 | Campi prodotto ed esperienza come FUN-001/011; informazioni specifiche facoltative. |
| D-010 | Locale: solo nome da digitare, coordinate facoltative automatiche; inserimento manuale, niente ricerca esterna. |
| D-011 | Autocompletamento; niente accorpamento nella v1.0. |
| D-012 | Eliminare un locale elimina tutte le sue esperienze; prodotti e altre esperienze restano. |
| D-013 | Non eliminare prodotti; al massimo rinominarli; conservarli anche senza esperienze. |
| D-014 | Backup/ripristino manuale completo di foto; ripristino sostitutivo previa conferma, non merge. |
| D-015 | Possibile centralizzazione futura con account, senza anticiparne lo sviluppo. |
| D-016 | Home, Bevande, Locali, Diario e impostazioni separata; nuova esperienza raggiungibile dalle sezioni. |
| D-017 | Ricerca e filtri Bevande, ricerca per produttore, ordinamenti, conteggio esperienze, nessun rating globale locale, precompilazione da dettaglio. |
| D-018 | Diario cronologico raggruppato per mese con filtri; registrazione a schermata unica, modifica/eliminazione esperienza, impostazioni e temi. |
| D-019 | Entità `Product`, tabella `products`, FK `product_id`; interfaccia v1.0 «Bevande»; eventuale cibo futuro, non implementato. |
| D-020 | Palette Wine & Gold, temi chiaro/scuro/automatico. Storica: identità sostituita da D-023 in fase 5.1; modalità tema conservate. |
| D-021 | Icona fusione punto interrogativo-calice, con priorità alla riconoscibilità del punto interrogativo. |
| D-022 | Repository GitHub pubblico; dati degli utenti sempre privati/locali nella v1.0; distribuzione APK e licenza sono decisioni separate. |

## Baseline tecnica emersa dalla discussione

Stack Kotlin/Compose/Material 3/Room/DataStore/MVVM+Repository/Navigation Compose, UUID, timestamp, rating intero raddoppiato, prezzo in centesimi di euro, foto private su file con compressione, backup JSON+ZIP `.doubtini`. Queste proposte sono state considerate implicitamente approvate durante il passaggio alla grafica; non c'è stata approvazione puntuale di ogni dettaglio. Sono baseline per Codex, non prescrizioni immutabili sulle versioni o implementazioni. Il progetto reale va ispezionato prima di modificare la configurazione.

## Scelte di consolidamento, aggiunte per rendere i requisiti operativi

Non tutte sono state discusse individualmente; sono dichiarate qui affinché il proprietario possa verificarle. Le prime implementazioni devono rispettare lo scope e documentare eventuali alternative.

- C-001: uso di nome `Product` per tutti i livelli tecnici; `producer` comprende birrificio; codici categoria stabili in inglese. Nessun campo food/drink ora.
- C-002: timestamp epoch ms UTC, data consumo per ultima esperienza, tie-break deterministico `created_at`/ID; media aritmetica non ponderata con un decimale a schermo, ordinamento sul valore reale. Nessuna media fittizia quando non esistono esperienze.
- C-003: anagrafiche omonime consentite (evitare vincoli che confondano prodotti/locali diversi); niente fuzzy matching avanzato nella prima versione. Autocompletamento è il presidio iniziale.
- C-004: modifica esperienza comprende la correzione di prodotto e locale associati; nessuna modifica degli altri attributi di prodotto già registrato. Rinomina locale consentita; revisione delle coordinate da definire.
- C-005: nessun voto preimpostato in nuova esperienza; foto sostituibile/rimuovibile. Un locale suggerito è sempre revocabile, e le selezioni esplicite prevalgono sulla posizione.
- C-006: JSON di backup include tutti i record e foto; le preferenze di dispositivo (tema, interruttore, data ultima esportazione) non sono incluse nel perimetro obbligatorio. Formato iniziale senza cifratura, con avviso privacy; nessun merge.
- C-007: dettagli di sicurezza e robustezza (staging foto, validazione backup, protezione ZIP, transazioni, pulizia orfani, no log sensibili, niente migrazioni distruttive). La cancellazione interessa solo copie private, non originali della galleria.
- C-008: esadecimali e ruoli cromatici da bozze precedenti, da rifinire per contrasto; logo non definitivo. Navigazione e layout sono funzionali, non specifiche pixel-perfect.
- C-009: roadmap proposta, struttura dei package indicativa, uso del Gradle Wrapper e test per incremento. Non è stato creato codice né verificato il progetto reale.
- C-010: riconoscimento anche al ritorno in primo piano, richiesta limitata nel tempo; niente rilevamenti automatici quando disabilitato; nessun aggiornamento automatico delle coordinate già salvate.

- C-011: controlli di sicurezza Git prima della pubblicazione, fixture sintetiche e asset autorizzati, esclusioni mirate dei file locali e di firma. Non è stato ispezionato il repository né modificato il suo `.gitignore`.

## Punti ancora aperti

| ID | Questione | Indicazione |
|---|---|---|
| O-001 | min/target/compile SDK, Gradle e versioni librerie | Ispezionare progetto esistente e compatibilità. |
| O-002 | Provider posizione, raggio, accuratezza, freschezza, timeout | Prima implementazione I5; soglie Alpha da verificare/tarare su Galaxy A54, inclusi locali adiacenti. |
| O-003 | Correzione/riacquisizione delle coordinate di un locale già registrato | Definire prima di esporre questa azione; non modificarle silenziosamente. |
| O-004 | Risoluzione, formato, compressione foto e gestione EXIF | Testare leggibilità delle etichette e uso memoria. |
| O-005 | Contratto JSON esatto, limiti import, checksum e versione formato | Definire prima della fase backup; garantire compatibilità e recupero. |
| O-006 | Eventuale cifratura backup | Non prevista nella proposta iniziale; valutare se richiesta, informare utente. |
| O-007 | Logo finale, adaptive icon, font marchio | Da creare; punto interrogativo prevalente. |
| O-008 | Dettagli visuali, ordinamenti a parità di voto e gestione del fuso originale | Preferire default semplici, documentare se rilevanti. |
| O-009 | Configurazione di firma e distribuzione APK | Definire sul progetto reale, senza committare segreti. |
| O-010 | Conferma della semantica di modifica associazioni e dati extra già registrati | Riferimento C-004; eventuali ampliamenti richiedono approvazione. |
| O-011 | Licenza del codice e degli asset, eventuali regole di contribuzione e pubblicazione APK | Decisione separata del proprietario; non scegliere una licenza né pubblicare release automaticamente. |

L'obiettivo di inserimento in circa 20 secondi è una proposta di usabilità, non una SLA. Nessuna funzionalità futura è obbligatoria ora. Quando una decisione viene presa, aggiornare i requisiti interessati e questo registro.

## Scelte di implementazione della fase 1 – 2026-12-07

Richiesta esplicita del proprietario: implementare esclusivamente la fase 1, con temi, navigazione, schermate iniziali e test; mantenere l'icona Android e non introdurre persistenza dei dati personali, foto, posizione o backup. Nessun commit/push né avvio della fase 2.

- I-001: Navigation Compose 2.9.8, senza aggiornare la toolchain esistente o aggiungere plugin di serializzazione; sei route statiche senza argomenti. La selezione ripetuta dei tab non aggiunge schermate duplicate; Indietro da una sezione secondaria principale torna alla Home.
- I-002: tema iniziale automatico; scelta conservata nello stato salvabile Compose durante navigazione e ricreazione. La persistenza delle preferenze con DataStore resta alla fase 6, coerentemente con la roadmap; non viene anticipata ora.
- I-003: schermata Nuova esperienza limitata a titolo, spiegazione, avviso di indisponibilità e ritorno. Nessun form o comando che simuli un salvataggio. Ricerca e filtri reali restano alla fase 4.
- I-004: stati vuoti statici e nessuna sorgente dati; ViewModel e repository saranno introdotti quando avranno una responsabilità concreta. Nessun dato dimostrativo permanente.
- I-005: ruoli Wine & Gold espliciti, colori dinamici disattivati, contenuti scorrevoli e risorse testuali italiane. Icone UI vettoriali del progetto; nessuna modifica alle risorse launcher. Valori cromatici e contrasto verificabili automaticamente.
- I-006: dopo l'errore effettivo `InputManager.getInstance` su API 37, aggiornare solo Espresso a 3.7.0 e AndroidX JUnit a 1.3.0 per eseguire i test UI. Toolchain e dipendenze applicative preesistenti restano invariate; motivazione e fonte in TECHNICAL.md.

## Indicazioni operative e fase 2 – 2026-12-08

Il proprietario conferma installazione/avvio della fase 1 su emulatore e Samsung Galaxy A54; quest'ultimo diventa il riferimento per le verifiche manuali. Priorità operativa: Alpha utilizzabile sul campo, funzionalità/stabilità/integrità prima delle rifiniture estetiche. Non cambia il perimetro del prodotto né autorizza l'avvio automatico della fase 3. Commit e push su main delle fasi completate sono ora autorizzati dopo verifica di diff, sicurezza e test. La fase 1 risulta già pubblicata con `a75efba28d4a5d9adb8ba3b04d8f45b236771cff`, verificato sul remoto; nessun commit duplicato.

- I2-001: Room 2.8.5 con KSP 2.3.15 e coroutine Android 1.9.0; nessun aggiornamento dello stack preesistente, framework DI, database prepopolato o servizio remoto.
- I2-002: primo schema versione 1, file stabile privato `doubtini.db`; snapshot Room tracciato senza record. Nessun fallback distruttivo: nuove versioni richiederanno migrazioni esplicite e verificate.
- I2-003: dominio privo di annotazioni Room, entity/DAO interni al livello dati e un repository per le tre anagrafiche correlate. Stato osservabile Flow, I/O asincrono, inserimenti ABORT e transazioni per record correlati. Nessuna schermata aggiunta alla fase 1.
- I2-004: vincoli non esprimibili con le annotazioni Room affidati a trigger aggiuntivi versionati e testati; protezione da REPLACE, modifica identità e cancellazione prodotti anche senza esperienze. La sola FK non proteggerebbe prodotti inutilizzati.
- I2-005: media/conteggio e ultimo voto calcolati in SQL nei contesti approvati, senza arrotondamento o denormalizzazione; locale senza voto medio globale. Timestamp di consumo indipendente da creazione/modifica, con pareggi come C-002.
- I2-006: backup cloud e trasferimento Android disattivati esplicitamente prima di introdurre persistenza; application ID e firma debug locale conservati. Test con fixture soltanto su emulatore, evitando installazioni/disinstallazioni automatiche sul Galaxy A54.
- I2-007: `photo_path` resta nel modello iniziale ma il repository non accetta foto finché manca lo storage della fase 3. La cancellazione di un locale con riferimenti foto inattesi fallisce e preserva i dati; nessuna cancellazione parziale o falso successo.

## Scelte di implementazione della fase 3 – 2026-12-08

Incremento richiesto esplicitamente dal proprietario, partendo da fase 2 pubblicata su main (`0f38d94`). Nessuna decisione di prodotto approvata modificata.

- I3-001: schema Room 1 e nome DB invariati; UPDATE ABORT e confronto `updated_at` per evitare sovrascritture concorrenti. UUID stabili per bozza/nuove anagrafiche, gate sincrono di salvataggio e recupero di un inserimento già commesso. Nessuna migrazione o fallback distruttivo.
- I3-002: SavedStateHandle e Bundle di primitivi per recuperare il modulo durante ricreazione/ripristino Android; immagini separate in staging privato, senza serializzarle nello stato. Non è una nuova funzione di bozze permanenti. Prezzi BigDecimal/Long, voto inizialmente null.
- I3-003: Photo Picker con fallback del contratto AndroidX, TakePicture e FileProvider ristretto; nessun nuovo permesso generale. ExifInterface 1.4.2 e API bitmap Android, senza libreria di caricamento immagini aggiuntiva. Solo copie private, mai cancellazione degli originali.
- I3-004: parametri foto iniziali reversibili (JPEG 92, massimo 3200 px, sorgente 32 MiB/120 Mpx, decodifica circa 12 Mpx); tutte le otto orientazioni, metadati sorgente non copiati. Privilegiare le etichette; collaudo con foto reali sul Galaxy A54 ancora da eseguire, senza pubblicare tali immagini.
- I3-005: file pronto prima del commit DB; vecchia copia rimossa dopo commit e solo senza riferimenti. Mutex e NonCancellable coordinano il protocollo, recupero orfani all'avvio/dopo scrittura; cleanup fallita comunicata senza negare un salvataggio riuscito. Bozze abbandonate senza lease raccolte dopo sette giorni; nessuna promessa di atomicità SQLite/filesystem.
- I3-006: lista minima nel Diario e dettaglio/edit/delete autorizzati nella richiesta di fase 3 per provare il ciclo completo. Cataloghi, ricerca/filtri e raggruppamenti di consultazione rimangono fase 4. Nessuna partenza autonoma della fase successiva.
- I3-007: nuove dipendenze Lifecycle Compose/runtime/saved-state 2.9.4, coerenti con il runtime già risolto; iniezione manuale. Application ID, firma debug locale, versione app, backup disabilitato e icona Android conservati. Test sintetici sull'emulatore; nessun runner distruttivo sul telefono principale.

## Indicazioni operative e scelte della fase 4 – 2026-12-09

Il proprietario comunica collaudo riuscito della fase 3 sul Galaxy A54 (nuovo/riuso prodotto e locale, mezze stelle, senza locale, camera/galleria, persistenza, modifica voto e cancellazione singola). Attribuzione manuale al proprietario; nessun dato/foto del telefono acquisito. L'incarico successivo autorizza esclusivamente consultazione, ricerca, confronto e gestione anagrafiche della fase 4, con commit/push della fase verificata; non la fase 5.

- I4-001: schema 1 invariato e nessuna nuova dipendenza. Proiezioni SQL bulk con formule condivise con le query singole, snapshot transazionale e un ViewModel di consultazione condiviso. Nessuna seconda logica di media/ultimo voto nelle schermate, nessuna query per ogni scheda.
- I4-002: ricerca letterale parziale case-insensitive; nessun fuzzy matching. Nome crescente, medie/conteggi decrescenti e tie-break nome normalizzato/UUID; confronto contesti su media reale non arrotondata. Prodotti senza esperienze mantengono medie/voti assenti. Home con cinque esperienze recenti, non raccomandazioni.
- I4-003: Diario ricerca bevanda/produttore/locale/note, filtri in AND, periodo a giorni locali inclusivi e range voto inclusivo. Calendar gestisce i cambi d'ora; intervalli invertiti danno errore. Scope storico prodotto/locale/null vincolante. Stato filtri di sessione nei ViewModel, nessuna nuova preferenza permanente.
- I4-004: rinomina transazionale limitata al nome con versione attesa e timestamp monotono. Conferma eliminazione locale legata a versione e conteggio: cambiamenti richiedono conferma aggiornata. Cascade e foto riutilizzano il protocollo sicuro di fase 3, con segnalazione della pulizia pendente; prodotti sempre conservati.
- I4-005: anteprime private entro 320 px, cache LRU 8 MiB più immagini visibili, decodifica I/O e icona accessibile se assenti/illeggibili. Nessuna libreria aggiuntiva; vettori di categoria locali e icona launcher conservata. Messaggi con spazio misurato per non coprire azioni durante la consultazione rapida.
- I4-006: dopo rinomina, modulo e dettaglio esperienza aggiornano i nomi delle anagrafiche mantenendo le associazioni e gli altri campi. Un dettaglio rimosso dalla cascade svuota i dati non più esistenti; un errore di lettura consente ritorno e nuovo tentativo, senza cancellare dati. I test e le immagini di review sono esclusivamente sintetici; prove fisiche della fase 4 da distinguere dal collaudo di fase 3 comunicato dal proprietario.

## Indicazioni operative e scelte della fase 5 – 2026-12-09

Il proprietario comunica tutti e nove i controlli manuali della fase 4 superati sul Galaxy A54, negli ambiti di conservazione dati/foto, ricerca/consultazione/aggregazioni, registrazione precompilata, filtri, rinomina e cancellazione locali. Attribuzione al proprietario; nessun dato del telefono acquisito. Il nuovo incarico autorizza solo la fase 5 e la sua pubblicazione dopo verifica; non la fase 6 né un restyling.

- I5-001: LocationManager/LocationManagerCompat già disponibili, nessun SDK di posizione o servizio remoto aggiunto. Richieste singole limitate nel tempo, attive solo durante visibilità dell'app; cancellazione in ON_STOP e nessun timer che riacquisisca automaticamente.
- I5-002: parametri Alpha in LocationPolicy: raggio base 40 m più accuratezza corrente, accuratezza ≤ 50 m, età ≤ 120 s su orologio monotono, limite complessivo 12 s. Candidati compatibili, mai certezza di presenza; tutti quelli entro la soglia restano candidati, nessuna scelta automatica in caso di ambiguità. Taratura fisica ancora necessaria (O-002).
- I5-003: riconoscimento inizialmente disattivato; sola nuova preferenza persistente con DataStore Preferences 1.1.7. Permessi FINE+COARSE contestuali su azione esplicita, nessun prompt automatico dopo rifiuto. Posizione approssimativa non sufficiente per distinguere locali; alternativa manuale sempre presente. Errori delle preferenze sospendono i sensori e non resettano i file.
- I5-004: coordinate facoltative solo su richiesta per un nuovo locale, nella stessa transazione dell'esperienza. Nessun aggiornamento automatico né azione di correzione di coordinate esistenti; O-003 resta aperto. Le coordinate accettate appartengono alla bozza finché non salvata/scartata, senza cronologia di spostamenti.
- I5-005: Home contestuale usa componenti e aggregazioni di fase 4, senza nuove formule di rating. Suggerimento applicato una sola volta alla nuova bozza, modificabile/rimuovibile e incapace di sovrascrivere scelte esplicite; nessuna creazione automatica di record. Ricerca e consultazione manuali mantenute.
- I5-006: ID app, nome/schema DB, firma debug, backup disabilitato, temi e icona launcher invariati. Nessun tema persistente o backup di fase 6. Prove automatiche sull'emulatore con fixture/provider sintetici; telefono principale escluso dal runner, checklist separata per il collaudo geografico sul campo.

## Fase 5.1 – Approvazioni e scelte di presentazione – 2026-12-09

- D-023 (approvazione proprietario): Midnight Amber/Speakeasy sostituisce D-020 per l'identità corrente. Palette scura, prima variante logo, Home B e board delle tre schermate approvati nel pacchetto esterno. Tema chiaro da proporre con verifica contrasto, approvazione visiva ancora pendente. D-020 resta come decisione storica.
- Attestazione proprietario: «checklist fatta» per la fase 5 sul Samsung Galaxy A54, comunicata nel pacchetto; nessuna misura o esito individuale dedotto dall'agente. Soglie geografiche conservate; questa attestazione non collauda il nuovo restyling.
- I51-001: font UI Inter 4.1 statici Regular/SemiBold e Playfair Display statici Regular/Bold non modificati, locali, OFL e copyright incorporati. Nessuna nuova dipendenza o download a runtime; fonte/hash in ASSET-NOTICES. Il lettering del logo rimane il tracciato fornito, non il font UI.
- I51-002: VectorDrawable dai vettori piatti autorizzati, varianti di contrasto per logo chiaro/scuro, icone legacy/adaptive/monochrome. Nessun effetto metallico bitmap dei mockup copiato nel prodotto. Solo asset di produzione nel repository.
- I51-003: anteprima prodotto = prima foto nell'ordine di consumo già definito (consumedAt, createdAt, UUID decrescenti), indipendente dall'ultima esperienza eventualmente senza foto. Mappa calcolata in un passaggio fuori dal thread principale; cache e storage precedenti riusati, nessuna query/aggregazione nuova.
- I51-004: comandi e navigazione conservati; azione principale larga sopra la barra inferiore in spazio misurato. Categorie Bevande in chip, filtri Diario con menu esistenti; stelle decorative frazionarie accompagnate da numeri, selettore a nove scelte da almeno 48 dp per rendere espliciti i mezzi punti. Nessuna preselezione, limite note o funzione dei mockup aggiunta.
- I51-005: nessuna modifica a dati, foto originali/copie private, schema, UUID, firma, permessi, posizione o backup. Nessun uso del telefono da parte dell'agente; test/installazioni solo emulatore, collaudo visivo Galaxy da eseguire. Fase 6 non avviata.
