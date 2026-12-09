# Doubtini – Identità visiva

Revisione fase 5.1 – 2026-12-09

## BRAND-001 – Direzione corrente approvata

**Midnight Amber / Speakeasy**, dal pacchetto grafico approvato dal proprietario per la fase 5.1. Sostituisce Wine & Gold nell'interfaccia corrente; la decisione precedente è conservata nello storico sotto e in D-020. Eleganza sobria, calda e leggibile, con accenti misurati. Nessun colore dinamico del dispositivo. Restano i temi automatico, scuro e chiaro.

| Ruolo | Scuro approvato | Chiaro proposto, approvazione visiva pendente |
|---|---|---|
| Sfondo | `#121212` | `#FAF5ED` |
| Superficie | `#211F1C` | `#F1E7DA` |
| Primario / stelle / selezioni | `#D5A05B` | `#89531B` |
| Secondario wine | `#634047` | `#634047` |
| Testo principale | `#F4E7CF` | `#2A211A` |
| Testo su primario | `#121212` | `#FFFFFF` |

I ruoli aggiuntivi sono espliciti in `ui/theme/Theme.kt`. Il wine scuro è usato come contenitore/decorazione, non come testo piccolo su Midnight. Testo normale almeno 4,5:1 nelle coppie effettivamente usate; contorni dei controlli essenziali almeno 3:1. I bordi decorativi non comunicano da soli selezione o azioni. Nessun gradiente metallico o bordo dorato su tutte le schede.

## BRAND-002 – Logo e icona

Approvati la prima variante del simbolo interrogativo-calice, il logo e la Home B nel pacchetto esterno. I tre riferimenti PNG e tutti i vettori/previews di assets sono stati esaminati direttamente. I vettori forniti sono un adattamento piatto autorizzato per produzione, non una riproduzione dell'effetto metallico dei mockup; lettering convertito in tracciati, distinto dai font UI.

VectorDrawable nativi: logo orizzontale nell'intestazione Home e nelle informazioni, logo completo disponibile; varianti scura e chiara con colori adatti al fondo, senza tint uniforme che riempia i dettagli. Launcher con solo simbolo, fondo Midnight, foreground 108 × 108 centrato nella zona sicura; adaptive da API 26, monochrome da API 33, fallback vettoriali legacy API 24–25 e round. Nel monocromatico si conserva la silhouette e si omette il piccolo foro dell'oliva. Nessun vecchio robot Android, mockup o bitmap fotografica nel pacchetto dell'app.

## BRAND-003 – Tipografia e componenti

Playfair Display per titoli editoriali e intestazioni; Inter per testo, moduli, numeri e comandi, con cifre tabulari. Font statici locali non modificati, compatibili con min API 24, senza download durante l'uso. Font/copyright/licenze OFL redistribuiti nell'APK; provenienza e hash in [ASSET-NOTICES.md](ASSET-NOTICES.md). Nessuna licenza generale del progetto introdotta.

Spaziatura su base 4/8 dp, margini 16 dp, larghezza contenuti massima 640 dp, raggi 12–16 dp per i componenti principali, comandi almeno 48 dp. Schede calde, intestazioni serif, dati con gerarchie distinte. Cinque stelle disegnate in Compose con riempimento frazionario; voto numerico accessibile sempre associato. Modulo con sezioni bevanda/valutazione/contesto/data/foto, nove scelte esplicite a mezzi punti e nessuna preselezione.

Navigazione inferiore con icona e testo, selezione amber; azione principale larga in spazio misurato sopra la navigazione. Ricerca sempre presente in Home, cataloghi a lista compatta con vere anteprime private oppure icona di categoria. Nessuna foto stock, indirizzo o statistica immaginaria. Valutazione media, ultimo voto e conteggio restano concetti separati; nessuna valutazione globale dei locali.

## Storico – Wine & Gold, fasi 1–5

La direzione iniziale Wine & Gold prevedeva sfondo scuro `#17151B`, superficie `#29252E`, primario `#D8B1CA` e accento `#E4B66C`; nel chiaro `#FAF6F8`, `#F0E7EC`, `#763E54` e `#89601F`. La shell del 2026-12-07 applicava Material 3 con font di sistema, icona Android provvisoria e tre modalità di tema. Questa identità è stata mantenuta fino alla fase 5 e sostituita esplicitamente dall'incarico 5.1, senza modificare il comportamento del prodotto. Gli esiti delle verifiche precedenti rimangono nel README.
