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
