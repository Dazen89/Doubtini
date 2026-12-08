# Doubtini – Identità visiva

Revisione 1.1 – 2026-12-04

## BRAND-001 – Direzione approvata

Wine & Gold. Elegante, minimale, personale, discreta anche in ambienti poco illuminati. Supportare tema chiaro, scuro e automatico secondo il sistema; evitare che il tema dinamico del dispositivo sostituisca la palette identitaria senza una futura decisione esplicita.

Palette di riferimento derivata dalle bozze approvate (i singoli ruoli Material 3 potranno essere affinati per accessibilità e contrasto):

| Ruolo | Scuro | Chiaro |
|---|---|---|
| Sfondo | `#17151B` | `#FAF6F8` |
| Superficie | `#29252E` | `#F0E7EC` |
| Primario | `#D8B1CA` | `#763E54` |
| Testo su primario (riferimento) | `#392635` | `#FFFFFF` |
| Valutazione / accento gold | `#E4B66C` | `#89601F` |

Il bordeaux `#763E54` costituisce anche un colore identitario. Non usare il gold per ogni azione; riservarlo in particolare alle valutazioni. Verificare contrasto, dimensioni testo, stati disabilitati e selezionati in entrambi i temi; non affidare significati unicamente al colore.

## BRAND-002 – Icona e logo

Fusione tra punto interrogativo e calice, con **priorità alla leggibilità del punto interrogativo**. Il calice deve emergere dalla forma del simbolo, non essere un semplice elemento separato accostato al punto interrogativo. Rappresentare il dubbio e la scelta, con un richiamo secondario alle bevande. Simbolo semplice, compatto, vettoriale, riconoscibile anche in dimensioni ridotte e adatto a possibili evoluzioni oltre le bevande.

Direzione proposta: fondo wine/bordeaux, segno avorio o champagne e accento oro misurato. Il disegno definitivo, il logo testuale, il file vettoriale e le risorse launcher/adaptive icon non sono ancora stati creati o approvati. Non trattare gli schizzi precedenti come asset definitivi. Usare provvisoriamente un'icona semplice durante lo sviluppo; nessun blocco sul logo per iniziare l'app.

## BRAND-003 – Componenti

Riferimento: Material 3 personalizzato, Roboto (o font di sistema coerente), titoli puliti, icone prevalentemente lineari, schede arrotondate, stelle dorate e fotografie valorizzate senza invadere il flusso. Animazioni brevi e discrete, pulsanti e campi comodi da usare con una mano. Nessuna fotografia stock nell'archivio personale in assenza della foto dell'utente.

Le esatte dimensioni, spaziature, tipografia del marchio e geometria del simbolo sono dettagli da rifinire durante i prototipi. Non è stato generato un asset grafico in questa revisione.

## Applicazione nella fase 1 – 2026-12-07

La shell Compose applica gli esadecimali approvati a sfondo, superficie, primario, testo sul primario e accento gold nei due temi. Gli ulteriori ruoli Material 3 usano tonalità coordinate, con testo e selezione distinguibili anche senza colore. Il gold è assegnato al ruolo terziario per le future valutazioni; gli stati vuoti non mostrano stelle o voti fittizi. Il colore dinamico del dispositivo è disattivato.

Tipografia Material 3 con font di sistema, icone lineari, schede arrotondate, pulsante principale wine e navigazione con indicatore e testo. Nessuna fotografia o nuovo logo: l'icona launcher Android esistente rimane provvisoria. I test verificano i valori della palette e un contrasto minimo 4,5:1 per le coppie di testo utilizzate, incluse azioni e selezioni, in entrambi i temi; gli esiti e i limiti delle prove UI sono nel README.
