# Doubtini – Requisiti funzionali

Revisione 1.1 – 2026-12-04. Requisiti consolidati; i dettagli ancora aperti sono in `DECISIONS.md`.

## FUN-001 – Registrazione delle esperienze

Registrare una singola esperienza relativa a un prodotto, selezionato dall'archivio oppure creato durante la registrazione. Il locale è facoltativo. Supportare esperienze a casa e in altri contesti senza creare locali fittizi.

| Campo | Obbligatorio | Comportamento |
|---|---|---|
| Prodotto | Sì | Nuovo oppure esistente |
| Valutazione | Sì | 1–5 con mezze stelle |
| Data e ora del consumo | Sì | Precompilate e modificabili |
| Locale | No | Esistente o nuovo; confermabile/cambiabile/rimuovibile |
| Foto | No | Al massimo una |
| Note personali | No | Testo libero |
| Prezzo | No | Inserimento manuale in euro |

## FUN-002 – Consultazione per locale

Cercare un locale e visualizzare ultima esperienza nel locale e prodotti consumati, con media, ultima valutazione e numero di esperienze per prodotto nel locale selezionato. Accedere alle singole esperienze. Rendere distinguibili le valutazioni alte e basse, senza suggerimenti predittivi. Nessun voto complessivo del locale.

## FUN-003 – Consultazione per bevanda

Cercare una bevanda per nome o produttore, filtrare per categoria e ordinare per nome, media o numero di esperienze. Nel dettaglio mostrare dati identificativi, media complessiva, ultima valutazione e numero di esperienze; confrontare i locali con le rispettive medie, ultime valutazioni e conteggi. Includere il gruppo «Senza locale», non un locale fittizio. Consentire accesso allo storico complessivo e per contesto.

## FUN-004 – Assistenza alla scelta

Usare esclusivamente le esperienze registrate per recuperare informazioni e confrontare le valutazioni. Non dedurre preferenze per prodotti mai provati, né introdurre profilazione automatica o AI predittiva.

## FUN-005 – Esperienze ripetute e aggregazioni

Conservare ogni esperienza separatamente. La media è la media aritmetica delle valutazioni pertinenti, senza pesi temporali; l'ultima valutazione è quella dell'esperienza con data/ora di consumo più recente, non dell'ultimo record modificato. Mostrare anche il numero di esperienze. Le aggregazioni per prodotto+locale non devono includere consumi in altri locali o senza locale. Le aggregazioni complessive del prodotto includono tutte le sue esperienze. Aggiornare le informazioni dopo creazione, modifica, eliminazione o ripristino. Nessuna valutazione per un prodotto senza esperienze: visualizzare uno stato vuoto, non zero stelle.

## FUN-006 – Sistema di valutazione

Valori consentiti: 1, 1,5, 2, 2,5, 3, 3,5, 4, 4,5, 5. La valutazione è obbligatoria. La media può avere valori intermedi; non arrotondare le singole esperienze o alterare i dati per visualizzare la media. Regole di rappresentazione in `DATABASE.md`.

## FUN-007 – Fotografia

Al massimo una foto facoltativa per esperienza, acquisita dalla fotocamera o selezionata dalla galleria. Visualizzarla nel dettaglio e nelle anteprime pertinenti; consentire sostituzione e rimozione durante la modifica. Conservare una copia privata indipendente dal file originale. Eliminare soltanto la copia gestita da Doubtini quando non più associata; non cancellare foto originali dell'utente.

## FUN-008 – Localizzazione dei locali

Acquisire e salvare facoltativamente latitudine e longitudine del locale con il consenso dell'utente. Il nome è l'unico dato manuale necessario. Il rifiuto dei permessi, la localizzazione disattivata o una posizione indisponibile non bloccano la registrazione e la consultazione manuale.

## FUN-009 – Riconoscimento dei locali conosciuti

Con app aperta e funzione abilitata, acquisire la posizione corrente all'apertura/ritorno in primo piano e confrontarla con le coordinate dei locali già registrati. Evidenziare il locale compatibile e l'ultima esperienza con valutazione, prodotti già consumati e relative medie. Se il rilevamento è ambiguo, proporre una selezione manuale. Non affermare che l'utente si trova in un locale se la posizione non è sufficientemente attendibile. Non creare automaticamente esperienze o locali. Nessuna geolocalizzazione in background, cronologia degli spostamenti, notifica ad app chiusa o servizio esterno di ricerca dei locali.

## FUN-010 – Semplicità di registrazione

Una sola schermata principale, con dettagli aggiuntivi espandibili. Non richiedere competenze specialistiche; nome, eventuale produttore e foto possono bastare a riconoscere una bevanda. Obiettivo di usabilità proposto: una nuova esperienza tipica in circa 20 secondi, senza rendere tale tempo un vincolo rigido di collaudo.

## FUN-011 – Dati del prodotto e categorie

Nome e categoria obbligatori; campi aggiuntivi facoltativi:

| Categoria | Campi aggiuntivi |
|---|---|
| Cocktail | Ingredienti |
| Vino | Produttore, annata, tipologia |
| Birra | Birrificio, stile |
| Distillato | Produttore, invecchiamento |
| Analcolico | Produttore, tipologia |
| Altro | Note |

Il birrificio è rappresentato internamente come produttore. Non è previsto un campo dedicato al vitigno. Le informazioni aggiuntive appartengono al prodotto, non alla singola esperienza.

## FUN-012 – Riutilizzo dei prodotti

Permettere la selezione di un prodotto esistente senza ricompilarne i dati. Una nuova esperienza mantiene il proprio voto, data, locale, prezzo, note e foto.

## FUN-013 – Registrazione dei locali

Inserimento manuale del nome, acquisizione automatica facoltativa delle coordinate. Nessun indirizzo, comune, recapito, orario, note del locale, Google Places o servizio analogo. I locali registrati sono riutilizzabili. Nomi identici possono appartenere a locali diversi; non imporre unicità del nome.

## FUN-014 – Autocompletamento

Durante la digitazione proporre prodotti e locali esistenti, con corrispondenza parziale e senza distinzione tra maiuscole e minuscole. Per i prodotti mostrare categoria ed eventuale produttore. Consentire selezione o creazione esplicita di una nuova anagrafica. Non unire automaticamente elementi simili; nessun controllo fuzzy avanzato nella v1.0.

## FUN-015 – Accorpamento delle anagrafiche

Escluso dalla v1.0, sia manuale sia automatico.

## FUN-016 – Eliminazione dei locali

Consentire l'eliminazione del locale, con conferma esplicita e indicazione del numero di esperienze coinvolte. Eliminare tutte le esperienze e copie fotografiche gestite dall'app associate a quel locale. Conservare i prodotti, le esperienze altrove e quelle senza locale. Ricalcolare le aggregazioni. L'operazione non è annullabile dall'interfaccia.

## FUN-017 – Gestione dei prodotti

Consentire la rinomina del prodotto mantenendone identificativo e tutte le esperienze. Non consentire eliminazione di prodotti, neppure se privi di esperienze, né modifica degli altri dati anagrafici nella v1.0. Nessun accorpamento. Eventuali modifiche ulteriori saranno valutate in futuro.

## FUN-018 – Esportazione del backup

Generare manualmente un unico archivio contenente tutti i prodotti (anche privi di esperienze), locali, coordinate, esperienze, valutazioni e fotografie, preservando gli identificativi e le relazioni. Permettere all'utente di scegliere la destinazione. Nessun account né connessione obbligatoria. Mostrare la data dell'ultima esportazione riuscita. Informare che l'archivio contiene dati personali; la cifratura non è prevista nel formato iniziale proposto.

## FUN-019 – Ripristino del backup

Importare un backup anche su una nuova installazione. Validare integralmente formato, compatibilità, dati, relazioni e immagini prima di alterare l'archivio esistente. Chiedere conferma esplicita: il ripristino sostituisce completamente i dati personali correnti, non li integra. Un file non valido, un annullamento o un errore non devono provocare perdita dei dati correnti. Preservare gli identificativi e le relazioni. Non modificare gli originali della galleria.

## FUN-020 – Modifica ed eliminazione delle esperienze

Consentire modifica dei dati della singola esperienza (inclusi prodotto/locale associati, data, voto, prezzo, note e foto) e cancellazione previa conferma. Conservare le altre esperienze, i prodotti e i locali anche se rimasti senza esperienze. Aggiornare tutte le aggregazioni interessate. L'estensione esatta della modifica dell'associazione è una scelta di consolidamento esplicitata in DECISIONS.md.

## FUN-021 – Modifica dei locali

Consentire la correzione del nome del locale senza cambiare ID né alterare le esperienze. La correzione/riacquisizione delle coordinate è un dettaglio ancora da definire; non sovrascriverle automaticamente a ogni visita.

## FUN-022 – Preferenze

Consentire di abilitare/disabilitare il riconoscimento geografico dei locali e scegliere tema chiaro, scuro o automatico. Mostrare versione dell'applicazione. Le funzionalità manuali restano disponibili senza riconoscimento automatico.
