# Doubtini – Modello dati

Revisione 1.1 – 2026-12-04

Database locale SQLite tramite Room. Modello di riferimento approvato implicitamente nella discussione, con correzione esplicita da Beverage a Product. I nomi fisici sono in inglese. Nessuna tabella utenti o sincronizzazione nella v1.0.

```mermaid
erDiagram
    PRODUCTS ||--o{ EXPERIENCES : product_id
    VENUES o|--o{ EXPERIENCES : venue_id
    PRODUCTS {
        text id PK
        text name
        text category
    }
    VENUES {
        text id PK
        text name
        real latitude
        real longitude
    }
    EXPERIENCES {
        text id PK
        text product_id FK
        text venue_id FK
        integer consumed_at
        integer rating
        integer price_cents
        text photo_path
    }
```

## `products`

| Campo | Tipo SQLite | Null | Significato |
|---|---|---|---|
| id | TEXT | No | UUID stabile |
| name | TEXT | No | Nome, non vuoto |
| category | TEXT | No | Codice categoria |
| producer | TEXT | Sì | Produttore o birrificio |
| ingredients | TEXT | Sì | Ingredienti cocktail, testo libero |
| vintage | TEXT | Sì | Annata vino, anche diciture non numeriche |
| product_subtype | TEXT | Sì | Tipologia vino/analcolico |
| style | TEXT | Sì | Stile birra |
| aging | TEXT | Sì | Invecchiamento distillato |
| notes | TEXT | Sì | Note identificative categoria Altro |
| created_at | INTEGER | No | Creazione |
| updated_at | INTEGER | No | Ultima modifica |

Codici stabili proposti: `COCKTAIL`, `WINE`, `BEER`, `SPIRIT`, `NON_ALCOHOLIC`, `OTHER`. Etichette UI italiane. Non aggiungere campo food/drink o categorie alimentari finché non necessario. I dati non pertinenti alla categoria restano null. Nome non univoco: prodotti diversi possono avere lo stesso nome. Rinomina preserva ID; non esporre delete o modifica altri attributi del prodotto nella v1.0.

## `venues`

| Campo | Tipo SQLite | Null | Significato |
|---|---|---|---|
| id | TEXT | No | UUID stabile |
| name | TEXT | No | Nome, non vuoto |
| latitude | REAL | Sì | Latitudine WGS84, da -90 a 90 |
| longitude | REAL | Sì | Longitudine WGS84, da -180 a 180 |
| created_at | INTEGER | No | Creazione |
| updated_at | INTEGER | No | Ultima modifica |

Coordinate entrambe presenti o entrambe null; valori finiti. Non imporre unicità del nome. Non salvare indirizzi o cronologia posizioni.

## `experiences`

| Campo | Tipo SQLite | Null | Significato |
|---|---|---|---|
| id | TEXT | No | UUID stabile |
| product_id | TEXT | No | FK `products.id` |
| venue_id | TEXT | Sì | FK `venues.id` |
| consumed_at | INTEGER | No | Momento di consumo |
| rating | INTEGER | No | Voto moltiplicato per 2, da 2 a 10 |
| price_cents | INTEGER | Sì | Prezzo in centesimi di euro, non negativo |
| photo_path | TEXT | Sì | Percorso relativo/nome file privato, una sola foto |
| notes | TEXT | Sì | Note personali |
| created_at | INTEGER | No | Creazione |
| updated_at | INTEGER | No | Ultima modifica |

Prezzo null = non indicato; 0 = gratuito. Accettare input decimale italiano senza perdita di centesimi, evitare Double per il prezzo. Nessuna tabella separata per foto o recensioni.

## Relazioni e integrità

- `product_id`: obbligatorio, FK con RESTRICT/NO ACTION all'eliminazione. Nessuna cancellazione prodotto da UI/repository di uso normale; il ripristino controllato dell'intero archivio è un'operazione distinta.
- `venue_id`: facoltativo, FK con CASCADE all'eliminazione del locale. Gestire la cancellazione delle foto nel livello repository/storage, non affidarla alla sola FK.
- Indici almeno su `experiences.product_id`, `experiences.venue_id`, `experiences.consumed_at`; valutare indice composto `(product_id, venue_id, consumed_at)` e ricerca dei nomi in base alle query effettive.
- Validazione coerente in UI, repository e import. Applicare vincoli DB quando supportati senza aggirare la gestione Room; testare FK e valori invalidi. Creazione contestuale di prodotto/locale ed esperienza in transazione per evitare record involontari.
- Usare UUID in formato testuale stabile; generazione locale. Timestamp di riferimento: epoch milliseconds UTC (Long). Visualizzare secondo fuso locale del dispositivo; gestione del fuso originale da definire se necessaria. `created_at` non cambia in modifica, `updated_at` sì.
- Versionare schema Room e prevedere migrazioni esplicite; non eliminare i dati durante upgrade.

## Valutazioni e aggregazioni

Input: 1, 1,5, ... 5; memorizzazione 2, 3, ... 10. Media visualizzata = `AVG(rating) / 2.0`; ultimo voto = `rating / 2.0` della riga più recente per `consumed_at`. Non salvare medie/conteggi denormalizzati. Conteggi con `COUNT(*)`, prodotti distinti nei locali con `COUNT(DISTINCT product_id)`.

Scope: prodotto globale; coppia prodotto-locale; prodotto senza locale (`venue_id IS NULL`); ultima esperienza del locale su tutti i prodotti. Non aggregare insieme locali omonimi: usare gli ID. Per parità di data consumo, ordinamento deterministico proposto: `created_at DESC, id DESC`. Media mostrata con un decimale e ordinata sul valore non arrotondato; zero esperienze = media/ultimo voto assenti, non 0. Le medie sono personali, non voti assoluti del locale.

Esempio test: Negroni al locale A con voti 5, 2, 4 -> media 11/3 ≈ 3,7, ultimo 4 se cronologicamente più recente, conteggio 3. Al locale B voto 5, senza locale voto 3 -> media complessiva 19/5 = 3,8. Eliminando A restano 2 esperienze, media 4,0, prodotto invariato.

## Immagini e preferenze

`photo_path` identifica una copia in storage privato persistente, non un URI temporaneo o un percorso assoluto legato a un dispositivo. Il riferimento deve essere univoco per foto gestita e validato durante import. I file non sono BLOB Room. Tema, interruttore di riconoscimento e data ultimo backup possono risiedere in DataStore; non sono entità di consumo.

## Estensioni future

UUID, timestamp, repository e backup versionato agevolano una futura migrazione verso account e API. Non equivalgono a una sincronizzazione già implementata; conflitti, eliminazioni remote e proprietà dei record saranno progettati separatamente.

## Implementazione della fase 2 – 2026-12-08

Schema iniziale Room **versione 1**, file privato stabile `doubtini.db`; nessun database applicativo era presente nella fase 1. Lo snapshot strutturale, privo di record, è tracciato in `app/schemas/it.dos.doubtini.data.local.DoubtiniDatabase/1.json`. Le entity Room sono interne al livello dati; i modelli `Product`, `Venue`, `Experience` e il contratto `DiaryRepository` appartengono al dominio.

Tutti i campi delle tre tabelle di riferimento sono presenti. UUID canonici minuscoli generati localmente; timestamp in millisecondi epoch, consumo indipendente dalla creazione; voto intero raddoppiato; prezzo `Long?` in centesimi. Nome e testi facoltativi sono ripuliti ai margini; un testo facoltativo vuoto diventa null. Le categorie sono i sei codici documentati, con attributi pertinenti soltanto alla categoria. Non sono aggiunti vincoli di unicità sui nomi o limiti temporali arbitrari al consumo.

Room genera PK, NOT NULL, FK prodotto RESTRICT e locale CASCADE, indici singoli su prodotto/locale/consumo e composto `(product_id, venue_id, consumed_at)`. Le annotazioni Room non espongono CHECK: `SchemaGuards` installa tramite callback `onOpen` trigger di validazione per UUID, nomi, categorie/attributi, coordinate, voto, prezzo e timestamp. I trigger proteggono inoltre identità/data di creazione, impediscono cancellazioni di prodotti anche senza esperienze, sostituzioni per ID e modifica degli attributi identificativi del prodotto diversi dal nome. Non vengono ricreate tabelle o alterati gli schemi generati da Room.

La stessa callback configura esplicitamente le FK nel pool Android con `setForeignKeyConstraintsEnabled(true)`, affinché anche le connessioni di lettura WAL riportino la stessa configurazione del writer Room. Attivazione, azioni FK e indici sono verificati sul database realmente aperto.

Questi trigger integrano lo snapshot Room ma **non sono inclusi nel suo JSON**: sono parte del contratto dello schema 1, con definizioni nel sorgente e test dedicati. Cambi futuri delle regole o della struttura richiedono una valutazione esplicita di versione/migrazione e dei trigger preesistenti; non basta modificare un `CREATE TRIGGER IF NOT EXISTS`.

Gli inserimenti DAO usano ABORT. Il repository valida prima della scrittura e può inserire prodotto/locale nuovi ed esperienza in un'unica transazione; un errore non lascia anagrafiche parziali. La cancellazione del locale è transazionale e conserva tutti i prodotti, le altre esperienze e il gruppo senza locale. Nessuna API di cancellazione prodotto o `REPLACE` è esposta. I campi foto restano riservati: nella fase 2 il repository accetta solo foto null e, se trova riferimenti inattesi a foto di un locale, rifiuta la cancellazione fino all'introduzione della gestione storage.

Le aggregazioni sono query osservabili `Flow`, senza valori denormalizzati: media non arrotondata, conteggio, ID/data/voto dell'ultima esperienza; gruppi prodotto-locale e null distinti. Il confronto del contesto null usa `venue_id IS :venueId`, non un filtro che significhi tutti i locali. I pareggi seguono consumo, creazione, ID decrescenti. Il locale espone conteggio esperienze/prodotti distinti e ultima esperienza, senza voto medio globale.

Non sono introdotte migrazioni fra versioni perché questa è la prima versione del DB. Non esiste fallback distruttivo: una versione sconosciuta senza percorso di migrazione fallisce conservando il file. I test coprono riapertura con dati, apertura dello snapshot 1, rifiuto di una versione non supportata senza perdita dei record, FK/indici, scritture invalide, rollback, duplicati e aggregazioni. Esiti effettivi nel README.

## Incremento fase 3 – 2026-12-08

Nome `doubtini.db`, versione **1**, snapshot e trigger della fase 2 invariati: i campi necessari erano già presenti, quindi non serve una migrazione. `photo_path` è ora utilizzato con nomi privati UUID `.jpg`, mai URI esterni o path assoluti. Il repository accetta cambi foto soltanto tramite Keep/Remove/Replace con bozza gestita; non consente di assegnare arbitrariamente un riferimento a un file. La protezione senza storage resta per istanze isolate prive di gestione foto.

DAO aggiunge osservazione singola, UPDATE ABORT, DELETE per UUID e lettura dei riferimenti foto. Modifica e cancellazione confrontano `updated_at` atteso; la modifica preserva ID/creazione, incrementa il timestamp e può cambiare prodotto/locale senza modificare le loro anagrafiche. Nuove anagrafiche create contestualmente sono nella stessa transazione: fallimento = rollback completo. Cancellare una esperienza conserva prodotti e locali, anche senza altre esperienze. Le query delle aggregazioni rimangono invariate e si invalidano automaticamente su insert/update/delete.

Lo storage rende persistente la nuova copia prima del riferimento Room; solo dopo commit raccoglie i file senza riferimenti. La cascade del locale usa la stessa pulizia, preservando prodotti e foto di esperienze altrove/senza locale; la UI di eliminazione locale resta alla fase 4. File condivisi inattesi sono mantenuti finché esiste un riferimento. Errore di pulizia dopo commit segnalato come manutenzione pendente, con recupero idempotente. Il dettaglio del protocollo, dei limiti e dei test è in TECHNICAL.md e README.md.

## Incremento fase 4 – 2026-12-09

Schema/versione **1** e snapshot JSON invariati: aggiunte soltanto query e operazioni compatibili con le tabelle/trigger esistenti. Le query bulk per prodotto, locale e coppia prodotto-locale condividono le formule `StatisticsSql` con le query singole. Media, ultimo ID/voto/data e conteggi restano derivati in SQL, mai salvati o ricalcolati nelle schermate. Il catalogo è uno snapshot transazionale di anagrafiche, esperienze e statistiche, invalidato anche da aggiornamenti che lasciano invariato il numero delle righe.

Una anagrafica priva di esperienze resta nello snapshot, senza riga statistica aggregata: il livello di presentazione espone conteggio zero e media/ultimo voto null. Nessuna valutazione inventata. Gli ID distinguono omonimi e contesti null; filtri e comparazioni non accorpano nomi uguali. Filtri e raggruppamenti non cambiano i record né l'ordinamento temporale di riferimento.

Rinomina di prodotto/locale: UPDATE dei soli nome e modifica, validazione non vuota, confronto versione attesa e incremento monotono del timestamp. Nessun aggiornamento degli altri attributi del prodotto o delle coordinate del locale. ID/creazione, riferimenti e record delle esperienze sono invariati.

L'eliminazione locale da interfaccia include versione attesa e conteggio confermato, controllati nella stessa transazione che esegue DELETE/CASCADE. Un cambiamento intervenuto prima del commit rifiuta l'operazione e richiede nuova conferma; il repository conserva tutti i prodotti e i contesti diversi. La pulizia post-commit usa tutti i riferimenti foto attuali, preserva copie ancora usate e restituisce lo stato di manutenzione pendente. Nessuna migrazione distruttiva, sostituzione di tabelle, seed o modifica ai divieti di eliminazione prodotto.

## Incremento fase 5 – 2026-12-09

Schema/snapshot/trigger **1** e nome `doubtini.db` invariati: i campi WGS84 nullable di Venue erano già presenti. Un nuovo locale può ricevere la coppia di coordinate da un fix valido, con scelta esplicita dell'utente; salvataggio insieme all'esperienza tramite la transazione già esistente. Coordinate assenti non impediscono la registrazione. Rinomina e riutilizzo di locale esistente mantengono le coordinate, anche null; nessuna API di aggiornamento automatico aggiunta. Si applicano validazione e vincoli precedenti (coppia completa, finita e nei range).

Posizione corrente e candidati restano volatili, senza nuova tabella o cronologia. La sola preferenza di riconoscimento risiede in DataStore, separata dai dati di consumo e sempre esclusa dal backup automatico Android. Matching locale e Home riusano anagrafiche e statistiche esistenti, preservando null, UUID e ordinamenti temporali. Nessuna migrazione necessaria o distruttiva.
