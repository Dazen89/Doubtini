# Fase 5 – Checklist sul Samsung Galaxy A54

Checklist **predisposta, non eseguita dall'agente**. Il collaudo delle fasi 3 e 4 comunicato dal proprietario rimane distinto da queste prove geografiche. Usare il Galaxy come riferimento per la taratura sul campo, in particolare in interni e tra locali adiacenti.

## Preparazione e conservazione

- Aggiornare l'installazione esistente con lo stesso application ID e certificato debug locale, senza disinstallare o cancellare dati. Backup manuale non ancora disponibile; nessuna chiave nel repository.
- Prima e dopo l'aggiornamento verificare esperienze, foto, anagrafiche e medie precedenti. Annotare solo esiti e problemi; non pubblicare DB, coordinate, foto o screenshot personali.
- All'avvio verificare riconoscimento spento se mai configurato e nessun dialogo di permesso automatico. Attivare da Impostazioni; verificare persistenza dopo chiusura/riapertura.
- I locali precedenti senza coordinate restano consultabili manualmente. Questa fase associa coordinate solo ai **nuovi** locali; aggiunta/correzione di coordinate esistenti resta O-003. Non creare duplicati involontari delle anagrafiche reali per aggirare questo limite.

## Permessi e posizione

- Premere «Consenti posizione precisa»: controllare che Android presenti la scelta di precisione e il solo accesso durante l'uso. Negare e riaprire l'app: nessun nuovo dialogo automatico, ricerca e salvataggio manuali funzionanti.
- Concedere solo posizione approssimativa: verificare messaggio esplicito, nessun locale riconosciuto come certo e nessun blocco della registrazione.
- Concedere posizione precisa; disattivare servizi di posizione Android e verificare indisponibilità senza confonderla con assenza di candidati. Riattivare e usare «Aggiorna posizione».
- Revocare il permesso dalle impostazioni Android durante una visita, poi tornare: nessun suggerimento precedente riutilizzato, dati già salvati intatti.
- Verificare che un'acquisizione termini entro circa 12 secondi; con precisione oltre 50 m o fix oltre 120 s, stato impreciso/obsoleto e percorso manuale. Con fix valido senza corrispondenze, messaggio «Nessun locale…» distinto.

## Registrazione facoltativa delle coordinate

- Durante la creazione intenzionale di un nuovo locale, usare «Associa posizione attuale» all'interno del locale; se la posizione è imprecisa, continuare senza forzarla. Il nome deve sempre bastare.
- Provare rimozione della posizione prima di salvare, annullamento dell'intero modulo e salvataggio senza permessi. Nessun record creato dall'acquisizione della sola posizione.
- Salvare un nuovo locale con posizione accettata, chiudere/riaprire e verificarne il riconoscimento tornando nelle vicinanze. Riutilizzarlo durante un'altra visita: le coordinate non devono cambiare automaticamente.
- Durante l'acquisizione aprire un'altra app o bloccare lo schermo: rilevamento annullato, nessun callback tardivo applicato alla bozza. Una fotografia o il cambio del locale non devono perdere i dati compilati.

## Un candidato, locali vicini e ambienti interni

- In una visita con un solo locale registrato compatibile, controllare nome e dicitura di prossimità, ultimo consumo con data/bevanda/voto/foto/nota e medie/ultimi voti/conteggi per bevanda nel locale. Confrontare con il dettaglio manuale.
- Per locali adiacenti già dotati intenzionalmente di coordinate, verificare che siano proposti entrambi se compatibili: nessuna selezione automatica del più vicino. Provare locali nello stesso edificio e consumi interni.
- Scegliere manualmente ciascun candidato e confrontare storici/aggregazioni, senza mescolare locali omonimi o esperienze senza locale.
- Aprire Nuova esperienza dal contesto: cambiare il locale, rimuoverlo o sceglierne un altro. Un successivo rilevamento non deve sovrascrivere tale scelta. Salvare e verificare tutte le aggregazioni interessate.
- Spostarsi in un altro ambiente, mandare l'app in background e tornare: nuovo confronto, nessuna cronologia degli spostamenti o notifica ad app chiusa. Dopo scadenza del suggerimento, aggiornamento solo su azione/nuovo ingresso in primo piano.

## Interruttore e regressioni

- Disattivare il riconoscimento durante una richiesta: interrompere i sensori automatici e rimuovere i risultati; dopo riavvio deve restare spento.
- Con interruttore spento, verificare Home/ricerca, Bevande, Locali, Diario, filtri, foto e registrazione. L'acquisizione facoltativa per un **nuovo locale**, se premuta esplicitamente, resta distinta dal riconoscimento automatico.
- Provare Android offline, posizione disattivata, lettura etichette/foto e tema scuro; nessuna connessione applicativa richiesta.
- Riportare esiti, tempi percepiti, ambiente (interno/esterno) e ambiguità, senza coordinate o dati personali. Le soglie in LocationPolicy sono iniziali: raggio 40 m più accuratezza (massimo 90 m), accuratezza ≤ 50 m, freschezza ≤ 120 s. Eventuali ritocchi richiedono documentazione e ripetizione dei test pertinenti.

Alla predisposizione della checklist le prove erano ancora da eseguire. Aggiornamento ricevuto con il pacchetto della fase 5.1: il proprietario comunica «checklist fatta» sul Samsung Galaxy A54. È un'attestazione complessiva attribuita al proprietario; non sono stati comunicati o aggiunti dall'agente misure, coordinate o risultati individuali. Non equivale a una prova fisica dell'agente né al collaudo del successivo restyling. Il restyling 5.1 è autorizzato da un incarico distinto; fase 6 non avviata.
