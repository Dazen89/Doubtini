# Asset di produzione e attribuzioni – fase 5.1

## Font locali

I seguenti TTF statici sono incorporati senza modifiche e senza conversioni/subsetting. La rinomina del file risorsa Android non modifica il font né il suo nome interno. Entrambe le distribuzioni autorizzano incorporamento e redistribuzione sotto SIL Open Font License 1.1; copyright e testo integrale sono in `app/src/main/assets/licenses/`, inclusi nell'APK. Non si introduce una licenza del codice o del marchio Doubtini.

- **Inter 4.1**, Regular e SemiBold: distribuzione ufficiale [rsms/inter, release v4.1](https://github.com/rsms/inter/releases/tag/v4.1), archivio `Inter-4.1.zip`, directory `extras/ttf/`. Copyright (c) 2016 The Inter Project Authors. Licenza originale `LICENSE.txt`, redistribuita come `licenses/Inter-OFL.txt`.
- **Playfair Display**, Regular e Bold statici: [Google Fonts al commit d08233f9c581786e8c834a1f0695a4f27869c119](https://github.com/google/fonts/tree/d08233f9c581786e8c834a1f0695a4f27869c119/ofl/playfairdisplay), file `PlayfairDisplay-Regular.ttf`, `PlayfairDisplay-Bold.ttf`, `OFL.txt`. Copyright 2017 The Playfair Display Project Authors; nome riservato Playfair Display. Versione statica precedente all'introduzione dei variable font, scelta per caricare gli stessi pesi anche su API 24 senza fallback o dipendenze aggiuntive.

Download HTTPS verificati dalle distribuzioni ufficiali, licenze lette integralmente; archivi di download solo negli output ignorati. Nessun recupero di font a runtime o da servizi Google.

| Risorsa | SHA-256 del contenuto |
|---|---|
| `inter_regular.ttf` | `40d692fce188e4471e2b3cba937be967878f631ad3ebbbdcd587687c7ebe0c82` |
| `inter_semibold.ttf` | `78a843fade9d4612a5567302fb595b56976eb5fcebf4fea5a5912d638bafcde3` |
| `playfair_regular.ttf` | `844b4c3b02e307318abb61d8ebd55bfb8e19304515075fd8af06af099480191e` |
| `playfair_bold.ttf` | `37fcc00a7503976693088bed271e64ce34fca5119181da9acf5b74bd59da8c7e` |

## Marchio fornito dal proprietario

Pacchetto esterno `Doubtini-restyling`, PROMPT-CODEX.md, DESIGN-BRIEF.md e LEGGIMI.md. Produzione autorizzata esplicitamente dal proprietario. Vettori originali `logo-completo.svg`, `logo-orizzontale.svg`, `icona-foreground.svg`, `icona-background.svg`, `simbolo.svg`; esaminati anche `icona-anteprima.svg` e tutte le preview PNG. Conversione geometrica a VectorDrawable nativi, ellissi/circonferenze in archi, trasformazioni in gruppi e lettering in tracciati. Nel tema chiaro amber scurito e foro adattato al fondo; launcher sempre Midnight/Amber. Monochrome semplificato nella piccola oliva. Nessun nuovo diritto generale di riutilizzo degli asset è dichiarato dall'agente.

Nel repository entrano solo vettori di produzione, font, attribuzioni e licenze. I tre mockup/riferimenti, le preview bitmap del pacchetto, gli screenshot di review, gli archivi dei font e le immagini sintetiche generate dai test non sono distribuiti né committati. Le icone funzionali sono vettori locali già presenti, con il nuovo simbolo di ricerca geometrico.
