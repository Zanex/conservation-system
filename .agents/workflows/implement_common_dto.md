---
description: Implementazione Modulo "Common DTO"
---

# Workflow: Implementazione Modulo "Common DTO"
**Description**: Genera i modelli dati condivisi (Data Transfer Objects) per il monorepo LexKeep, utilizzando Java 21 Records, annotazioni Jackson per la serializzazione JSON e Jakarta Validation per la validità legale dei campi.

## Regole Globali per l'Agente
- Usa **Java 21 Records** per tutti i DTO (garantiscono l'immutabilità e riducono il boilerplate).
- Non utilizzare Lombok in questo modulo (i Record nativi di Java sono sufficienti).
- Tutti i file devono risiedere nel package base: `it.tuadominio.lexkeep.dto`.
- Assicurati che il file `common-dto/build.gradle.kts` contenga le dipendenze per `jackson-annotations` e `jakarta.validation-api` (non usare starter di Spring Boot qui).

## Step 1: DTO per la Risposta dell'API
- Crea il file `AsyncResponse.java`.
- Deve essere un `record` con i seguenti campi:
  - `trackingId` (di tipo `java.util.UUID`)
  - `status` (di tipo `String`)
  - `message` (di tipo `String`)
- Questo oggetto verrà restituito dall'Ingestion API al momento della presa in carico.

## Step 2: DTO per i Metadati Legali (SInCRO - UNI 11386)
- Crea il file `SincroMetadata.java`.
- Deve essere un `record` che modella gli indici minimi di ricerca richiesti dalla normativa italiana.
- Aggiungi i seguenti campi e proteggili con le annotazioni di `jakarta.validation.constraints`:
  - `externalDocumentId` (String): Non nullo e non vuoto (`@NotBlank`).
  - `documentType` (String): Non nullo (`@NotBlank`).
  - `author` (String): Il codice fiscale o P.IVA del produttore (`@NotBlank`).
  - `creationDate` (di tipo `java.time.OffsetDateTime` o `Instant`): Non nullo (`@NotNull`).
- Aggiungi le annotazioni `@JsonProperty` di Jackson se necessario per mappare i nomi in camelCase dal JSON in ingresso.

## Step 3: Eventi Kafka (Opzionale)
- Crea il file `SipEvent.java`.
- Deve essere un `record` da usare in futuro se decideremo di inviare oggetti JSON su Kafka invece del semplice UUID come stringa. 
- Campi: `trackingId` (UUID), `timestamp` (Instant), `eventType` (String).

## Step 4: Validazione Finale
- Apri il terminale integrato.
- Lancia il comando: `./gradlew :common-dto:clean build`
- Se la build fallisce per importazioni mancanti (es. `jakarta.validation.constraints.NotBlank`), correggi i file Java e riprova.
- Avvisa l'utente quando i modelli condivisi sono pronti e compilati.