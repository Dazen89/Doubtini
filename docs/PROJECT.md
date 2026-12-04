# Doubtini – Visione del prodotto

Revisione 1.1 – 2026-12-04

## Identità

Doubtini è un assistente personale alla scelta di bevande, basato sul recupero e sul confronto delle proprie esperienze. Si alimenta attraverso un diario personale: più esperienze vengono registrate, più informazioni sono disponibili per le scelte successive.

Il diario è il mezzo, non il fine. L'app non deve prevedere gusti o suggerire bevande mai provate.

## Problemi da risolvere

- Sono davanti al menu di un locale: cosa avevo ordinato, cosa mi era piaciuto e cosa preferirei evitare?
- Ho voglia di un Negroni: dove l'ho apprezzato maggiormente?
- Ho bevuto un vino a casa: come posso riconoscerlo e ricordare l'esperienza in futuro?

Sono previsti due assi di consultazione, entrambi centrali: per locale e per bevanda. Il luogo è facoltativo; le esperienze domestiche o in altri contesti non richiedono un locale fittizio.

## Principi

- Rapidità di inserimento e consultazione, senza obbligo di competenze da intenditore.
- Conservare lo storico completo e distinguere media da ultima valutazione.
- Valorizzare anche le esperienze negative, senza giudicare la qualità assoluta di un prodotto o del locale.
- Una fotografia facoltativa aiuta il riconoscimento.
- La posizione facilita il recupero dei locali già conosciuti, ma non è necessaria per usare l'app.
- La completezza delle informazioni non deve essere ottenuta a discapito della semplicità.
- Dati personali locali, recuperabili mediante backup manuale.

## Perimetro della v1.0

Android nativo, italiano, inizialmente uso personale, eventualmente distribuzione privata tramite APK. Nessun account, server applicativo, sincronizzazione, catalogo esterno di prodotti/locali o sistema predittivo. L'app deve poter consultare, registrare, modificare e salvare dati offline. La disponibilità della posizione e di eventuali destinazioni di backup esterne dipende dal dispositivo e dal provider scelto.

Categorie iniziali: Cocktail, Vino, Birra, Distillato, Analcolico, Altro (altre bevande).

L'entità tecnica è `Product`, per rendere possibile un futuro ampliamento al cibo, ma la v1.0 non espone categorie alimentari né sezioni dedicate.

## Visibilità del progetto

Il repository GitHub di Doubtini deve essere pubblico. La visibilità del codice è indipendente dalla privacy dei dati personali e dalla distribuzione inizialmente privata dell’APK. Non cambia il perimetro locale, offline e senza account della v1.0. La scelta della licenza e l’eventuale pubblicazione di APK o distribuzione pubblica restano decisioni separate.

## Evoluzioni non previste nella v1.0

Account personali, autenticazione, archiviazione centralizzata, backup automatici, sincronizzazione tra dispositivi, supporto al cibo e accorpamento delle anagrafiche. Sono possibilità, non impegni di sviluppo. Le raccomandazioni predittive e il monitoraggio in background sono esclusi dal perimetro iniziale; non costituiscono una roadmap approvata.
