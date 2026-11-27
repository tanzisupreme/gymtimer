# Redline

Timer per allenamenti: esercizi con serie, ripetizioni, timer e recupero, schede salvabili, sessione guidata.

## Struttura
- `index.html` pagina
- `css/style.css` grafica (nero e rosso, tema chiaro automatico)
- `js/utils.js` funzioni di supporto
- `js/state.js` stato e salvataggio (localStorage)
- `js/audio.js` suoni e schermo sempre acceso
- `js/ui.js` editor, preset, finestre
- `js/session.js` sessione guidata e timer
- `js/actions.js` gestione dei click
- `js/main.js` avvio e registrazione del service worker
- `manifest.webmanifest`, `sw.js`, `icon.svg` per installarla come app e usarla offline

## Come usarla
Apri `index.html` nel browser: funziona subito.
Il pulsante **Impostazioni** permette di regolare suoni, volume, vibrazione, avviso negli ultimi tre secondi e schermo sempre acceso durante l’allenamento (se supportato).
Per installazione e uso offline serve un server (il service worker non parte da file://):

    python3 -m http.server 8080

poi apri http://localhost:8080, oppure pubblica la cartella su GitHub Pages o Netlify (HTTPS).
