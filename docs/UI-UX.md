# Doubtini – Interfaccia ed esperienza utente

Revisione 1.2 – 2026-12-09 (fase 5.1)

## UX-001 – Principi

L'assistenza alla scelta precede la consultazione cronologica. Accesso rapido alla registrazione. Evitare schermate dense, campi specialistici obbligatori, statistiche generali sul consumo e classifiche annuali. Usare componenti accessibili, etichette leggibili, indicatori numerici oltre al colore e target touch adeguati.

## UX-002 – Navigazione

Barra inferiore con Home, Bevande, Locali, Diario. Impostazioni accessibili separatamente dalla Home. Azione «Nuova esperienza» facilmente raggiungibile da tutte le quattro sezioni. Da dettaglio bevanda/locale, precompilare rispettivamente il prodotto/locale. Tutti i percorsi devono permettere di tornare indietro senza perdita inattesa di dati; per modifiche non salvate prevedere conferma quando necessario.

```mermaid
flowchart TD
  A[Home] --> R[Ricerca generale]
  A --> S[Impostazioni]
  B[Bevande] --> P[Dettaglio bevanda]
  C[Locali] --> L[Dettaglio locale]
  D[Diario] --> E[Dettaglio esperienza]
  R --> P
  R --> L
  A --> L
  P --> H[Storico filtrato]
  L --> H
  H --> E
  E --> M[Modifica esperienza]
  A --> N[Nuova esperienza]
  B --> N
  C --> N
  D --> N
  P --> N
  L --> N
```

## UX-003 – Home contestuale

La ricerca generale e la nuova esperienza sono disponibili in tutti gli stati.

- Locale riconosciuto: mostrare nome, ultima esperienza (data, bevanda, voto, eventuale nota/foto), elenco bevande consumate con medie, ultimi voti e conteggi. Accesso al dettaglio locale.
- Più locali compatibili: mostrare candidati, lasciare selezionare il locale; nessuna associazione automatica ambigua.
- Nessun locale riconosciuto: ricerca, esperienze recenti, nuova esperienza.
- Permesso assente o posizione non disponibile: stessa operatività manuale, messaggio non bloccante quando utile. Distinguere l'impossibilità di rilevare la posizione dal fatto che non ci siano locali noti.
- Primo avvio senza esperienze: breve spiegazione del valore dell'app e invito a registrare la prima esperienza.

## UX-004 – Ricerca generale

Ricerca su prodotti (nome/produttore) e locali (nome), distinguendo i due tipi di risultato. Aprire il dettaglio corrispondente; ricerca indipendente dai permessi di localizzazione.

## UX-005 – Geolocalizzazione

Chiedere il permesso in un contesto comprensibile; consentire di proseguire senza. Non mostrare richieste ripetute a ogni apertura dopo un rifiuto. Un locale suggerito è sempre modificabile/rimuovibile nella registrazione. La posizione non deve sovrascrivere una selezione esplicita.

## UX-006 – Stile

Vedere `BRAND.md`. Temi chiaro, scuro e automatico. Le bozze concettuali discusse non sono asset o layout pixel-perfect vincolanti.

## UX-007 – Bevande

Elenco delle anagrafiche, ricerca per nome/produttore, filtro categoria (Tutte, Cocktail, Vino, Birra, Distillato, Analcolico, Altro), ordinamento per nome, media, numero esperienze. Mostrare nome, categoria, eventuale produttore, media, ultimo voto e conteggio. Accesso al dettaglio; prodotti senza esperienze restano visibili con stato «Nessuna esperienza». Stato vuoto distinto da nessun risultato di ricerca.

## UX-008 – Dettaglio bevanda

Mostrare nome, categoria e informazioni identificative disponibili, media complessiva, ultimo voto, conteggio. Raggruppare esperienze per locale e «Senza locale», con media, ultimo voto e conteggio del gruppo. Ordinamento di riferimento per media decrescente. Consentire accesso allo storico completo o filtrato per gruppo; rinominare prodotto; creare nuova esperienza con prodotto precompilato. Nessun comando di eliminazione o modifica altri attributi del prodotto.

## UX-009 – Locali

Ricerca per nome, elenco locali, conteggio esperienze e prodotti distinti. Evidenziare il locale o i candidati nelle vicinanze, senza confondere un'indicazione di prossimità con certezza di presenza. Non duplicare i record nell'archivio. Nessun rating complessivo del locale.

## UX-010 – Dettaglio locale

Nome, conteggi, ultima esperienza con data e voto, prodotti consumati con media, ultimo voto e conteggio nel locale. Ordinamento di riferimento per media decrescente. Selezionare un prodotto per accedere al relativo storico nel locale. Nuova esperienza con locale precompilato. Menu gestione per rinomina ed eliminazione, con conferma esplicita e numero esperienze da cancellare.

## UX-011 – Diario

Esperienze ordinate per data di consumo decrescente e raggruppate per mese. Ricerca testuale; filtri categoria, locale (incluso senza locale), periodo e valutazione. Mostrare bevanda, locale o «Senza locale», data/ora, voto, eventuale nota sintetica, foto se presente altrimenti icona di categoria. Accedere al dettaglio. Le ricerche e i filtri combinati devono produrre uno stato vuoto comprensibile.

## UX-012 – Dettaglio esperienza

Mostrare bevanda e informazioni identificative, eventuale locale, data/ora, voto, foto, note e prezzo se presenti. Consentire modifica e cancellazione della singola esperienza con conferma; non cancellare l'anagrafica prodotto. In caso di foto assente non mostrare un'immagine stock spacciata per una foto personale.

## UX-013 – Nuova esperienza / modifica

Schermata unica; non imporre un wizard. Flusso di riferimento:

1. Cercare e selezionare bevanda esistente o scegliere di crearne una. Solo per nuovo prodotto: nome, categoria, produttore se pertinente e altri campi facoltativi espandibili.
2. Assegnare voto 1–5 con mezze stelle. Non salvare con voto mancante; non preselezionare una valutazione arbitraria per una nuova esperienza.
3. Eventuale locale (autocompletamento o creazione tramite solo nome); suggerimento geografico confermabile/cambiabile/rimuovibile.
4. Data/ora precompilate ma modificabili. Foto facoltativa (fotocamera o galleria), prezzo e note.
5. Salvare dopo validazione; mostrare errori comprensibili senza perdere i dati compilati. Annullare la cattura/selezione della foto non annulla il resto della compilazione.

Con una bevanda già registrata, non richiedere nuovamente categoria o dati identificativi. Nella modifica, caricare i dati della singola esperienza, senza sovrascrivere altre esperienze.

## UX-014 – Impostazioni

- Esporta backup, ripristina backup, data ultima esportazione riuscita (o «Mai effettuato»).
- Interruttore riconoscimento automatico locali; se disattivato non effettuare rilevamenti automatici.
- Tema: chiaro, scuro, automatico (sistema).
- Versione app e modalità archiviazione locale.

Ripristino: avvertire della sostituzione integrale dei dati, con conferma e possibilità di annullare prima della sostituzione. Mostrare esito reale, non successo anticipato. Segnalare che un backup contiene dati personali.

## Stati trasversali

Prevedere caricamento quando necessario, contenuto vuoto, errore recuperabile e conferme per operazioni distruttive. Gli elementi cliccabili devono svolgere la funzione prevista, non essere solamente decorativi. Non introdurre grafici, animazioni elaborate o schermate ulteriori senza necessità.

## Incremento fase 1 – 2026-12-07

Implementata la struttura iniziale di UX-001/002/006: Home con spiegazione del valore e collegamenti a Bevande e Locali, quattro tab con etichette sempre visibili, stati vuoti distinti e azione «Nuova esperienza» nelle quattro sezioni. Impostazioni è raggiungibile dall'icona nella barra superiore della Home e offre i tre temi, versione e informazioni sulla modalità locale prevista.

Nuova esperienza è uno stub esplicito, con messaggio di registrazione non ancora disponibile e ritorno alla sezione di origine tramite barra superiore, Indietro di sistema o pulsante. Non presenta campi compilabili, salvataggi simulati o dati dimostrativi. La barra inferiore e il pulsante Nuova esperienza non compaiono nelle due schermate separate.

Ricerca, filtri, dettagli, registrazione, riconoscimento e backup descritti sopra restano alle rispettive fasi successive. Gli stati iniziali non simulano caricamenti, errori di sorgenti inesistenti o risultati di ricerca. Il tema resta selezionato durante navigazione/ricreazione; la persistenza tra sessioni resta alla fase 6. I contenuti scorrono per consentire l'uso su schermi compatti e con caratteri ingranditi.

## Incremento fase 3 – 2026-12-08

Lo stub è sostituito dal modulo unico di UX-013, accessibile dai quattro tab. Selezione o creazione esplicita di bevanda/locale, categoria e campi identificativi facoltativi espandibili solo per una nuova bevanda. Il prodotto già selezionato mostra categoria/produttore senza richiederne la ricompilazione; «Cambia bevanda» cambia l'associazione dell'esperienza. Nessun voto preselezionato: nove scelte numeriche 1–5 con mezzi punti e descrizione accessibile. Locale vuoto significa «Senza locale». Data/ora precompilate e modificabili, prezzo in euro e note facoltativi.

Foto singola da Galleria/Fotocamera con anteprima, sostituzione e rimozione nel modulo. Annullamento o errore mantengono il contenuto precedente; la vecchia foto salvata resta fino al commit. Salva/Annulla sempre fuori dallo scorrimento, contenuto adattato alla tastiera; progressi e azioni disabilitate durante elaborazione/salvataggio. Indietro, barra superiore e Annulla chiedono conferma se esistono modifiche. Campi e bozza conservati durante ricreazione; nessuna promessa di bozza permanente dopo chiusura volontaria.

Su richiesta esplicita del proprietario, il Diario offre il percorso minimo per collaudare la fase: lista cronologica semplice delle esperienze salvate, senza ricerca, filtri, raggruppamenti mensili o gestione cataloghi della fase 4. Ogni voce apre il dettaglio UX-012, con dati reali, voto, prezzo/note/foto disponibili, modifica e cancellazione confermata. Home/Bevande/Locali rimandano al Diario quando contengono dati, senza mostrare falsi stati vuoti. Anagrafiche senza esperienze conservate e riutilizzabili nell'autocompletamento. Temi, navigazione e icona provvisoria invariati.

Messaggi distinguono errore recuperabile, versione cambiata, foto indisponibile e pulizia pendente dopo successo. Conferma eliminazione limitata alla singola esperienza; le altre e le anagrafiche rimangono. Nessuna nuova ricerca generale, geolocalizzazione, rinomina/eliminazione cataloghi o funzione di backup in questa fase.

## Incremento fase 4 – 2026-12-09

Bevande e Locali sono cataloghi reali. Bevande ricerca nome/produttore, filtra categoria e ordina nome/media/conteggio; schede con media, ultimo voto e numero di esperienze, oppure «Nessuna esperienza» senza stelle fittizie. Il dettaglio presenta dati identificativi, riepilogo globale e confronto dei contesti ordinato per media decrescente, incluso il gruppo separato «Senza locale». Schede dei contesti aprono lo storico relativo; disponibili storico completo, nuova esperienza precompilata e rinomina del solo nome.

Locali ricerca per nome e mostra conteggi esperienze/bevande distinte. Il dettaglio contiene ultima esperienza di consumo, prodotti consumati e medie/ultimi voti/conteggi **nel locale**, con accesso allo storico del contesto e alla bevanda. Nessun voto medio del locale. Nuova esperienza precompila il locale; rinomina ne corregge solo il nome. Eliminazione con conferma esplicita, numero esatto di esperienze coinvolte e descrizione di cosa viene conservato; modifica concorrente di versione/conteggio richiede nuova conferma. Nessuna eliminazione/accorpamento di prodotti.

Diario cronologico e raggruppato per mese; ricerca testuale, filtri espandibili per categoria, contesto (tutti/senza locale/locale), date inclusive e voto minimo/massimo. Filtri combinabili, azzerabili e con errore per intervalli invertiti. Gli storici aperti da dettaglio mantengono lo scope originale, mostrato nel titolo del contenuto; non possono includere silenziosamente esperienze esterne. Anteprima privata o icona della categoria, nota breve e accesso al dettaglio/edit/delete già esistenti. Archivi vuoti distinti dai risultati vuoti di ricerca/filtro.

Home offre ricerca generale con intestazioni Bevande/Locali, accesso ai dettagli e ultime cinque esperienze di consumo. Rimangono i collegamenti ai due cataloghi e la registrazione nelle quattro sezioni. Nessun suggerimento geografico o predittivo; colori, temi e icona Android restano invariati. Messaggi di esito sotto la barra superiore con spazio dedicato, evitando sovrapposizioni ai controlli. Filtri/ricerche restano di sessione, senza persistenza delle preferenze anticipata.

## Incremento fase 5 – 2026-12-09

Home distingue riconoscimento spento, permesso assente/negato, posizione approssimativa, troppo imprecisa, obsoleta, indisponibile, nessun candidato, un candidato e più candidati. Messaggi non bloccanti, ricerca sempre disponibile e nessuna richiesta automatica dei permessi. «Compatibile nelle vicinanze» invita a verificare il locale; con più candidati, scelta manuale prima di qualsiasi precompilazione. Riepilogo del locale scelto: ultimo consumo con bevanda/data/voto/foto/nota e prodotti con media, ultimo voto e conteggio contestuali. Accesso al dettaglio e a nuova esperienza; nessun rating globale del locale o dato inventato.

Interruttore persistente in Impostazioni, inizialmente spento; spegnerlo interrompe le richieste automatiche e rimuove i suggerimenti. Azioni esplicite per concedere permessi e aprire le impostazioni Android; un rifiuto non genera richieste a ogni apertura. Permesso approssimativo o errore permettono sempre la compilazione manuale. Un nuovo locale offre «Associa posizione attuale» e «Rimuovi posizione», entrambe facoltative; il nome resta sufficiente. Nessuna coordinata mostrata come testo tecnico e nessuna modifica alle coordinate già registrate.

Il modulo segnala il locale suggerito e ne permette cambio/rimozione con i comandi già esistenti. La posizione acquisita successivamente non rimpiazza una scelta fatta nel modulo. Ritorno in primo piano produce un nuovo confronto, senza cambiare la bozza aperta; uscita dal primo piano annulla il rilevamento. Stile, palette, temi e icona provvisoria invariati. Prove fisiche da svolgere con la checklist dedicata; nessun restyling generale.

## Fase 5.1 – Presentazione Midnight Amber

Il comportamento UX-001–014 resta quello approvato. La revisione grafica usa titoli Playfair Display, Inter per interfaccia e dati, superfici calde e componenti Material 3 personalizzati. Il brief esterno approva Home B e board Bevande/dettaglio/registrazione come riferimenti visivi, non come nuove specifiche funzionali. Non sono introdotti campanella, scanner, indirizzi, immagini di locali o statistiche generali di consumo.

L'azione Nuova esperienza occupa spazio misurato sopra la navigazione inferiore, con accesso dalle quattro sezioni e ritorno alla stessa origine; nessuna sovrapposizione ai contenuti. Home mantiene la ricerca generale, cinque esperienze recenti, esplorazione e tutti gli stati geografici; con locale contestuale il testo introduttivo si contrae per dare priorità al contesto. Ultima esperienza con immagine reale/alternativa di categoria, nota e voto, statistiche sempre contestuali. Nessuna presenza nel locale affermata come certa.

Bevande resta una lista: ricerca nome/produttore, categorie in chip scorrevoli e ordinamento. Le immagini provengono dall'esperienza più recente del prodotto che possieda una foto; icona di categoria per assenza/errore, mai immagini stock. Dettagli preservano identificazione, media/ultimo voto/conteggio, confronto fra locali e gruppo senza locale, storico e azioni. Diario conserva raggruppamento mensile, tutti i filtri combinati, foto e flusso dettaglio/modifica/eliminazione. Locali senza rating globale.

Modulo unico diviso visivamente in sezioni: nessun nuovo campo obbligatorio, limite alle note o dato preselezionato. Cinque stelle con frazioni e nove chip numerici da 1 a 5 a passi di 0,5, con descrizioni accessibili e target di almeno 48 dp; il voto iniziale resta assente. Una sola foto facoltativa; anteprima/dettaglio mantengono il contenuto completo mediante Fit. Nessun cambiamento a conferme distruttive, autocompletamento, annullamenti, permessi, progressi ed errori. Impostazioni conserva i tre temi e il riconoscimento con privacy; nessun controllo backup simulato.

Tema chiaro proposto in BRAND, contrasto verificato automaticamente; approvazione visiva del proprietario pendente. Font grandi, contenuto scorrevole e spazi misurati per tastiera/barre. Collaudo fisico del restyling sul Galaxy A54 da eseguire separatamente dalle verifiche sintetiche sull'emulatore; esiti automatici finali in README.
