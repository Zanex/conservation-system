---
description: Setup Performance & Load Testing
---

# Workflow: Setup Performance & Load Testing
**Description**: Crea una suite di stress test isolata utilizzando k6 per bombardare la Ingestion API, stressare i Virtual Threads di Java 21 e saturare la coda Kafka.

## Regole Globali per l'Agente
- Non modificare il codice Java esistente.
- Crea tutti i file all'interno di una nuova cartella radice chiamata `performance-tests`.
- Scrivi codice JavaScript compatibile con l'engine di **k6**.

## Step 1: Preparazione dell'Ambiente di Test
- Crea la cartella `performance-tests`.
- All'interno, crea un file fittizio chiamato `dummy.pdf` (puoi scriverci dentro del testo semplice, ci serve solo per simulare l'upload del file).

## Step 2: Scrittura dello Script k6 (Autenticazione & Carico)
- Crea il file `stress-test.js` in `performance-tests`.
- **Configurazione (Options):** Imposta uno scenario di rampa:
  - 10 secondi per salire a 100 Utenti Virtuali (VUs).
  - 30 secondi fissi a 500 VUs.
  - 10 secondi per scendere a 0.
- **Fase di Setup (`setup()`):**
  - Fai una chiamata POST a `http://host.docker.internal:8082/realms/lexkeep-realm/protocol/openid-connect/token` con le credenziali `client_id=erp-gestionale`, `client_secret=<INSERISCI_SECRET_QUI>`, e `grant_type=client_credentials`.
  - Estrai e restituisci l'`access_token` per passarlo ai worker.
- **Fase di Esecuzione (Funzione `default`):**
  - Ricevi il token dalla fase di setup.
  - Costruisci una richiesta `multipart/form-data` usando l'API `k6/http` e `k6/html` (FormData).
  - Allega il file `dummy.pdf`.
  - Allega un JSON di metadati randomizzando l'`externalDocumentId` (es. aggiungendo un timestamp o `Math.random()`) per evitare conflitti logici.
  - Invia la POST a `http://host.docker.internal:8080/api/v1/sip` includendo l'header `Authorization: Bearer <token>`.
  - Aggiungi dei check (es. `status is 202`) e metti in log eventuali errori.

## Step 3: Script di Esecuzione Docker
- Crea un file bash eseguibile `run-test.sh` nella cartella `performance-tests`.
- Inserisci il comando per lanciare k6 tramite Docker (così l'utente non deve installarlo localmente), montando la cartella corrente:
  `docker run --rm -i --network="host" -v $(pwd):/test grafana/k6 run /test/stress-test.js`

## Step 4: Validazione e Istruzioni
- Mostra all'utente un messaggio indicando che deve aggiornare manualmente la variabile `client_secret` all'interno dello script JS con il segreto reale generato su Keycloak.
- Ricorda all'utente di assicurarsi che i container (Keycloak, Kafka) e la Ingestion API siano in esecuzione prima di avviare il test.