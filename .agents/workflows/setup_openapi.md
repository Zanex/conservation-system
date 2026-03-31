---
description: Setup OpenAPI & Swagger UI
---

# Workflow: Setup OpenAPI & Swagger UI
**Description**: Integra Springdoc OpenAPI nel modulo `ingestion-api` per generare la documentazione interattiva (Swagger UI), configurando correttamente la descrizione dell'endpoint multipart e la sicurezza OAuth2/JWT.

## Regole Globali per l'Agente
- Non stravolgere il codice esistente nel `SipController`, aggiungi solo le annotazioni necessarie.
- Usa le classi del pacchetto `io.swagger.v3.oas.annotations.*`.
- Usa la dipendenza corretta per Spring Boot 3: `springdoc-openapi-starter-webmvc-ui`.

## Step 1: Aggiornamento Dipendenze
- Apri il file `ingestion-api/build.gradle.kts`.
- Aggiungi la dipendenza: `implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0")` (o la versione stabile più recente).

## Step 2: Configurazione Globale OpenAPI
- Crea il package `config` all'interno di `it.tuadominio.lexkeep.api` (se non esiste già).
- Crea la classe `OpenApiConfig.java` annotata con `@Configuration`.
- Definisci un `@Bean` di tipo `io.swagger.v3.oas.models.OpenAPI`.
- Configura l'oggetto `Info` con:
  - Title: "LexKeep Ingestion API"
  - Version: "1.0"
  - Description: "API per il versamento a norma di Pacchetti Informativi (SIP)."
- Aggiungi la configurazione di sicurezza (`Components` -> `SecurityScheme`) per supportare il Bearer Token (tipo HTTP, schema `bearer`, bearerFormat `JWT`).
- Aggiungi il `SecurityRequirement` globale che fa riferimento allo schema appena creato.

## Step 3: Annotazione del Controller REST
- Apri il file `SipController.java`.
- Aggiungi `@Tag(name = "Versamento", description = "Endpoint per la presa in carico dei documenti")` a livello di classe.
- Sul metodo POST, aggiungi `@Operation(summary = "Versa un nuovo documento SIP", description = "Accetta un file e i metadati SInCRO. Restituisce un Tracking ID asincrono.")`.
- Documenta le risposte con `@ApiResponses`:
  - `202`: "Presa in carico completata (Pending)"
  - `400`: "Metadati non validi o file mancante"
  - `401`: "Token JWT mancante o non valido"
  - `403`: "Permessi insufficienti (manca lo scope versamento)"
- Se usi `@RequestPart`, assicurati di usare `@Parameter(description = "...")` per spiegare il formato atteso (es. "File PDF max 50MB", "JSON con metadati SInCRO").

## Step 4: Esposizione di Swagger Security
- Apri il file `SecurityConfig.java` in `ingestion-api`.
- Assicurati che i path di Swagger siano pubblici per permettere la consultazione della documentazione.
- Aggiungi ai `requestMatchers` permessi (insieme ad `/actuator/**`): `"/v3/api-docs/**"`, `"/swagger-ui/**"`, `"/swagger-ui.html"`.

## Step 5: Validazione
- Apri il terminale integrato.
- Esegui `./gradlew :ingestion-api:clean compileJava`
- Avvisa l'utente che ora, avviando l'API, la documentazione sarà disponibile all'indirizzo `http://localhost:8080/swagger-ui.html`. Ricorda all'utente che per testare le chiamate da Swagger UI dovrà comunque ottenere un token da Keycloak e inserirlo nel lucchetto "Authorize".