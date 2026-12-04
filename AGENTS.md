# Istruzioni operative per Doubtini

## Prima di intervenire

1. Leggere `docs/PROJECT.md`, `docs/FUNCTIONAL.md`, `docs/DECISIONS.md` e i documenti pertinenti all'attività.
2. Ispezionare il progetto Android esistente, il suo stato Git, i file Gradle e le convenzioni già in uso. Non rigenerare il progetto senza necessità.
3. Individuare i requisiti interessati e limitare le modifiche allo scope richiesto.

## Regole di prodotto

- L'assistenza alla scelta mediante memoria e confronto è il fine; il diario è la fonte delle informazioni.
- Prima versione solo Android, bevande, offline e senza account/server. Nessuna raccomandazione predittiva, integrazione Places, monitoraggio della posizione in background, alimenti o sincronizzazione remota.
- Usare `Product`, `products`, `product_id` nel dominio e nel database; nell'interfaccia italiana usare «Bevande».
- Una nuova esperienza non sovrascrive le precedenti. Media e ultima valutazione sono calcolate nel contesto corretto.
- Non permettere eliminazione di prodotti né accorpamento delle anagrafiche nella v1.0. È consentita la rinomina del prodotto.
- Eliminare un locale significa eliminare le sue esperienze e le relative copie private delle foto, previa conferma; non eliminare i prodotti.
- Ridurre al minimo i campi obbligatori; non richiedere conoscenze specialistiche.
- Rispettare la gestione locale e privata dei dati e dei permessi.

## Regole di implementazione

- Stack di riferimento: Kotlin, Compose, Material 3, Room, DataStore, MVVM + Repository, Navigation Compose. Verificare compatibilità effettiva prima di scegliere versioni o modificare Gradle.
- Nomi tecnici in inglese; testi dell'interfaccia in italiano, preferibilmente nelle risorse localizzabili.
- Evitare dipendenze e astrazioni non necessarie; nessun client remoto o schema di sincronizzazione anticipato.
- Le schermate non accedono direttamente a Room o ai file. Usare repository e stato UI osservabile; operazioni I/O fuori dal thread principale.
- Non usare migrazioni distruttive come scorciatoia. Conservare i dati e testare le migrazioni quando introdotte.
- Non inserire segreti, coordinate personali, foto reali o backup nel repository. Usare dati fittizi nei test.
- Non modificare file non pertinenti, non sovrascrivere cambiamenti dell'utente e non effettuare commit/push senza richiesta o autorizzazione prevista dal workflow.

## Repository pubblico: sicurezza e pubblicazione

- Trattare codice, documentazione, commit, issue, pull request, log CI e relativi allegati come contenuti potenzialmente visibili a chiunque.
- Non pubblicare dati reali dell’utente (esperienze, nomi/coordinate di locali personali, foto, EXIF, backup, database, screenshot con dati personali), segreti, credenziali, token, keystore o configurazioni di firma. Usare esclusivamente fixture sintetiche e asset con diritti di utilizzo verificati.
- Verificare e integrare il `.gitignore` esistente per file locali, cache/build, backup, database personali e credenziali; non escludere indiscriminatamente fixture, risorse o schemi Room necessari e privi di dati reali. I file già tracciati non sono protetti dal `.gitignore`.
- Prima del primo push pubblico o di un cambio di visibilità, controllare file tracciati, diff, cronologia Git e allegati previsti. In caso di segreti o dati personali, bloccare la pubblicazione, segnalare il problema senza riprodurre i valori e concordare la bonifica; eventuali credenziali esposte vanno revocate o ruotate.
- Non aggiungere una licenza, modificare la visibilità del repository o pubblicare APK senza indicazione operativa del proprietario. La visibilità pubblica richiesta non autorizza automaticamente un push o una release.

## Decisioni e documentazione

`FUNCTIONAL.md` e `UI-UX.md` definiscono il comportamento; `DATABASE.md` e `TECHNICAL.md` ne descrivono l'implementazione di riferimento; `BRAND.md` definisce la direzione visiva. `DECISIONS.md` distingue decisioni approvate, scelte di consolidamento e punti aperti. In caso di conflitto segnalare l'incongruenza e non decidere silenziosamente una nuova regola di prodotto. Una richiesta esplicita più recente del proprietario può modificare i requisiti: aggiornare i documenti coinvolti e registrare la decisione.

Per dettagli tecnici non definiti, preferire una soluzione reversibile, semplice e compatibile con i requisiti; documentare la scelta e segnalare le implicazioni. Per cambiamenti di perimetro, comportamento distruttivo non definito o privacy, chiedere approvazione prima di implementare la nuova regola. Non interpretare la roadmap futura come un ordine di implementazione.

## Verifica e consegna

- Lavorare per incrementi verificabili seguendo `docs/ROADMAP.md`, salvo diversa istruzione.
- Aggiungere/aggiornare test per logica, persistenza, operazioni distruttive e regressioni pertinenti.
- Eseguire build e test disponibili usando il Gradle Wrapper del progetto (su Windows `gradlew.bat`, su altri sistemi `./gradlew`); verificare i task effettivi. Non dichiarare superati test non eseguiti.
- Riportare file modificati, requisiti soddisfatti, test effettivamente eseguiti, eventuali limiti e decisioni autonome.
- Non considerare completata una fase se mancano verifiche essenziali; distinguere test automatici da prove manuali su dispositivo.
